from datetime import datetime
from typing import Dict, List, Optional

from pydantic import BaseModel, Field


class TransactionItem(BaseModel):
    transaction_id: Optional[int] = None
    amount: float = Field(gt=0)
    category: str = Field(min_length=1)
    merchant: Optional[str] = None
    occurred_at: datetime
    type: str = "EXPENSE"


class AnomalyDetectRequest(BaseModel):
    user_id: int
    history: List[TransactionItem] = Field(default_factory=list)
    candidate: TransactionItem


class AnomalyDetectResponse(BaseModel):
    user_id: int
    transaction_id: Optional[int]
    is_anomaly: bool
    anomaly_score: float
    severity: str
    alert_type: str = "ANOMALY_ALERT"
    disclaimer: str = (
        "Automated anomaly alert for user review; not a definitive fraud determination."
    )
    reasons: List[str]


class ForecastRequest(BaseModel):
    user_id: int
    monthly_income: float = Field(ge=0)
    history: List[TransactionItem] = Field(default_factory=list)
    horizon_months: int = Field(default=3, ge=1, le=12)


class CategoryForecast(BaseModel):
    category: str
    predicted_next_month: float
    trailing_average: float
    trend_direction: str


class MonthlyCashFlowForecast(BaseModel):
    month: str
    predicted_expense: float
    predicted_income: float
    predicted_savings: float


class ForecastResponse(BaseModel):
    user_id: int
    estimated_next_month_expense: float
    estimated_next_month_savings: float
    salary_to_expense_ratio: float
    category_forecasts: List[CategoryForecast]
    cash_flow_projection: List[MonthlyCashFlowForecast]
    methodology: str


class BudgetExhaustionRequest(BaseModel):
    category: str
    budget_limit: float = Field(gt=0)
    spent_so_far: float = Field(ge=0)
    elapsed_days: int = Field(ge=1, le=31)
    total_days_in_month: int = Field(default=30, ge=28, le=31)


class BudgetExhaustionResponse(BaseModel):
    category: str
    daily_burn_rate: float
    remaining_budget: float
    estimated_days_until_exhausted: Optional[int]
    projected_month_end_spend: float
    status: str
    advisory_message: str
