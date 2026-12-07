import React, { Suspense, lazy, useCallback, useEffect, useState } from 'react';
import { api, ApiError } from './api/client';
import { AuthModal } from './components/AuthModal';
import { LandingPage } from './components/LandingPage';
import { AppShell, type WorkspaceTab } from './components/workspace/AppShell';

const AccountsGoalsView = lazy(() =>
  import('./components/workspace/AccountsGoalsView').then((m) => ({ default: m.AccountsGoalsView }))
);
const AnalyticsView = lazy(() =>
  import('./components/workspace/AnalyticsView').then((m) => ({ default: m.AnalyticsView }))
);
const AutomationsView = lazy(() =>
  import('./components/workspace/AutomationsView').then((m) => ({ default: m.AutomationsView }))
);
const BudgetsView = lazy(() =>
  import('./components/workspace/BudgetsView').then((m) => ({ default: m.BudgetsView }))
);
const CopilotRagView = lazy(() =>
  import('./components/workspace/CopilotRagView').then((m) => ({ default: m.CopilotRagView }))
);
const OverviewView = lazy(() =>
  import('./components/workspace/OverviewView').then((m) => ({ default: m.OverviewView }))
);
const PredictionsSimulatorView = lazy(() =>
  import('./components/workspace/PredictionsSimulatorView').then((m) => ({
    default: m.PredictionsSimulatorView,
  }))
);
const SettingsView = lazy(() =>
  import('./components/workspace/SettingsView').then((m) => ({ default: m.SettingsView }))
);
const SubscriptionsView = lazy(() =>
  import('./components/workspace/SubscriptionsView').then((m) => ({ default: m.SubscriptionsView }))
);
const TransactionsView = lazy(() =>
  import('./components/workspace/TransactionsView').then((m) => ({ default: m.TransactionsView }))
);
import {
  DEMO_ACCOUNTS,
  DEMO_ANALYTICS,
  DEMO_BUDGETS,
  DEMO_GOALS,
  DEMO_NOTIFICATIONS,
  DEMO_RULES,
  DEMO_SUBSCRIPTIONS,
  DEMO_TRANSACTIONS,
  DEMO_USER,
} from './data/demoData';
import type {
  AccountItem,
  AnalyticsOverview,
  AuthResponse,
  AutomationRule,
  BudgetStatus,
  ExtractedTransaction,
  NotificationItem,
  RagDocument,
  SavingsGoal,
  SubscriptionItem,
  TransactionItem,
  UserProfile,
} from './types/finance';

