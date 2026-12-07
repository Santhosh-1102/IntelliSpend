import type {
  AccountItem,
  AnalyticsOverview,
  AuthResponse,
  AutomationRule,
  BudgetRecommendationResponse,
  BudgetStatus,
  CopilotChatResponse,
  ExtractedTransaction,
  MlAnomalyResponse,
  MlForecastResponse,
  NotificationItem,
  PagedResponse,
  RagAskResponse,
  RagDocument,
  SavingsGoal,
  SubscriptionItem,
  TransactionItem,
  UserProfile,
  WhatIfSimulationResponse,
} from '../types/finance';

export class ApiError extends Error {
  status: number;
  code?: string;
  fieldErrors?: Record<string, string>;

  constructor(message: string, status: number, code?: string, fieldErrors?: Record<string, string>) {
    super(message);
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

async function request<T>(
  path: string,
  options: RequestInit & { token?: string | null } = {}
): Promise<T> {
  const { token, headers, ...rest } = options;
  const mergedHeaders = new Headers(headers);
  if (token) {
    mergedHeaders.set('Authorization', `Bearer ${token}`);
  }
  if (!(rest.body instanceof FormData) && !mergedHeaders.has('Content-Type') && rest.body !== undefined) {
    mergedHeaders.set('Content-Type', 'application/json');
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...rest,
    headers: mergedHeaders,
  });

  if (res.status === 204) {
    return undefined as T;
  }

  const text = await res.text();
  const json = text ? JSON.parse(text) : null;

  if (!res.ok) {
    throw new ApiError(
      json?.message ?? json?.detail ?? `Request failed (${res.status})`,
      res.status,
      json?.code,
      json?.fieldErrors
    );
  }
  return json as T;
}

export const api = {
  // Auth & User
  register: (body: { name: string; email: string; password: string; monthlyIncome?: number; currency?: string }) =>
    request<AuthResponse>('/api/v1/auth/register', { method: 'POST', body: JSON.stringify(body) }),

  login: (body: { email: string; password: string }) =>
    request<AuthResponse>('/api/v1/auth/login', { method: 'POST', body: JSON.stringify(body) }),

  getMe: (token: string) => request<UserProfile>('/api/v1/users/me', { token }),

  updateMe: (token: string, body: { name: string; monthlyIncome?: number; currency?: string }) =>
    request<UserProfile>('/api/v1/users/me', { method: 'PUT', token, body: JSON.stringify(body) }),

  changePassword: (token: string, body: { currentPassword: string; newPassword: string }) =>
    request<void>('/api/v1/users/me/change-password', { method: 'POST', token, body: JSON.stringify(body) }),

  // Accounts
  listAccounts: (token: string) => request<AccountItem[]>('/api/v1/accounts', { token }),
  createAccount: (token: string, body: Record<string, unknown>) =>
    request<AccountItem>('/api/v1/accounts', { method: 'POST', token, body: JSON.stringify(body) }),
  transfer: (token: string, body: Record<string, unknown>) =>
    request<void>('/api/v1/accounts/transfer', { method: 'POST', token, body: JSON.stringify(body) }),
  deleteAccount: (token: string, id: number) =>
    request<void>(`/api/v1/accounts/${id}`, { method: 'DELETE', token }),

  // Transactions
  searchTransactions: (token: string, query = '') =>
    request<PagedResponse<TransactionItem>>(`/api/v1/transactions${query ? `?${query}` : ''}`, { token }),
  createTransaction: (token: string, body: Record<string, unknown>) =>
    request<TransactionItem>('/api/v1/transactions', { method: 'POST', token, body: JSON.stringify(body) }),
  deleteTransaction: (token: string, id: number) =>
    request<void>(`/api/v1/transactions/${id}`, { method: 'DELETE', token }),

  // Budgets
  listBudgets: (token: string, month?: string) =>
    request<BudgetStatus[]>(`/api/v1/budgets${month ? `?month=${month}` : ''}`, { token }),
  createBudget: (token: string, body: Record<string, unknown>) =>
    request<BudgetStatus>('/api/v1/budgets', { method: 'POST', token, body: JSON.stringify(body) }),
  deleteBudget: (token: string, id: number) =>
    request<void>(`/api/v1/budgets/${id}`, { method: 'DELETE', token }),
  recommendBudgets: (token: string, monthlyIncome: number) =>
    request<BudgetRecommendationResponse>('/api/v1/budgets/recommendations', {
      method: 'POST',
      token,
      body: JSON.stringify({ monthlyIncome }),
    }),

  // Goals & Subscriptions
  listGoals: (token: string) => request<SavingsGoal[]>('/api/v1/goals', { token }),
  createGoal: (token: string, body: Record<string, unknown>) =>
    request<SavingsGoal>('/api/v1/goals', { method: 'POST', token, body: JSON.stringify(body) }),
  contributeGoal: (token: string, id: number, amount: number) =>
    request<SavingsGoal>(`/api/v1/goals/${id}/contribute?amount=${amount}`, { method: 'POST', token }),
  listSubscriptions: (token: string) => request<SubscriptionItem[]>('/api/v1/subscriptions', { token }),
  detectSubscriptions: (token: string) => request<SubscriptionItem[]>('/api/v1/subscriptions/detect', { method: 'POST', token }),

  // Analytics & Simulator
  getAnalyticsOverview: (token: string, year?: number, month?: number) => {
    const params = new URLSearchParams();
    if (year) params.set('year', String(year));
    if (month) params.set('month', String(month));
    const q = params.toString();
    return request<AnalyticsOverview>(`/api/v1/analytics/overview${q ? `?${q}` : ''}`, { token });
  },
  simulateWhatIf: (token: string, body: Record<string, unknown>) =>
    request<WhatIfSimulationResponse>('/api/v1/simulator/what-if', { method: 'POST', token, body: JSON.stringify(body) }),

  // AI Copilot, NLP/PDF, RAG, Automations
  copilotChat: (token: string, body: Record<string, unknown>) =>
    request<CopilotChatResponse>('/api/v1/ai/copilot/chat', { method: 'POST', token, body: JSON.stringify(body) }),
  extractTransactionText: (token: string, text: string) =>
    request<ExtractedTransaction>('/api/v1/ai/transactions/extract-text', {
      method: 'POST',
      token,
      body: JSON.stringify({ text }),
    }),
  extractTransactionCsv: (token: string, csvText: string) =>
    request<ExtractedTransaction[]>('/api/v1/ai/transactions/extract-csv', {
      method: 'POST',
      token,
      headers: { 'Content-Type': 'text/plain' },
      body: csvText,
    }),
  extractTransactionPdf: (token: string, file: File) => {
    const form = new FormData();
    form.append('file', file);
    return request<ExtractedTransaction[]>('/api/v1/ai/transactions/extract-pdf', { method: 'POST', token, body: form });
  },

  listDocuments: (token: string) => request<RagDocument[]>('/api/v1/documents', { token }),
  uploadTextDocument: (token: string, body: { title: string; documentType: string; content: string }) =>
    request<RagDocument>('/api/v1/documents', { method: 'POST', token, body: JSON.stringify(body) }),
  uploadPdfDocument: (token: string, title: string, documentType: string, file: File) => {
    const form = new FormData();
    form.append('title', title);
    form.append('documentType', documentType);
    form.append('file', file);
    return request<RagDocument>('/api/v1/documents/pdf', { method: 'POST', token, body: form });
  },
  askDocuments: (token: string, question: string) =>
    request<RagAskResponse>('/api/v1/documents/ask', { method: 'POST', token, body: JSON.stringify({ question }) }),

  listRules: (token: string) => request<AutomationRule[]>('/api/v1/automations', { token }),
  createRule: (token: string, body: Record<string, unknown>) =>
    request<AutomationRule>('/api/v1/automations', { method: 'POST', token, body: JSON.stringify(body) }),
  deleteRule: (token: string, id: number) => request<void>(`/api/v1/automations/${id}`, { method: 'DELETE', token }),
  listNotifications: (token: string) => request<NotificationItem[]>('/api/v1/notifications', { token }),
  markNotificationRead: (token: string, id: number) =>
    request<NotificationItem>(`/api/v1/notifications/${id}/read`, { method: 'PATCH', token }),

  // ML Intelligence (via gateway or AI service)
  mlForecast: (token: string, body: Record<string, unknown>) =>
    request<MlForecastResponse>('/api/v1/ml/forecast', { method: 'POST', token, body: JSON.stringify(body) }),
  mlAnomalyDetect: (token: string, body: Record<string, unknown>) =>
    request<MlAnomalyResponse>('/api/v1/ml/anomalies/detect', { method: 'POST', token, body: JSON.stringify(body) }),
};
