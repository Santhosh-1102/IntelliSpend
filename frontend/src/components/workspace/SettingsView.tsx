import React, { useState } from 'react';
import { LogOut, Save, Shield } from 'lucide-react';
import type { UserProfile } from '../../types/finance';

interface SettingsViewProps {
  user: UserProfile;
  isDemo: boolean;
  onUpdateProfile: (payload: { name: string; monthlyIncome: number; currency: string }) => Promise<void>;
  onLogout: () => void;
}

export const SettingsView: React.FC<SettingsViewProps> = ({
  user,
  isDemo,
  onUpdateProfile,
  onLogout,
}) => {
  const [name, setName] = useState(user.name);
  const [monthlyIncome, setMonthlyIncome] = useState(String(user.monthlyIncome));
  const [currency, setCurrency] = useState(user.currency || 'INR');
  const [savedMsg, setSavedMsg] = useState<string | null>(null);

  return (
    <div className="space-y-6 max-w-2xl">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Account &amp; Security Settings</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          {isDemo ? 'Interactive Demo Session (sign up for persistent cloud storage)' : 'Manage your IntelliSpend AI profile.'}
        </p>
      </div>

      <form
        onSubmit={async (e) => {
          e.preventDefault();
          await onUpdateProfile({ name, monthlyIncome: Number(monthlyIncome) || 0, currency });
          setSavedMsg('Profile updated.');
          setTimeout(() => setSavedMsg(null), 2500);
        }}
        className="glass-card rounded-2xl p-6 space-y-4"
      >
        <div className="flex items-center gap-2 text-xs font-semibold text-emerald-600 dark:text-emerald-400">
          <Shield className="h-4 w-4" /> Authenticated as {user.email} ({user.role})
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <label className="space-y-1 text-xs">
            <span className="text-slate-600 dark:text-slate-400">Full Name</span>
            <input
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1 text-xs">
            <span className="text-slate-600 dark:text-slate-400">Monthly Income</span>
            <input
              type="number"
              min={0}
              value={monthlyIncome}
              onChange={(e) => setMonthlyIncome(e.target.value)}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
          <label className="space-y-1 text-xs">
            <span className="text-slate-600 dark:text-slate-400">Currency</span>
            <input
              maxLength={3}
              value={currency}
              onChange={(e) => setCurrency(e.target.value.toUpperCase())}
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </label>
        </div>

        {savedMsg && <div className="text-xs text-emerald-600 dark:text-emerald-400">{savedMsg}</div>}

        <div className="flex items-center justify-between pt-2">
          <button type="submit" className="brand-gradient-bg inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-sm font-semibold text-white">
            <Save className="h-4 w-4" /> Save Changes
          </button>
          <button
            type="button"
            onClick={onLogout}
            className="inline-flex items-center gap-1.5 rounded-xl border border-rose-500/30 bg-rose-500/10 px-4 py-2 text-sm font-semibold text-rose-600 dark:text-rose-300"
          >
            <LogOut className="h-4 w-4" /> Sign Out
          </button>
        </div>
      </form>
    </div>
  );
};
