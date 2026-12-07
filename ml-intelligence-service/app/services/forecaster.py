from typing import List

import numpy as np
import pandas as pd
from sklearn.linear_model import Ridge

from app.schemas import (
    BudgetExhaustionRequest,
    BudgetExhaustionResponse,
    CategoryForecast,
    ForecastRequest,
    ForecastResponse,
    MonthlyCashFlowForecast,
)


def _next_month_str(ym_period: pd.Period, offset: int) -> str:
    return str(ym_period + offset)


def _forecast_series(values: np.ndarray) -> float:
    if len(values) == 0:
        return 0.0
    if len(values) == 1:
        return float(values[0])
    if len(values) == 2:
        return float(max(0.0, 0.4 * values[0] + 0.6 * values[1]))

    x = np.arange(len(values), dtype=float).reshape(-1, 1)
    model = Ridge(alpha=1.0)
    model.fit(x, values)
    pred = float(model.predict(np.array([[float(len(values))]]))[0])
    # Blend linear trend with recent 3-month mean for stability
    recent_mean = float(np.mean(values[-3:]))
    blended = 0.55 * pred + 0.45 * recent_mean
    return round(max(0.0, blended), 2)


def forecast_finances(request: ForecastRequest) -> ForecastResponse:
    expenses = [tx for tx in request.history if tx.type.upper() == "EXPENSE"]
    if not expenses:
        base_period = pd.Timestamp.utcnow().to_period("M")
        projections = [
            MonthlyCashFlowForecast(
                month=_next_month_str(base_period, i),
                predicted_expense=0.0,
                predicted_income=round(request.monthly_income, 2),
                predicted_savings=round(request.monthly_income, 2),
            )
            for i in range(1, request.horizon_months + 1)
        ]
        return ForecastResponse(
            user_id=request.user_id,
            estimated_next_month_expense=0.0,
            estimated_next_month_savings=round(request.monthly_income, 2),
            salary_to_expense_ratio=0.0,
            category_forecasts=[],
            cash_flow_projection=projections,
            methodology="No historical expenses available; baseline income projection used.",
        )

    df = pd.DataFrame(
        [
            {
                "amount": tx.amount,
                "category": tx.category.strip().upper(),
                "month": pd.Timestamp(tx.occurred_at).to_period("M"),
            }
            for tx in expenses
        ]
    )

    monthly_totals = df.groupby("month")["amount"].sum().sort_index()
    last_period = monthly_totals.index[-1]

    # Category-wise forecasts
    category_forecasts: List[CategoryForecast] = []
    for cat, group in df.groupby("category"):
        cat_monthly = (
            group.groupby("month")["amount"]
            .sum()
            .reindex(monthly_totals.index, fill_value=0.0)
            .to_numpy(dtype=float)
        )
        pred_cat = _forecast_series(cat_monthly)
        trailing_avg = round(float(np.mean(cat_monthly)), 2)
        if pred_cat > trailing_avg * 1.05:
            direction = "UP"
        elif pred_cat < trailing_avg * 0.95:
            direction = "DOWN"
        else:
            direction = "STABLE"
        category_forecasts.append(
            CategoryForecast(
                category=str(cat),
                predicted_next_month=pred_cat,
                trailing_average=trailing_avg,
                trend_direction=direction,
            )
        )
    category_forecasts.sort(key=lambda c: c.predicted_next_month, reverse=True)

    # Multi-month cash flow projection using Ridge trend
    vals = monthly_totals.to_numpy(dtype=float)
    x = np.arange(len(vals), dtype=float).reshape(-1, 1)
    if len(vals) >= 3:
        model = Ridge(alpha=1.0)
        model.fit(x, vals)
        next_exp = _forecast_series(vals)
        slope = float(model.coef_[0])
    else:
        next_exp = _forecast_series(vals)
        slope = 0.0

    projections: List[MonthlyCashFlowForecast] = []
    for i in range(1, request.horizon_months + 1):
        proj_exp = round(max(0.0, next_exp + slope * (i - 1) * 0.5), 2)
        proj_sav = round(request.monthly_income - proj_exp, 2)
        projections.append(
            MonthlyCashFlowForecast(
                month=_next_month_str(last_period, i),
                predicted_expense=proj_exp,
                predicted_income=round(request.monthly_income, 2),
                predicted_savings=proj_sav,
            )
        )

    est_next = projections[0].predicted_expense
    est_savings = round(request.monthly_income - est_next, 2)
    ratio = round(est_next / request.monthly_income, 4) if request.monthly_income > 0 else 0.0

    return ForecastResponse(
        user_id=request.user_id,
        estimated_next_month_expense=est_next,
        estimated_next_month_savings=est_savings,
        salary_to_expense_ratio=ratio,
        category_forecasts=category_forecasts,
        cash_flow_projection=projections,
        methodology="Scikit-learn Ridge trend blended with trailing 3-month Pandas/NumPy aggregates.",
    )


def predict_budget_exhaustion(request: BudgetExhaustionRequest) -> BudgetExhaustionResponse:
    daily_rate = round(request.spent_so_far / request.elapsed_days, 2)
    remaining = round(request.budget_limit - request.spent_so_far, 2)
    projected_end = round(daily_rate * request.total_days_in_month, 2)

    if remaining <= 0:
        days_left = 0
        status = "EXHAUSTED"
        msg = f"Your {request.category} budget has already been exhausted."
    elif daily_rate <= 0:
        days_left = None
        status = "ON_TRACK"
        msg = f"No spending recorded yet for {request.category}."
    else:
        days_left = int(np.ceil(remaining / daily_rate))
        remaining_days_in_month = max(0, request.total_days_in_month - request.elapsed_days)
        if days_left <= remaining_days_in_month:
            status = "AT_RISK"
            msg = f"At your current spending rate, your {request.category} budget may be exhausted in {days_left} days."
        else:
            status = "ON_TRACK"
            msg = f"Your {request.category} budget is on track to last through the month."

    return BudgetExhaustionResponse(
        category=request.category.strip().upper(),
        daily_burn_rate=daily_rate,
        remaining_budget=remaining,
        estimated_days_until_exhausted=days_left,
        projected_month_end_spend=projected_end,
        status=status,
        advisory_message=msg,
    )
