import React from 'react';
import { CalendarClock, RefreshCw, TrendingUp } from 'lucide-react';
import type { SubscriptionItem } from '../../types/finance';
import { formatINR, formatShortDate } from '../../utils/format';

interface SubscriptionsViewProps {
  subscriptions: SubscriptionItem[];
  onDetectSubscriptions: () => Promise<void>;
}

export const SubscriptionsView: React.FC<SubscriptionsViewProps> = ({
  subscriptions,
  onDetectSubscriptions,
}) => {
  const totalMonthly = subscriptions.reduce((sum, s) => sum + Number(s.amount), 0);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Subscription Intelligence</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Estimated recurring spend:{' '}
            <span className="font-semibold text-slate-900 dark:text-white tabular-nums">{formatINR(totalMonthly)}/mo</span>
          </p>
        </div>
        <button
          type="button"
          onClick={onDetectSubscriptions}
          className="brand-gradient-bg inline-flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-semibold text-white"
        >
          <RefreshCw className="h-4 w-4" /> Detect from History
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {subscriptions.map((sub) => (
          <div key={sub.id} className="glass-card rounded-2xl p-5 space-y-3">
            <div className="flex items-center justify-between">
              <div className="text-base font-bold text-slate-900 dark:text-white">{sub.merchant}</div>
              {sub.priceIncreaseDetected && (
                <span className="inline-flex items-center gap-1 rounded-full bg-rose-500/20 px-2.5 py-0.5 text-[11px] font-semibold text-rose-600 dark:text-rose-300">
                  <TrendingUp className="h-3 w-3" /> Price Hike
                </span>
              )}
            </div>
            <div className="text-2xl font-bold tabular-nums text-violet-600 dark:text-violet-300">{formatINR(sub.amount)}</div>
            <div className="text-xs text-slate-500 dark:text-slate-400 flex items-center gap-1.5">
              <CalendarClock className="h-3.5 w-3.5" />
              Renews {formatShortDate(sub.nextRenewalDate)} • Every {sub.billingCycleDays}d
            </div>
            {sub.previousAmount && sub.priceIncreaseDetected && (
              <div className="text-xs text-amber-600 dark:text-amber-300">
                Previous charge: {formatINR(sub.previousAmount)}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};
