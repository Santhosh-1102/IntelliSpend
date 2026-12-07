from fastapi import FastAPI

from app.schemas import (
    AnomalyDetectRequest,
    AnomalyDetectResponse,
    BudgetExhaustionRequest,
    BudgetExhaustionResponse,
    ForecastRequest,
    ForecastResponse,
)
from app.services.anomaly_detector import detect_transaction_anomaly
from app.services.forecaster import forecast_finances, predict_budget_exhaustion

app = FastAPI(
    title="IntelliSpend ML Intelligence Service",
    version="1.0.0",
    description="Scikit-learn Isolation Forest anomaly alerts and Pandas/Ridge financial forecasting",
)


@app.get("/health")
def health() -> dict:
    return {"status": "UP", "service": "ml-intelligence-service"}


@app.post("/api/v1/ml/anomalies/detect", response_model=AnomalyDetectResponse)
def detect_anomaly(request: AnomalyDetectRequest) -> AnomalyDetectResponse:
    return detect_transaction_anomaly(request)


@app.post("/api/v1/ml/forecast", response_model=ForecastResponse)
def forecast(request: ForecastRequest) -> ForecastResponse:
    return forecast_finances(request)


@app.post("/api/v1/ml/budget-exhaustion", response_model=BudgetExhaustionResponse)
def budget_exhaustion(request: BudgetExhaustionRequest) -> BudgetExhaustionResponse:
    return predict_budget_exhaustion(request)
