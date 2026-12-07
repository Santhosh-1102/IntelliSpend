import React, { useState } from 'react';
import { Bell, CheckCircle2, Plus, Trash2, Zap } from 'lucide-react';
import type { AutomationRule, NotificationItem } from '../../types/finance';
import { formatShortDate } from '../../utils/format';
import { CustomSelect } from '../CustomSelect';

interface AutomationsViewProps {
  rules: AutomationRule[];
  notifications: NotificationItem[];
  onCreateRule: (payload: {
    name: string;
    ruleType: AutomationRule['ruleType'];
    category: string;
    thresholdValue: number;
    channel: AutomationRule['channel'];
  }) => Promise<void>;
  onDeleteRule: (id: number) => Promise<void>;
  onMarkRead: (id: number) => Promise<void>;
}

export const AutomationsView: React.FC<AutomationsViewProps> = ({
  rules,
  notifications,
  onCreateRule,
  onDeleteRule,
  onMarkRead,
}) => {
  const [name, setName] = useState('');
  const [ruleType, setRuleType] = useState<AutomationRule['ruleType']>('BUDGET_THRESHOLD');
  const [category, setCategory] = useState('FOOD');
  const [thresholdValue, setThresholdValue] = useState('80');

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          Automated Workflows &amp; Notifications
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Event-driven Kafka workflows for budget thresholds, unusual spending alerts, and monthly summaries.
        </p>
      </div>

      <form
        onSubmit={async (e) => {
          e.preventDefault();
          await onCreateRule({
            name,
            ruleType,
            category,
            thresholdValue: Number(thresholdValue) || 80,
            channel: 'IN_APP',
          });
          setName('');
        }}
        className="glass-card rounded-2xl p-5 grid grid-cols-1 sm:grid-cols-5 gap-3"
      >
        <input
          required
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Rule name"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <CustomSelect
          ariaLabel="Automation Rule Type"
          value={ruleType}
          onChange={(v) => setRuleType(v as AutomationRule['ruleType'])}
          options={[
            { value: 'BUDGET_THRESHOLD', label: 'Budget Threshold (%)' },
            { value: 'UNUSUAL_SPENDING', label: 'Unusual Spending' },
            { value: 'SAVINGS_GOAL', label: 'Savings Goal' },
            { value: 'MONTHLY_REPORT', label: 'Monthly Report' },
          ]}
        />
        <input
          value={category}
          onChange={(e) => setCategory(e.target.value)}
          placeholder="Category"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <input
          type="number"
          value={thresholdValue}
          onChange={(e) => setThresholdValue(e.target.value)}
          placeholder="Threshold"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
        />
        <button type="submit" className="brand-gradient-bg inline-flex items-center justify-center gap-1.5 rounded-xl px-4 py-2 text-sm font-semibold text-white">
          <Plus className="h-4 w-4" /> Create Rule
        </button>
      </form>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <div className="glass-card rounded-2xl p-5 space-y-3">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <Zap className="h-4 w-4 text-violet-500" /> Active Rules
          </h2>
          {rules.map((r) => (
            <div key={r.id} className="flex items-center justify-between rounded-xl border border-slate-200 dark:border-white/10 p-3 text-sm">
              <div>
                <div className="font-semibold text-slate-900 dark:text-white">{r.name}</div>
                <div className="text-xs text-slate-500 dark:text-slate-400">
                  {r.ruleType} {r.category ? `• ${r.category}` : ''} {r.thresholdValue ? `• Threshold ${r.thresholdValue}` : ''}
                </div>
              </div>
              <button
                type="button"
                onClick={() => onDeleteRule(r.id)}
                className="rounded-lg p-1.5 text-slate-400 hover:text-rose-500"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
          ))}
        </div>

        <div className="glass-card rounded-2xl p-5 space-y-3">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <Bell className="h-4 w-4 text-sky-500" /> Notifications
          </h2>
          {notifications.map((n) => (
            <div
              key={n.id}
              className={`rounded-xl border p-3 text-xs space-y-1 ${
                n.read
                  ? 'border-slate-200 dark:border-white/5 bg-slate-50 dark:bg-white/[0.01] opacity-70'
                  : 'border-sky-500/30 bg-sky-500/10'
              }`}
            >
              <div className="flex items-center justify-between">
                <span className="font-semibold text-slate-900 dark:text-white">{n.title}</span>
                {!n.read && (
                  <button
                    type="button"
                    onClick={() => onMarkRead(n.id)}
                    className="inline-flex items-center gap-1 text-sky-600 dark:text-sky-300 hover:underline"
                  >
                    <CheckCircle2 className="h-3.5 w-3.5" /> Mark read
                  </button>
                )}
              </div>
              <div className="text-slate-700 dark:text-slate-300">{n.message}</div>
              <div className="text-[11px] text-slate-500">{formatShortDate(n.createdAt)}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
