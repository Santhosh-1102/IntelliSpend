import React from 'react';
import { ArrowDownRight, ArrowUpRight, Landmark, PiggyBank, TrendingUp, Wallet, AlertTriangle } from 'lucide-react';
import {
  Area,
  AreaChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { AnalyticsOverview, BudgetStatus, NotificationItem, TransactionItem } from '../../types/finance';
import { formatINR, formatShortDate } from '../../utils/format';

interface OverviewViewProps {
  userName: string;
  accountsCount: number;
  analytics: AnalyticsOverview;
  transactions: TransactionItem[];
  budgets: BudgetStatus[];
  notifications: NotificationItem[];
  onNavigate: (tab: string) => void;
}

const DONUT_COLORS = ['#a855f7', '#ec4899', '#38bdf8', '#22c55e', '#f59e0b'];

export const OverviewView: React.FC<OverviewViewProps> = ({
  userName,
  accountsCount,
  analytics,
  transactions,
  budgets,
  notifications,
  onNavigate,
}) => {
  const trendData = analytics.monthlyTrend.map((pt) => ({
    month: pt.month.slice(5),
    Income: Number(pt.income),
    Expenses: Number(pt.expense),
  }));

  const kpis = [
    {
      label: 'Total Balance',
      value: formatINR(analytics.netWorth),
      delta: '+12.5%',
      positive: true,
      icon: Wallet,
      tint: 'text-indigo-400 bg-indigo-500/15',
    },
    {
      label: 'Monthly Income',
      value: formatINR(analytics.totalIncome),
      delta: '+8.2%',
      positive: true,
      icon: TrendingUp,
      tint: 'text-emerald-400 bg-emerald-500/15',
    },
    {
      label: 'Monthly Expenses',
      value: formatINR(analytics.totalExpense),
      delta: '-4.1%',
      positive: false,
      icon: ArrowDownRight,
      tint: 'text-rose-400 bg-rose-500/15',
    },
    {
      label: 'Savings',
      value: formatINR(analytics.netSavings),
      delta: `${Number(analytics.savingsRatePercent).toFixed(1)}% rate`,
      positive: Number(analytics.netSavings) >= 0,
      icon: PiggyBank,
      tint: 'text-sky-400 bg-sky-500/15',
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            Welcome back, {userName} 👋
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Here&apos;s your AI-powered financial overview for {analytics.year}-{String(analytics.month).padStart(2, '0')}
          </p>
        </div>
        <button
          type="button"
          onClick={() => onNavigate('copilot')}
          className="brand-gradient-bg rounded-xl px-4 py-2 text-sm font-semibold text-white shadow-glow hover:opacity-95 transition"
        >
          Ask AI Copilot
        </button>
      </div>

      {accountsCount === 0 && (
        <div className="glass-card rounded-2xl border-violet-500/40 bg-violet-500/10 p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-start gap-3.5">
            <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl brand-gradient-bg text-white shadow-glow">
              <Landmark className="h-5 w-5" />
            </span>
            <div>
              <h2 className="text-base font-bold text-slate-900 dark:text-white">
                Complete Your Setup: Add Your First Account Details
              </h2>
              <p className="mt-0.5 text-sm text-slate-600 dark:text-slate-300">
                Add a Savings, Salary, Cash Wallet, or Credit Card account first so IntelliSpend AI can track balances, record transactions, and generate insights.
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={() => onNavigate('accounts')}
            className="brand-gradient-bg shrink-0 rounded-xl px-5 py-2.5 text-sm font-semibold text-white shadow-glow hover:opacity-95 transition"
          >
            Add Account Details →
          </button>
        </div>
      )}

      {/* 4 KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {kpis.map((kpi) => (
          <div key={kpi.label} className="glass-card rounded-2xl p-4">
            <div className="flex items-center justify-between">
              <span className="text-xs font-medium text-slate-500 dark:text-slate-400">{kpi.label}</span>
              <span className={`flex h-8 w-8 items-center justify-center rounded-lg ${kpi.tint}`}>
                <kpi.icon className="h-4 w-4" />
              </span>
            </div>
            <div className="mt-2 text-2xl font-bold tabular-nums text-slate-900 dark:text-white">
              {kpi.value}
            </div>
            <div
              className={`mt-1.5 inline-flex items-center gap-1 text-xs font-semibold ${
                kpi.positive ? 'text-emerald-400' : 'text-rose-400'
              }`}
            >
              {kpi.positive ? <ArrowUpRight className="h-3.5 w-3.5" /> : <ArrowDownRight className="h-3.5 w-3.5" />}
              {kpi.delta}
            </div>
          </div>
        ))}
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <div className="lg:col-span-7 glass-card rounded-2xl p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900 dark:text-white">Your Spending Trend</h2>
            <div className="flex items-center gap-4 text-xs text-slate-400">
              <span className="flex items-center gap-1.5">
                <span className="h-2.5 w-2.5 rounded-full bg-sky-400" /> Income
              </span>
              <span className="flex items-center gap-1.5">
                <span className="h-2.5 w-2.5 rounded-full bg-violet-400" /> Expenses
              </span>
            </div>
          </div>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trendData}>
                <defs>
                  <linearGradient id="ovIncome" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#38bdf8" stopOpacity={0.35} />
                    <stop offset="95%" stopColor="#38bdf8" stopOpacity={0} />
                  </linearGradient>
                  <linearGradient id="ovExpense" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#a855f7" stopOpacity={0.35} />
                    <stop offset="95%" stopColor="#a855f7" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="month" tick={{ fontSize: 12, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <Tooltip
                  formatter={(v: number) => formatINR(v)}
                  contentStyle={{
                    backgroundColor: '#0f172a',
                    borderColor: 'rgba(255,255,255,0.12)',
                    borderRadius: '12px',
                  }}
                />
                <Area type="monotone" dataKey="Income" stroke="#38bdf8" strokeWidth={2.5} fill="url(#ovIncome)" />
                <Area type="monotone" dataKey="Expenses" stroke="#a855f7" strokeWidth={2.5} fill="url(#ovExpense)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="lg:col-span-5 glass-card rounded-2xl p-5 flex flex-col justify-between">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white mb-2">Expenses by Category</h2>
          {analytics.categoryBreakdown.length === 0 ? (
            <div className="py-16 text-center text-sm text-slate-400">No expense data yet for this month.</div>
          ) : (
            <div className="flex flex-col sm:flex-row items-center gap-4">
              <div className="h-48 w-48 shrink-0">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={analytics.categoryBreakdown}
                      dataKey="totalAmount"
                      nameKey="category"
                      innerRadius={48}
                      outerRadius={76}
                      paddingAngle={3}
                    >
                      {analytics.categoryBreakdown.map((item, idx) => (
                        <Cell key={item.category} fill={DONUT_COLORS[idx % DONUT_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip formatter={(v: number) => formatINR(v)} />
                  </PieChart>
                </ResponsiveContainer>
              </div>
              <div className="space-y-2.5 flex-1 w-full">
                {analytics.categoryBreakdown.slice(0, 5).map((cat, idx) => (
                  <div key={cat.category} className="flex items-center justify-between text-xs">
                    <span className="flex items-center gap-2 text-slate-600 dark:text-slate-300 capitalize">
                      <span
                        className="h-2.5 w-2.5 rounded-full"
                        style={{ backgroundColor: DONUT_COLORS[idx % DONUT_COLORS.length] }}
                      />
                      {cat.category.toLowerCase()}
                    </span>
                    <span className="font-semibold tabular-nums text-slate-900 dark:text-white">
                      {Number(cat.sharePercent).toFixed(0)}%
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Bottom Row: Recent Transactions + Budget & Alerts */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <div className="lg:col-span-7 glass-card rounded-2xl p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900 dark:text-white">Recent Transactions</h2>
            <button
              type="button"
              onClick={() => onNavigate('transactions')}
              className="text-xs font-semibold text-violet-400 hover:underline"
            >
              View all →
            </button>
          </div>
          <div className="divide-y divide-slate-200/70 dark:divide-white/10">
            {transactions.slice(0, 5).map((tx) => (
              <div key={tx.id} className="py-3 flex items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div
                    className={`flex h-9 w-9 items-center justify-center rounded-xl text-xs font-bold ${
                      tx.type === 'INCOME'
                        ? 'bg-emerald-500/15 text-emerald-400'
                        : 'bg-violet-500/15 text-violet-300'
                    }`}
                  >
                    {(tx.merchant ?? tx.category).charAt(0).toUpperCase()}
                  </div>
                  <div>
                    <div className="text-sm font-medium text-slate-900 dark:text-white">
                      {tx.merchant || tx.description}
                    </div>
                    <div className="text-xs text-slate-500 dark:text-slate-400">
                      {tx.category} • {tx.paymentMethod || tx.accountName}
                    </div>
                  </div>
                </div>
                <div className="text-right">
                  <div
                    className={`text-sm font-semibold tabular-nums ${
                      tx.type === 'INCOME' ? 'text-emerald-400' : 'text-rose-400'
                    }`}
                  >
                    {tx.type === 'INCOME' ? '+' : '-'}
                    {formatINR(tx.amount)}
                  </div>
                  <div className="text-[11px] text-slate-500">{formatShortDate(tx.occurredAt)}</div>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="lg:col-span-5 glass-card rounded-2xl p-5 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900 dark:text-white">Budgets &amp; Alerts</h2>
            <button
              type="button"
              onClick={() => onNavigate('budgets')}
              className="text-xs font-semibold text-violet-400 hover:underline"
            >
              Manage →
            </button>
          </div>

          <div className="space-y-3">
            {budgets.slice(0, 3).map((b) => (
              <div key={b.id} className="space-y-1">
                <div className="flex justify-between text-xs">
                  <span className="font-medium text-slate-700 dark:text-slate-200">{b.category}</span>
                  <span className="tabular-nums text-slate-400">
                    {formatINR(b.spentAmount)} / {formatINR(b.limitAmount)}
                  </span>
                </div>
                <div className="h-2 rounded-full bg-slate-200 dark:bg-white/10 overflow-hidden">
                  <div
                    className={`h-full rounded-full ${
                      b.exceeded ? 'bg-rose-500' : b.thresholdReached ? 'bg-amber-400' : 'brand-gradient-bg'
                    }`}
                    style={{ width: `${Math.min(100, Number(b.utilizationPercent))}%` }}
                  />
                </div>
              </div>
            ))}
          </div>

          {notifications.slice(0, 2).map((n) => (
            <div
              key={n.id}
              className="flex items-start gap-2.5 rounded-xl border border-amber-500/25 bg-amber-500/10 p-3 text-xs"
            >
              <AlertTriangle className="h-4 w-4 text-amber-400 shrink-0 mt-0.5" />
              <div>
                <div className="font-semibold text-slate-900 dark:text-white">{n.title}</div>
                <div className="text-slate-600 dark:text-slate-300 mt-0.5">{n.message}</div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
