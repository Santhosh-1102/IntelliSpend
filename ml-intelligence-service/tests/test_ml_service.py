from datetime import datetime, timedelta
from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def _baseline_history():
    base = datetime(2026, 6, 1, 12, 0, 0)
    items = []
    for i in range(10):
        items.append(
            {
                "transaction_id": i + 1,
                "amount": 300.0 + (i % 3) * 50.0,
                "category": "FOOD",
                "merchant": "Swiggy" if i % 2 == 0 else "Zomato",
                "occurred_at": (base + timedelta(days=i * 3)).isoformat(),
                "type": "EXPENSE",
            }
        )
    return items


def test_health_endpoint():
    res = client.get("/health")
    assert res.status_code == 200
    assert res.json()["status"] == "UP"


def test_flags_large_unfamiliar_merchant_as_anomaly_alert():
    history = _baseline_history()
    payload = {
        "user_id": 1,
        "history": history,
        "candidate": {
            "transaction_id": 99,
            "amount": 18000.0,
            "category": "FOOD",
            "merchant": "Unknown Luxury Club",
            "occurred_at": "2026-07-02T23:30:00",
            "type": "EXPENSE",
        },
    }
    res = client.post("/api/v1/ml/anomalies/detect", json=payload)
    assert res.status_code == 200
    body = res.json()
    assert body["is_anomaly"] is True
    assert body["alert_type"] == "ANOMALY_ALERT"
    assert "not a definitive fraud determination" in body["disclaimer"]
    assert len(body["reasons"]) >= 1


def test_does_not_flag_normal_transaction():
    history = _baseline_history()
    payload = {
        "user_id": 1,
        "history": history,
        "candidate": {
            "transaction_id": 100,
            "amount": 360.0,
            "category": "FOOD",
            "merchant": "Swiggy",
            "occurred_at": "2026-07-02T13:00:00",
            "type": "EXPENSE",
        },
    }
    res = client.post("/api/v1/ml/anomalies/detect", json=payload)
    assert res.status_code == 200
    assert res.json()["is_anomaly"] is False


def test_flags_duplicate_transaction_within_15_minutes():
    history = _baseline_history()
    last_ts = datetime.fromisoformat(history[-1]["occurred_at"])
    payload = {
        "user_id": 1,
        "history": history,
        "candidate": {
            "transaction_id": 101,
            "amount": history[-1]["amount"],
            "category": "FOOD",
            "merchant": history[-1]["merchant"],
            "occurred_at": (last_ts + timedelta(minutes=5)).isoformat(),
            "type": "EXPENSE",
        },
    }
    res = client.post("/api/v1/ml/anomalies/detect", json=payload)
    assert res.status_code == 200
    body = res.json()
    assert body["is_anomaly"] is True
    assert any("duplicate" in r.lower() for r in body["reasons"])


def test_forecast_six_month_history():
    history = []
    for m in range(1, 7):
        history.append(
            {
                "amount": 10000.0 + m * 500.0,
                "category": "RENT",
                "merchant": "Landlord",
                "occurred_at": f"2026-{m:02d}-05T10:00:00",
                "type": "EXPENSE",
            }
        )
        history.append(
            {
                "amount": 4000.0 + m * 200.0,
                "category": "FOOD",
                "merchant": "Swiggy",
                "occurred_at": f"2026-{m:02d}-15T19:00:00",
                "type": "EXPENSE",
            }
        )

    res = client.post(
        "/api/v1/ml/forecast",
        json={
            "user_id": 1,
            "monthly_income": 60000.0,
            "history": history,
            "horizon_months": 3,
        },
    )
    assert res.status_code == 200
    body = res.json()
    assert body["estimated_next_month_expense"] > 14000.0
    assert body["estimated_next_month_savings"] > 0
    assert len(body["category_forecasts"]) == 2
    assert len(body["cash_flow_projection"]) == 3


def test_budget_exhaustion_prediction():
    res = client.post(
        "/api/v1/ml/budget-exhaustion",
        json={
            "category": "SHOPPING",
            "budget_limit": 6000.0,
            "spent_so_far": 3000.0,
            "elapsed_days": 10,
            "total_days_in_month": 30,
        },
    )
    assert res.status_code == 200
    body = res.json()
    assert body["daily_burn_rate"] == 300.0
    assert body["estimated_days_until_exhausted"] == 10
    assert body["status"] == "AT_RISK"
