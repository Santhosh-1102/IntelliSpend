export type Role = 'ROLE_USER' | 'ROLE_ADMIN';
export type TransactionType = 'EXPENSE' | 'INCOME' | 'TRANSFER';
export type AccountType = 'SAVINGS' | 'SALARY' | 'CASH' | 'CREDIT_CARD' | 'INVESTMENT';

export interface UserProfile {
  id: number;
  email: string;
  name: string;
  role: Role;
  monthlyIncome: number;
  currency: string;
  active: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserProfile;
}

export interface AccountItem {
  id: number;
  userId: number;
  name: string;
  accountType: AccountType;
  balance: number;
  currency: string;
  institution?: string;
  createdAt: string;
}

export interface TransactionItem {
  id: number;
  userId: number;
  accountId: number;
  accountName: string;
  budgetId?: number | null;
  type: TransactionType;
  amount: number;
  category: string;
  merchant?: string | null;
  description: string;
  paymentMethod?: string | null;
  occurredAt: string;
  recurring: boolean;
  anomalyFlagged: boolean;
  createdAt: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface BudgetStatus {
  id: number;
  userId: number;
  category: string;
  budgetMonth: string;
  limitAmount: number;
  spentAmount: number;
  remainingAmount: number;
  utilizationPercent: number;
  alertThresholdPercent: number;
  thresholdReached: boolean;
  exceeded: boolean;
  estimatedDaysUntilExhausted?: number | null;
  description?: string | null;
}

export interface BudgetRecommendationResponse {
  monthlyIncome: number;
  recommendedSavings: number;
  allocations: Array<{
    category: string;
    suggestedAmount: number;
    historicalAverage: number;
    rationale: string;
  }>;
  advisoryNote: string;
}

export interface SavingsGoal {
  id: number;
  userId: number;
  name: string;
  targetAmount: number;
  currentAmount: number;
  remainingAmount: number;
  progressPercent: number;
  targetDate: string;
  monthlyContribution?: number | null;
}

export interface SubscriptionItem {
  id: number;
  userId: number;
  merchant: string;
  category: string;
  amount: number;
  previousAmount?: number | null;
  billingCycleDays: number;
  nextRenewalDate: string;
  priceIncreaseDetected: boolean;
  active: boolean;
}

export interface AnalyticsOverview {
  year: number;
  month: number;
  totalIncome: number;
  totalExpense: number;
  netSavings: number;
  savingsRatePercent: number;
  netWorth: number;
  categoryBreakdown: Array<{ category: string; totalAmount: number; sharePercent: number }>;
  topMerchants: Array<{ merchant: string; totalAmount: number; transactionCount: number }>;
  monthlyTrend: Array<{ month: string; income: number; expense: number; savings: number }>;
}

export interface WhatIfSimulationResponse {
  currentNetWorth: number;
  baselineMonthlyIncome: number;
  baselineMonthlyExpense: number;
  simulatedMonthlyIncome: number;
  simulatedMonthlyExpense: number;
  simulatedMonthlySavings: number;
  projectedEndingBalance: number;
  deltaVsBaseline: number;
  affordable: boolean;
  verdict: string;
  assumptions: string[];
  trajectory: Array<{
    monthIndex: number;
    baselineCumulativeSavings: number;
    simulatedCumulativeSavings: number;
  }>;
}

export interface ExtractedTransaction {
  amount: number | null;
  type: TransactionType;
  category: string;
  merchant?: string | null;
  description: string;
  paymentMethod?: string | null;
  occurredDate: string;
  confidence: number;
  requiresConfirmation: boolean;
}

export interface CopilotChatResponse {
  conversationId: number;
  answer: string;
  providerUsed: string;
  reasoningHighlights: string[];
  documentCitations: string[];
}

export interface RagDocument {
  id: number;
  title: string;
  documentType: string;
  chunkCount: number;
  createdAt: string;
}

export interface RagAskResponse {
  answer: string;
  providerUsed: string;
  sources: Array<{ documentId: number; documentTitle: string; snippet: string; score: number }>;
}

export interface AutomationRule {
  id: number;
  name: string;
  ruleType: 'BUDGET_THRESHOLD' | 'UNUSUAL_SPENDING' | 'SAVINGS_GOAL' | 'MONTHLY_REPORT';
  category?: string | null;
  thresholdValue?: number | null;
  channel: 'IN_APP' | 'EMAIL' | 'WEBHOOK';
  enabled: boolean;
  createdAt: string;
}

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  eventType: string;
  read: boolean;
  createdAt: string;
}

export interface MlForecastResponse {
  user_id: number;
  estimated_next_month_expense: number;
  estimated_next_month_savings: number;
  salary_to_expense_ratio: number;
  category_forecasts: Array<{
    category: string;
    predicted_next_month: number;
    trailing_average: number;
    trend_direction: string;
  }>;
  cash_flow_projection: Array<{
    month: string;
    predicted_expense: number;
    predicted_income: number;
    predicted_savings: number;
  }>;
  methodology: string;
}

export interface MlAnomalyResponse {
  user_id: number;
  transaction_id?: number | null;
  is_anomaly: boolean;
  anomaly_score: number;
  severity: string;
  alert_type: string;
  disclaimer: string;
  reasons: string[];
}
