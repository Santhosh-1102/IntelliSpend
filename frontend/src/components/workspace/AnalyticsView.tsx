import React from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { AnalyticsOverview } from '../../types/finance';
import { formatINR } from '../../utils/format';

interface AnalyticsViewProps {
  analytics: AnalyticsOverview;
}

export const AnalyticsView: React.FC<AnalyticsViewProps> = ({ analytics }) => {
  const barData = analytics.monthlyTrend.map((m) => ({
    month: m.month.slice(5),
    Income: Number(m.income),
    Expense: Number(m.expense),
    Savings: Number(m.savings),
  }));

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Financial Analytics</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Income growth, savings rate ({Number(analytics.savingsRatePercent).toFixed(1)}%), and merchant intelligence.
        </p>
      </div>

      <div className="glass-card rounded-2xl p-5">
        <h2 className="text-base font-semibold text-slate-900 dark:text-white mb-4">
          6-Month Income vs Expense vs Net Savings
        </h2>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={barData}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
              <XAxis dataKey="month" tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <YAxis tick={{ fill: '#94a3b8', fontSize: 11 }} />
              <Tooltip
                formatter={(v: number) => formatINR(v)}
                contentStyle={{ backgroundColor: '#0f172a', borderColor: 'rgba(255,255,255,0.12)', borderRadius: '12px' }}
              />
              <Bar dataKey="Income" fill="#38bdf8" radius={[6, 6, 0, 0]} />
              <Bar dataKey="Expense" fill="#a855f7" radius={[6, 6, 0, 0]} />
              <Bar dataKey="Savings" fill="#22c55e" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <div className="glass-card rounded-2xl p-5">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white mb-3">Category Breakdown</h2>
          <div className="space-y-2.5">
            {analytics.categoryBreakdown.map((c) => (
              <div key={c.category} className="flex items-center justify-between text-sm">
                <span className="text-slate-700 dark:text-slate-200">{c.category}</span>
                <span className="tabular-nums font-semibold text-slate-900 dark:text-white">
                  {formatINR(c.totalAmount)} ({Number(c.sharePercent).toFixed(1)}%)
                </span>
              </div>
            ))}
          </div>
        </div>

        <div className="glass-card rounded-2xl p-5">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white mb-3">Top Merchants</h2>
          <div className="space-y-2.5">
            {analytics.topMerchants.map((m) => (
              <div key={m.merchant} className="flex items-center justify-between text-sm">
                <div>
                  <span className="font-medium text-slate-900 dark:text-white">{m.merchant}</span>
                  <span className="ml-2 text-xs text-slate-400">({m.transactionCount} txns)</span>
                </div>
                <span className="tabular-nums font-semibold text-rose-400">{formatINR(m.totalAmount)}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