export const App: React.FC = () => {
  const [darkMode, setDarkMode] = useState(true);
  const [authModalMode, setAuthModalMode] = useState<'login' | 'register' | null>(null);
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('intellispend_token'));
  const [isDemo, setIsDemo] = useState(false);
  const [activeTab, setActiveTab] = useState<WorkspaceTab>('overview');
  const [toast, setToast] = useState<string | null>(null);

  const [user, setUser] = useState<UserProfile>(DEMO_USER);
  const [accounts, setAccounts] = useState<AccountItem[]>(DEMO_ACCOUNTS);
  const [transactions, setTransactions] = useState<TransactionItem[]>(DEMO_TRANSACTIONS);
  const [budgets, setBudgets] = useState<BudgetStatus[]>(DEMO_BUDGETS);
  const [goals, setGoals] = useState<SavingsGoal[]>(DEMO_GOALS);
  const [subscriptions, setSubscriptions] = useState<SubscriptionItem[]>(DEMO_SUBSCRIPTIONS);
  const [analytics, setAnalytics] = useState<AnalyticsOverview>(DEMO_ANALYTICS);
  const [documents, setDocuments] = useState<RagDocument[]>([]);
  const [rules, setRules] = useState<AutomationRule[]>(DEMO_RULES);
  const [notifications, setNotifications] = useState<NotificationItem[]>(DEMO_NOTIFICATIONS);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode);
  }, [darkMode]);

  const showToast = (msg: string) => {
    setToast(msg);
    setTimeout(() => setToast(null), 3500);
  };

  const loadWorkspaceData = useCallback(async (jwt: string) => {
    try {
      const [me, accs, txPage, bList, gList, sList, overview, docs, ruleList, notifList] =
        await Promise.all([
          api.getMe(jwt),
          api.listAccounts(jwt),
          api.searchTransactions(jwt, 'size=50'),
          api.listBudgets(jwt),
          api.listGoals(jwt),
          api.listSubscriptions(jwt),
          api.getAnalyticsOverview(jwt),
          api.listDocuments(jwt),
          api.listRules(jwt),
          api.listNotifications(jwt),
        ]);
      setUser(me);
      setAccounts(accs);
      setTransactions(txPage.content);
      setBudgets(bList);
      setGoals(gList);
      setSubscriptions(sList);
      setAnalytics(overview);
      setDocuments(docs);
      setRules(ruleList);
      setNotifications(notifList);
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        localStorage.removeItem('intellispend_token');
        setToken(null);
      } else {
        showToast(err instanceof Error ? err.message : 'Failed to refresh workspace');
      }
    }
  }, []);

  useEffect(() => {
    if (token && !isDemo) {
      void loadWorkspaceData(token);
    }
  }, [token, isDemo, loadWorkspaceData]);

  const handleAuthSuccess = (auth: AuthResponse) => {
    localStorage.setItem('intellispend_token', auth.accessToken);
    setToken(auth.accessToken);
    setUser(auth.user);
    setIsDemo(false);
    setAuthModalMode(null);
    setActiveTab('overview');
  };

  const handleLaunchDemo = () => {
    setIsDemo(true);
    setAuthModalMode(null);
    setUser(DEMO_USER);
    setAccounts(DEMO_ACCOUNTS);
    setTransactions(DEMO_TRANSACTIONS);
    setBudgets(DEMO_BUDGETS);
    setGoals(DEMO_GOALS);
    setSubscriptions(DEMO_SUBSCRIPTIONS);
    setAnalytics(DEMO_ANALYTICS);
    setRules(DEMO_RULES);
    setNotifications(DEMO_NOTIFICATIONS);
    setActiveTab('overview');
  };

  const handleLogout = () => {
    localStorage.removeItem('intellispend_token');
    setToken(null);
    setIsDemo(false);
  };

  if (!token && !isDemo) {
    return (
      <>
        <LandingPage
          darkMode={darkMode}
          onToggleTheme={() => setDarkMode((d) => !d)}
          onOpenAuth={(mode) => setAuthModalMode(mode)}
          onLaunchDemo={handleLaunchDemo}
        />
        {authModalMode && (
          <AuthModal
            initialMode={authModalMode}
            onClose={() => setAuthModalMode(null)}
            onSuccess={handleAuthSuccess}
            onLaunchDemo={handleLaunchDemo}
          />
        )}
      </>
    );
  }

  const unreadCount = notifications.filter((n) => !n.read).length;

  return (
    <>
      {toast && (
        <div className="fixed bottom-5 right-5 z-50 rounded-xl border border-violet-500/40 bg-[#11172b] px-4 py-2.5 text-xs font-medium text-white shadow-glass">
          {toast}
        </div>
      )}

      <AppShell
        activeTab={activeTab}
        onSelectTab={setActiveTab}
        userName={user.name}
        isDemo={isDemo}
        unreadNotifications={unreadCount}
        darkMode={darkMode}
        onToggleTheme={() => setDarkMode((d) => !d)}
        onReturnHome={handleLogout}
      >
        <Suspense
          fallback={
            <div className="glass-card rounded-2xl p-8 text-center text-sm text-slate-500 dark:text-slate-400">
              Loading workspace module...
            </div>
          }
        >
        {activeTab === 'overview' && (
          <OverviewView
            userName={user.name}
            accountsCount={accounts.length}
            analytics={analytics}
            transactions={transactions}
            budgets={budgets}
            notifications={notifications}
            onNavigate={(tab) => setActiveTab(tab as WorkspaceTab)}
          />
        )}

        {activeTab === 'transactions' && (
          <TransactionsView
            accounts={accounts}
            transactions={transactions}
            onGoToAccounts={() => setActiveTab('accounts')}
            onCreateTransaction={async (payload) => {
              if (isDemo || !token) {
                const acc = accounts.find((a) => a.id === payload.accountId) ?? accounts[0];
                const next: TransactionItem = {
                  id: Date.now(),
                  userId: user.id,
                  accountId: acc.id,
                  accountName: acc.name,
                  type: payload.type,
                  amount: payload.amount,
                  category: payload.category.toUpperCase(),
                  merchant: payload.merchant || null,
                  description: payload.description,
                  paymentMethod: payload.paymentMethod,
                  occurredAt: new Date().toISOString(),
                  recurring: payload.recurring,
                  anomalyFlagged: false,
                  createdAt: new Date().toISOString(),
                };
                setTransactions((prev) => [next, ...prev]);
                showToast('Transaction saved in demo workspace');
                return;
              }
              await api.createTransaction(token, payload);
              await loadWorkspaceData(token);
              showToast('Transaction recorded');
            }}
            onDeleteTransaction={async (id) => {
              if (isDemo || !token) {
                setTransactions((prev) => prev.filter((t) => t.id !== id));
                return;
              }
              await api.deleteTransaction(token, id);
              await loadWorkspaceData(token);
            }}
            onExtractText={async (text): Promise<ExtractedTransaction> => {
              if (isDemo || !token) {
                const match = text.match(/([0-9]+(?:\.[0-9]+)?)/);
                return {
                  amount: match ? Number(match[1]) : null,
                  type: 'EXPENSE',
                  category: text.toLowerCase().includes('dinner') ? 'FOOD' : 'OTHER',
                  merchant: null,
                  description: text.toLowerCase().includes('dinner') ? 'Dinner' : text,
                  paymentMethod: text.toLowerCase().includes('upi') ? 'UPI' : 'CARD',
                  occurredDate: new Date().toISOString().slice(0, 10),
                  confidence: match ? 0.92 : 0.45,
                  requiresConfirmation: !match,
                };
              }
              return api.extractTransactionText(token, text);
            }}
            onExtractCsv={async (csv) => {
              if (isDemo || !token) {
                return csv
                  .split(/\r?\n/)
                  .slice(1)
                  .filter(Boolean)
                  .map((line) => {
                    const [, desc = 'Row', amt = '0'] = line.split(',');
                    return {
                      amount: Number(amt) || 0,
                      type: 'EXPENSE' as const,
                      category: 'OTHER',
                      description: desc.trim(),
                      occurredDate: new Date().toISOString().slice(0, 10),
                      confidence: 0.9,
                      requiresConfirmation: false,
                    };
                  });
              }
              return api.extractTransactionCsv(token, csv);
            }}
            onExtractPdf={async (file) => {
              if (isDemo || !token) {
                showToast('PDF extraction requires live backend; parsed demo sample');
                return [
                  {
                    amount: 450,
                    type: 'EXPENSE',
                    category: 'FOOD',
                    merchant: 'Swiggy',
                    description: file.name,
                    paymentMethod: 'UPI',
                    occurredDate: new Date().toISOString().slice(0, 10),
                    confidence: 0.9,
                    requiresConfirmation: false,
                  },
                ];
              }
              return api.extractTransactionPdf(token, file);
            }}
          />
        )}

        {activeTab === 'accounts' && (
          <AccountsGoalsView
            accounts={accounts}
            goals={goals}
            onCreateAccount={async (payload) => {
              if (isDemo || !token) {
                setAccounts((prev) => [
                  ...prev,
                  {
                    id: Date.now(),
                    userId: user.id,
                    name: payload.name,
                    accountType: payload.accountType,
                    balance: payload.initialBalance,
                    currency: payload.currency,
                    institution: payload.institution,
                    createdAt: new Date().toISOString(),
                  },
                ]);
                return;
              }
              await api.createAccount(token, payload);
              await loadWorkspaceData(token);
            }}
            onTransfer={async (payload) => {
              if (isDemo || !token) {
                setAccounts((prev) =>
                  prev.map((a) => {
                    if (a.id === payload.fromAccountId) return { ...a, balance: a.balance - payload.amount };
                    if (a.id === payload.toAccountId) return { ...a, balance: a.balance + payload.amount };
                    return a;
                  })
                );
                showToast('Transfer completed');
                return;
              }
              await api.transfer(token, payload);
              await loadWorkspaceData(token);
              showToast('Transfer completed');
            }}
            onCreateGoal={async (payload) => {
              if (isDemo || !token) {
                setGoals((prev) => [
                  ...prev,
                  {
                    id: Date.now(),
                    userId: user.id,
                    name: payload.name,
                    targetAmount: payload.targetAmount,
                    currentAmount: payload.currentAmount,
                    remainingAmount: payload.targetAmount - payload.currentAmount,
                    progressPercent: 0,
                    targetDate: payload.targetDate,
                    monthlyContribution: payload.monthlyContribution,
                  },
                ]);
                return;
              }
              await api.createGoal(token, payload);
              await loadWorkspaceData(token);
            }}
            onContributeGoal={async (goalId, amount) => {
              if (isDemo || !token) {
                setGoals((prev) =>
                  prev.map((g) => {
                    if (g.id !== goalId) return g;
                    const curr = g.currentAmount + amount;
                    return {
                      ...g,
                      currentAmount: curr,
                      remainingAmount: Math.max(0, g.targetAmount - curr),
                      progressPercent: Math.min(100, (curr / g.targetAmount) * 100),
                    };
                  })
                );
                return;
              }
              await api.contributeGoal(token, goalId, amount);
              await loadWorkspaceData(token);
            }}
          />
        )}

        {activeTab === 'analytics' && <AnalyticsView analytics={analytics} />}

        {activeTab === 'budgets' && (
          <BudgetsView
            budgets={budgets}
            monthlyIncome={user.monthlyIncome}
            onCreateBudget={async (payload) => {
              if (isDemo || !token) {
                setBudgets((prev) => [
                  ...prev,
                  {
                    id: Date.now(),
                    userId: user.id,
                    category: payload.category.toUpperCase(),
                    budgetMonth: payload.budgetMonth,
                    limitAmount: payload.limitAmount,
                    spentAmount: 0,
                    remainingAmount: payload.limitAmount,
                    utilizationPercent: 0,
                    alertThresholdPercent: payload.alertThresholdPercent,
                    thresholdReached: false,
                    exceeded: false,
                    description: payload.description,
                  },
                ]);
                return;
              }
              await api.createBudget(token, payload);
              await loadWorkspaceData(token);
            }}
            onDeleteBudget={async (id) => {
              if (isDemo || !token) {
                setBudgets((prev) => prev.filter((b) => b.id !== id));
                return;
              }
              await api.deleteBudget(token, id);
              await loadWorkspaceData(token);
            }}
            onRecommendBudgets={async (income) => {
              if (isDemo || !token) {
                return {
                  monthlyIncome: income,
                  recommendedSavings: income * 0.2,
                  advisoryNote: 'AI-informed 50/30/20 allocation suggestion (non-binding).',
                  allocations: [
                    { category: 'RENT', suggestedAmount: income * 0.25, historicalAverage: 10000, rationale: 'Housing baseline' },
                    { category: 'FOOD', suggestedAmount: income * 0.15, historicalAverage: 5000, rationale: 'Dining & groceries' },
                    { category: 'TRANSPORTATION', suggestedAmount: income * 0.08, historicalAverage: 3000, rationale: 'Commute' },
                    { category: 'SHOPPING', suggestedAmount: income * 0.1, historicalAverage: 3000, rationale: 'Discretionary' },
                  ],
                };
              }
              return api.recommendBudgets(token, income);
            }}
          />
        )}

        {activeTab === 'predictions' && (
          <PredictionsSimulatorView
            onSimulateWhatIf={async (payload) => {
              if (isDemo || !token) {
                const baseInc = analytics.totalIncome;
                const baseExp = analytics.totalExpense;
                const simInc = baseInc * (1 + payload.incomeChangePercent / 100);
                const simExp = baseExp * (1 - (payload.categoryReductionPercents.FOOD ?? 0) / 300);
                const simSav = simInc - simExp + payload.extraMonthlySavings;
                let baseCum = analytics.netWorth;
                let simCum = analytics.netWorth - payload.oneTimePurchaseAmount;
                const trajectory = Array.from({ length: payload.horizonMonths }, (_, i) => {
                  baseCum += baseInc - baseExp;
                  simCum += simSav;
                  return {
                    monthIndex: i + 1,
                    baselineCumulativeSavings: Math.round(baseCum),
                    simulatedCumulativeSavings: Math.round(simCum),
                  };
                });
                return {
                  currentNetWorth: analytics.netWorth,
                  baselineMonthlyIncome: baseInc,
                  baselineMonthlyExpense: baseExp,
                  simulatedMonthlyIncome: Math.round(simInc),
                  simulatedMonthlyExpense: Math.round(simExp),
                  simulatedMonthlySavings: Math.round(simSav),
                  projectedEndingBalance: Math.round(simCum),
                  deltaVsBaseline: Math.round(simCum - baseCum),
                  affordable: simCum >= 0,
                  verdict:
                    simCum >= 0
                      ? `Affordable: projected balance stays positive at ₹${Math.round(simCum).toLocaleString('en-IN')}.`
                      : 'High risk: purchase pushes projected balance negative.',
                  assumptions: ['Trailing baseline averaged across recent months'],
                  trajectory,
                };
              }
              return api.simulateWhatIf(token, payload);
            }}
            onRunMlForecast={async () => {
              if (isDemo || !token) {
                return {
                  user_id: user.id,
                  estimated_next_month_expense: 34500,
                  estimated_next_month_savings: 30500,
                  salary_to_expense_ratio: 0.5308,
                  category_forecasts: [],
                  cash_flow_projection: [],
                  methodology: 'Scikit-learn Ridge trend blended with trailing 3-month aggregates (demo preview).',
                };
              }
              return api.mlForecast(token, {
                user_id: user.id,
                monthly_income: user.monthlyIncome || analytics.totalIncome,
                history: transactions.map((t) => ({
                  transaction_id: t.id,
                  amount: t.amount,
                  category: t.category,
                  merchant: t.merchant,
                  occurred_at: t.occurredAt,
                  type: t.type,
                })),
                horizon_months: 3,
              });
            }}
            onRunAnomalyCheck={async (amount, merchant, category) => {
              if (isDemo || !token) {
                const anomalous = amount > 5000;
                return {
                  user_id: user.id,
                  is_anomaly: anomalous,
                  anomaly_score: anomalous ? 0.82 : 0.12,
                  severity: anomalous ? 'HIGH' : 'LOW',
                  alert_type: 'ANOMALY_ALERT',
                  disclaimer: 'Automated anomaly alert for user review; not a definitive fraud determination.',
                  reasons: anomalous
                    ? [`Amount ₹${amount} significantly exceeds normal ${category} baseline`]
                    : [],
                };
              }
              return api.mlAnomalyDetect(token, {
                user_id: user.id,
                history: transactions.map((t) => ({
                  transaction_id: t.id,
                  amount: t.amount,
                  category: t.category,
                  merchant: t.merchant,
                  occurred_at: t.occurredAt,
                  type: t.type,
                })),
                candidate: {
                  amount,
                  category,
                  merchant,
                  occurred_at: new Date().toISOString(),
                  type: 'EXPENSE',
                },
              });
            }}
          />
        )}

        {activeTab === 'subscriptions' && (
          <SubscriptionsView
            subscriptions={subscriptions}
            onDetectSubscriptions={async () => {
              if (isDemo || !token) {
                showToast('Recurring subscription scan completed');
                return;
              }
              const detected = await api.detectSubscriptions(token);
              setSubscriptions(detected);
            }}
          />
        )}

        {activeTab === 'copilot' && (
          <CopilotRagView
            documents={documents}
            onChat={async (q) => {
              if (isDemo || !token) {
                const surplus = analytics.totalIncome - analytics.totalExpense;
                const buffer = analytics.netWorth + surplus;
                return {
                  conversationId: 1,
                  answer: `Based on your monthly income (${analytics.totalIncome.toLocaleString('en-IN')}) and expenses (${analytics.totalExpense.toLocaleString('en-IN')}), your net monthly surplus is ₹${surplus.toLocaleString('en-IN')} with total balances of ₹${analytics.netWorth.toLocaleString('en-IN')}. Available buffer is ₹${buffer.toLocaleString('en-IN')}.`,
                  providerUsed: 'CONTEXT_ENGINE_DEMO',
                  reasoningHighlights: [],
                  documentCitations: [],
                };
              }
              return api.copilotChat(token, {
                question: q,
                financialContext: {
                  monthlyIncome: user.monthlyIncome || analytics.totalIncome,
                  monthlyExpenses: analytics.totalExpense,
                  liquidSavings: analytics.netWorth,
                  upcomingCommitments: subscriptions.reduce((s, x) => s + x.amount, 0),
                  topCategories: analytics.categoryBreakdown.map((c) => c.category),
                },
              });
            }}
            onUploadDoc={async (title, documentType, content) => {
              if (isDemo || !token) {
                setDocuments((prev) => [
                  { id: Date.now(), title, documentType, chunkCount: 1, createdAt: new Date().toISOString() },
                  ...prev,
                ]);
                return;
              }
              await api.uploadTextDocument(token, { title, documentType, content });
              setDocuments(await api.listDocuments(token));
            }}
            onUploadPdfDoc={async (title, file) => {
              if (isDemo || !token) {
                setDocuments((prev) => [
                  { id: Date.now(), title, documentType: 'PDF', chunkCount: 2, createdAt: new Date().toISOString() },
                  ...prev,
                ]);
                return;
              }
              await api.uploadPdfDocument(token, title, 'PDF', file);
              setDocuments(await api.listDocuments(token));
            }}
            onAskDocs={async (q) => {
              if (isDemo || !token) {
                return {
                  answer: 'Demo RAG answer: Upload a bill or connect the backend to query indexed PDF/text chunks.',
                  providerUsed: 'DEMO_RAG',
                  sources: documents.map((d) => ({
                    documentId: d.id,
                    documentTitle: d.title,
                    snippet: d.title,
                    score: 0.9,
                  })),
                };
              }
              return api.askDocuments(token, q);
            }}
          />
        )}

        {activeTab === 'automations' && (
          <AutomationsView
            rules={rules}
            notifications={notifications}
            onCreateRule={async (payload) => {
              if (isDemo || !token) {
                setRules((prev) => [
                  { ...payload, id: Date.now(), enabled: true, createdAt: new Date().toISOString() },
                  ...prev,
                ]);
                return;
              }
              await api.createRule(token, payload);
              setRules(await api.listRules(token));
            }}
            onDeleteRule={async (id) => {
              if (isDemo || !token) {
                setRules((prev) => prev.filter((r) => r.id !== id));
                return;
              }
              await api.deleteRule(token, id);
              setRules(await api.listRules(token));
            }}
            onMarkRead={async (id) => {
              if (isDemo || !token) {
                setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
                return;
              }
              await api.markNotificationRead(token, id);
              setNotifications(await api.listNotifications(token));
            }}
          />
        )}

        {activeTab === 'settings' && (
          <SettingsView
            user={user}
            isDemo={isDemo}
            onUpdateProfile={async (payload) => {
              if (isDemo || !token) {
                setUser((u) => ({ ...u, ...payload }));
                return;
              }
              setUser(await api.updateMe(token, payload));
            }}
            onLogout={handleLogout}
          />
        )}
        </Suspense>
      </AppShell>
    </>
  );
};

export default App;
