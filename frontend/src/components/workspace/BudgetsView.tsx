import React, { useState } from 'react';
import { Plus, Sparkles, Trash2 } from 'lucide-react';
import type { BudgetRecommendationResponse, BudgetStatus } from '../../types/finance';
import { formatINR } from '../../utils/format';

interface BudgetsViewProps {
  budgets: BudgetStatus[];
  monthlyIncome: number;
  onCreateBudget: (payload: {
    category: string;
    limitAmount: number;
    budgetMonth: string;
    alertThresholdPercent: number;
    description: string;
  }) => Promise<void>;
  onDeleteBudget: (id: number) => Promise<void>;
  onRecommendBudgets: (income: number) => Promise<BudgetRecommendationResponse>;
}

export const BudgetsView: React.FC<BudgetsViewProps> = ({
  budgets,
  monthlyIncome,
  onCreateBudget,
  onDeleteBudget,
  onRecommendBudgets,
}) => {
  const [category, setCategory] = useState('FOOD');
  const [limitAmount, setLimitAmount] = useState('');
  const [budgetMonth, setBudgetMonth] = useState(new Date().toISOString().slice(0, 7) + '-01');
  const [threshold, setThreshold] = useState('80');
  const [incomeInput, setIncomeInput] = useState(String(monthlyIncome || 45000));
  const [recommendations, setRecommendations] = useState<BudgetRecommendationResponse | null>(null);

  const handleRecommend = async () => {
    const rec = await onRecommendBudgets(Number(incomeInput) || 45000);
    setRecommendations(rec);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Smart Budgets</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Track category limits, burn-rate exhaustion estimates, and AI-recommended allocations.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <input
            type="number"
            value={incomeInput}
            onChange={(e) => setIncomeInput(e.target.value)}
            className="w-32 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-xs text-slate-900 dark:text-white"
            placeholder="Monthly Income"
          />
          <button
            type="button"
            onClick={handleRecommend}
            className="brand-gradient-bg inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs font-semibold text-white"
          >
            <Sparkles className="h-3.5 w-3.5" /> Suggest Budgets
          </button>
        </div>
      </div>

      {recommendations && (
        <div className="glass-card rounded-2xl p-5 border-violet-500/30 space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-semibold text-violet-700 dark:text-violet-300">
              AI Suggested Monthly Allocation (Recommended Savings: {formatINR(recommendations.recommendedSavings)})
            </h2>
          </div>
          <p className="text-xs text-slate-600 dark:text-slate-400">{recommendations.advisoryNote}</p>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            {recommendations.allocations.map((a) => (
              <div key={a.category} className="rounded-xl border border-slate-200 dark:border-white/10 bg-slate-50 dark:bg-white/[0.03] p-3">
                <div className="text-xs text-slate-500 dark:text-slate-400">{a.category}</div>
                <div className="text-base font-bold tabular-nums text-slate-900 dark:text-white mt-0.5">
                  {formatINR(a.suggestedAmount)}
                </div>
                <button
                  type="button"
                  onClick={() =>
                    onCreateBudget({
                      category: a.category,
                      limitAmount: a.suggestedAmount,
                      budgetMonth,
                      alertThresholdPercent: 80,
                      description: 'Adopted from AI recommendation',
                    })
                  }
                  className="mt-2 text-[11px] font-semibold text-sky-600 dark:text-sky-400 hover:underline"
                >
                  Apply Budget →
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Create Budget */}
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          await onCreateBudget({
            category,
            limitAmount: Number(limitAmount),
            budgetMonth,
            alertThresholdPercent: Number(threshold) || 80,
            description: `${category} monthly budget`,
          });
          setLimitAmount('');
        }}
        className="glass-card rounded-2xl p-5 grid grid-cols-1 sm:grid-cols-5 gap-3"
      >
        <input
          required
          value={category}
          onChange={(e) => setCategory(e.target.value)}
          placeholder="Category"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <input
          required
          type="number"
          min="1"
          value={limitAmount}
          onChange={(e) => setLimitAmount(e.target.value)}
          placeholder="Limit Amount (INR)"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <input
          required
          type="date"
          value={budgetMonth}
          onChange={(e) => setBudgetMonth(e.target.value)}
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <input
          type="number"
          min="1"
          max="100"
          value={threshold}
          onChange={(e) => setThreshold(e.target.value)}
          placeholder="Alert %"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <button type="submit" className="brand-gradient-bg inline-flex items-center justify-center gap-1.5 rounded-xl px-4 py-2 text-sm font-semibold text-white">
          <Plus className="h-4 w-4" /> Add Budget
        </button>
      </form>

      {/* Budget Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {budgets.map((b) => (
          <div key={b.id} className="glass-card rounded-2xl p-5 space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold text-slate-900 dark:text-white">{b.category}</span>
              <button
                type="button"
                onClick={() => onDeleteBudget(b.id)}
                className="rounded-lg p-1 text-slate-400 hover:text-rose-400"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
            <div className="flex justify-between text-xs text-slate-400">
              <span>Spent: {formatINR(b.spentAmount)}</span>
              <span>Limit: {formatINR(b.limitAmount)}</span>
            </div>
            <div className="h-2.5 rounded-full bg-slate-200 dark:bg-white/10 overflow-hidden">
              <div
                className={`h-full rounded-full ${
                  b.exceeded ? 'bg-rose-500' : b.thresholdReached ? 'bg-amber-400' : 'brand-gradient-bg'
                }`}
                style={{ width: `${Math.min(100, Number(b.utilizationPercent))}%` }}
              />
            </div>
            <div className="flex items-center justify-between text-xs">
              <span className={b.exceeded ? 'text-rose-400 font-semibold' : 'text-slate-400'}>
                {Number(b.utilizationPercent).toFixed(1)}% used
              </span>
              {b.estimatedDaysUntilExhausted !== null && b.estimatedDaysUntilExhausted !== undefined && (
                <span className="text-amber-400 font-medium">
                  Est. {b.estimatedDaysUntilExhausted}d left
                </span>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
