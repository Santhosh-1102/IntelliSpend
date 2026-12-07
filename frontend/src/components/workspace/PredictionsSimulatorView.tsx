import React, { useState } from 'react';
import { Calculator, ShieldAlert, TrendingUp } from 'lucide-react';
import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { MlAnomalyResponse, MlForecastResponse, WhatIfSimulationResponse } from '../../types/finance';
import { formatINR } from '../../utils/format';

interface PredictionsSimulatorViewProps {
  onSimulateWhatIf: (payload: {
    extraMonthlySavings: number;
    incomeChangePercent: number;
    categoryReductionPercents: Record<string, number>;
    oneTimePurchaseAmount: number;
    horizonMonths: number;
  }) => Promise<WhatIfSimulationResponse>;
  onRunMlForecast: () => Promise<MlForecastResponse>;
  onRunAnomalyCheck: (amount: number, merchant: string, category: string) => Promise<MlAnomalyResponse>;
}

export const PredictionsSimulatorView: React.FC<PredictionsSimulatorViewProps> = ({
  onSimulateWhatIf,
  onRunMlForecast,
  onRunAnomalyCheck,
}) => {
  const [extraSavings, setExtraSavings] = useState(5000);
  const [incomePct, setIncomePct] = useState(15);
  const [foodCutPct, setFoodCutPct] = useState(20);
  const [oneTimePurchase, setOneTimePurchase] = useState(75000);
  const [horizonMonths, setHorizonMonths] = useState(6);

  const [simResult, setSimResult] = useState<WhatIfSimulationResponse | null>(null);
  const [forecast, setForecast] = useState<MlForecastResponse | null>(null);
  const [anomalyTestAmt, setAnomalyTestAmt] = useState('18000');
  const [anomalyTestMerchant, setAnomalyTestMerchant] = useState('Unknown Electronics');
  const [anomalyResult, setAnomalyResult] = useState<MlAnomalyResponse | null>(null);

  const handleSimulate = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await onSimulateWhatIf({
      extraMonthlySavings: extraSavings,
      incomeChangePercent: incomePct,
      categoryReductionPercents: { FOOD: foodCutPct },
      oneTimePurchaseAmount: oneTimePurchase,
      horizonMonths,
    });
    setSimResult(res);
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          ML Forecasting &amp; What-If Simulator
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Predict next-month spending, test unusual-transaction alerts, and simulate major financial decisions.
        </p>
      </div>

      {/* ML Forecasting + Anomaly Check */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <div className="glass-card rounded-2xl p-5 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
              <TrendingUp className="h-4 w-4 text-sky-500" /> ML Expense Forecast
            </h2>
            <button
              type="button"
              onClick={async () => setForecast(await onRunMlForecast())}
              className="brand-gradient-bg rounded-xl px-3.5 py-1.5 text-xs font-semibold text-white"
            >
              Run Forecast
            </button>
          </div>
          {forecast ? (
            <div className="space-y-3 text-xs">
              <div className="grid grid-cols-3 gap-3">
                <div className="rounded-xl bg-slate-100 dark:bg-white/[0.04] p-3">
                  <div className="text-slate-500 dark:text-slate-400">Next Month Expense</div>
                  <div className="text-base font-bold tabular-nums text-rose-600 dark:text-rose-400 mt-1">
                    {formatINR(forecast.estimated_next_month_expense)}
                  </div>
                </div>
                <div className="rounded-xl bg-slate-100 dark:bg-white/[0.04] p-3">
                  <div className="text-slate-500 dark:text-slate-400">Est. Savings</div>
                  <div className="text-base font-bold tabular-nums text-emerald-600 dark:text-emerald-400 mt-1">
                    {formatINR(forecast.estimated_next_month_savings)}
                  </div>
                </div>
                <div className="rounded-xl bg-slate-100 dark:bg-white/[0.04] p-3">
                  <div className="text-slate-500 dark:text-slate-400">Expense / Salary</div>
                  <div className="text-base font-bold tabular-nums text-sky-600 dark:text-sky-400 mt-1">
                    {(forecast.salary_to_expense_ratio * 100).toFixed(1)}%
                  </div>
                </div>
              </div>
              <div className="text-slate-500 dark:text-slate-400">{forecast.methodology}</div>
            </div>
          ) : (
            <div className="text-xs text-slate-500 dark:text-slate-400">
              Click &ldquo;Run Forecast&rdquo; to project next-month category expenses and cash flow using Scikit-learn Ridge regression.
            </div>
          )}
        </div>

        <div className="glass-card rounded-2xl p-5 space-y-3">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <ShieldAlert className="h-4 w-4 text-amber-500" /> Isolation Forest Anomaly Alert Tester
          </h2>
          <div className="flex flex-wrap gap-2">
            <input
              type="number"
              value={anomalyTestAmt}
              onChange={(e) => setAnomalyTestAmt(e.target.value)}
              className="w-28 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-1.5 text-xs text-slate-900 dark:text-white"
              placeholder="Amount ₹"
            />
            <input
              type="text"
              value={anomalyTestMerchant}
              onChange={(e) => setAnomalyTestMerchant(e.target.value)}
              className="flex-1 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-1.5 text-xs text-slate-900 dark:text-white"
              placeholder="Merchant"
            />
            <button
              type="button"
              onClick={async () =>
                setAnomalyResult(await onRunAnomalyCheck(Number(anomalyTestAmt) || 18000, anomalyTestMerchant, 'FOOD'))
              }
              className="rounded-xl border border-amber-500/40 bg-amber-500/15 px-3.5 py-1.5 text-xs font-semibold text-amber-700 dark:text-amber-300"
            >
              Check Anomaly
            </button>
          </div>
          {anomalyResult && (
            <div
              className={`rounded-xl p-3 text-xs space-y-1 border ${
                anomalyResult.is_anomaly
                  ? 'border-amber-500/40 bg-amber-500/10 text-amber-900 dark:text-amber-200'
                  : 'border-emerald-500/30 bg-emerald-500/10 text-emerald-900 dark:text-emerald-200'
              }`}
            >
              <div className="font-semibold">
                {anomalyResult.is_anomaly
                  ? `Anomaly Alert (${anomalyResult.severity}, score ${anomalyResult.anomaly_score})`
                  : `Normal pattern (score ${anomalyResult.anomaly_score})`}
              </div>
              {anomalyResult.reasons.map((r, idx) => (
                <div key={idx}>• {r}</div>
              ))}
              <div className="text-[11px] opacity-80 pt-1">{anomalyResult.disclaimer}</div>
            </div>
          )}
        </div>
      </div>

      {/* What-If Simulator */}
      <form onSubmit={handleSimulate} className="glass-card rounded-2xl p-5 space-y-5">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <Calculator className="h-4 w-4 text-violet-500" /> What-If Financial Simulator
          </h2>
          <button type="submit" className="brand-gradient-bg rounded-xl px-5 py-2 text-xs font-semibold text-white">
            Simulate Scenario
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4 text-xs">
          <label className="space-y-1">
            <span className="text-slate-600 dark:text-slate-400">Extra Monthly Savings (₹)</span>
            <input
              type="number"
              value={extraSavings}
              onChange={(e) => setExtraSavings(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1">
            <span className="text-slate-600 dark:text-slate-400">Salary Change (%)</span>
            <input
              type="number"
              value={incomePct}
              onChange={(e) => setIncomePct(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1">
            <span className="text-slate-600 dark:text-slate-400">Cut Food Spending (%)</span>
            <input
              type="number"
              value={foodCutPct}
              onChange={(e) => setFoodCutPct(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1">
            <span className="text-slate-600 dark:text-slate-400">One-Time Purchase (₹)</span>
            <input
              type="number"
              value={oneTimePurchase}
              onChange={(e) => setOneTimePurchase(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1">
            <span className="text-slate-600 dark:text-slate-400">Horizon (Months)</span>
            <input
              type="number"
              min={1}
              max={60}
              value={horizonMonths}
              onChange={(e) => setHorizonMonths(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
        </div>

        {simResult && (
          <div className="space-y-4 pt-2">
            <div className="rounded-xl border border-violet-500/30 bg-violet-500/10 p-3.5 text-sm">
              <div className="font-semibold text-slate-900 dark:text-white">{simResult.verdict}</div>
              <div className="text-xs text-slate-600 dark:text-slate-300 mt-1">
                Simulated Monthly Savings: {formatINR(simResult.simulatedMonthlySavings)} • Projected Ending Balance:{' '}
                {formatINR(simResult.projectedEndingBalance)}
              </div>
            </div>
            <div className="h-60">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={simResult.trajectory}>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.18)" />
                  <XAxis dataKey="monthIndex" tickFormatter={(m) => `M${m}`} tick={{ fill: '#94a3b8', fontSize: 11 }} />
                  <YAxis tick={{ fill: '#94a3b8', fontSize: 11 }} />
                  <Tooltip formatter={(v: number) => formatINR(v)} />
                  <Line type="monotone" dataKey="baselineCumulativeSavings" name="Baseline" stroke="#64748b" strokeWidth={2} />
                  <Line type="monotone" dataKey="simulatedCumulativeSavings" name="Simulated" stroke="#a855f7" strokeWidth={3} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>
        )}
      </form>
    </div>
  );
};
