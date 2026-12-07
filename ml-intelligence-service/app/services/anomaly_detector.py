from datetime import timedelta
from typing import List

import numpy as np
from sklearn.ensemble import IsolationForest

from app.schemas import AnomalyDetectRequest, AnomalyDetectResponse, TransactionItem


def _category_stats(history: List[TransactionItem], category: str) -> tuple[float, float]:
    cat_amounts = [
        tx.amount for tx in history if tx.category.strip().upper() == category.strip().upper()
    ]
    if not cat_amounts:
        cat_amounts = [tx.amount for tx in history]
    if not cat_amounts:
        return 0.0, 0.0
    arr = np.array(cat_amounts, dtype=float)
    median = float(np.median(arr))
    mad = float(np.median(np.abs(arr - median)))
    std = float(np.std(arr))
    scale = max(mad * 1.4826, std, 1.0)
    return float(np.mean(arr)), scale


def _detect_duplicate(history: List[TransactionItem], candidate: TransactionItem) -> bool:
    cand_merchant = (candidate.merchant or "").strip().lower()
    for tx in history:
        same_amount = abs(tx.amount - candidate.amount) < 0.01
        same_merchant = (tx.merchant or "").strip().lower() == cand_merchant
        close_in_time = abs((candidate.occurred_at - tx.occurred_at).total_seconds()) <= 900
        if same_amount and same_merchant and close_in_time:
            return True
    return False


def _recent_burst_count(history: List[TransactionItem], candidate: TransactionItem) -> int:
    window_start = candidate.occurred_at - timedelta(hours=24)
    return sum(
        1 for tx in history if window_start <= tx.occurred_at <= candidate.occurred_at
    )


def detect_transaction_anomaly(request: AnomalyDetectRequest) -> AnomalyDetectResponse:
    history = [tx for tx in request.history if tx.type.upper() == "EXPENSE"]
    candidate = request.candidate
    reasons: List[str] = []
    score_components: List[float] = []

    if len(history) >= 5:
        mean_amt, scale = _category_stats(history, candidate.category)
        z_score = abs(candidate.amount - mean_amt) / scale
        if z_score >= 3.0 and candidate.amount > mean_amt * 2.0:
            reasons.append(
                f"Amount {candidate.amount:.2f} significantly exceeds normal {candidate.category} baseline ({mean_amt:.2f})"
            )
            score_components.append(min(1.0, z_score / 8.0))

        # Isolation Forest over [amount, log1p(amount), hour_of_day]
        features = np.array(
            [[tx.amount, np.log1p(tx.amount), tx.occurred_at.hour] for tx in history],
            dtype=float,
        )
        model = IsolationForest(contamination=0.1, random_state=42, n_estimators=100)
        model.fit(features)
        cand_vec = np.array(
            [[candidate.amount, np.log1p(candidate.amount), candidate.occurred_at.hour]],
            dtype=float,
        )
        pred = int(model.predict(cand_vec)[0])
        decision = float(model.decision_function(cand_vec)[0])
        if pred == -1 and candidate.amount > mean_amt:
            reasons.append("IsolationForest flagged transaction pattern as an outlier")
            score_components.append(min(1.0, max(0.35, 0.5 - decision)))

    known_merchants = {
        (tx.merchant or "").strip().lower() for tx in history if tx.merchant
    }
    cand_merchant = (candidate.merchant or "").strip().lower()
    if cand_merchant and known_merchants and cand_merchant not in known_merchants:
        avg_all = float(np.mean([tx.amount for tx in history])) if history else 0.0
        if avg_all > 0 and candidate.amount > avg_all * 2.5:
            reasons.append(f"Unfamiliar merchant '{candidate.merchant}' with high transaction value")
            score_components.append(0.45)

    if _detect_duplicate(history, candidate):
        reasons.append("Possible duplicate transaction within 15 minutes for the same merchant and amount")
        score_components.append(0.75)

    burst_count = _recent_burst_count(history, candidate)
    if len(history) >= 8 and burst_count >= 5:
        reasons.append(f"Elevated spending frequency ({burst_count} transactions in 24 hours)")
        score_components.append(0.4)

    anomaly_score = round(min(1.0, max(score_components) if score_components else 0.0), 4)
    is_anomaly = len(reasons) > 0 and anomaly_score >= 0.40

    if anomaly_score >= 0.75:
        severity = "HIGH"
    elif anomaly_score >= 0.40:
        severity = "MEDIUM"
    else:
        severity = "LOW"

    return AnomalyDetectResponse(
        user_id=request.user_id,
        transaction_id=candidate.transaction_id,
        is_anomaly=is_anomaly,
        anomaly_score=anomaly_score,
        severity=severity,
        reasons=reasons,
    )
