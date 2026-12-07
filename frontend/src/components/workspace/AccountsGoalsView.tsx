import React, { useState } from 'react';
import { ArrowLeftRight, Landmark, Plus, Target } from 'lucide-react';
import type { AccountItem, AccountType, SavingsGoal } from '../../types/finance';
import { formatINR, formatShortDate } from '../../utils/format';

interface AccountsGoalsViewProps {
  accounts: AccountItem[];
  goals: SavingsGoal[];
  onCreateAccount: (payload: {
    name: string;
    accountType: AccountType;
    initialBalance: number;
    currency: string;
    institution: string;
  }) => Promise<void>;
  onTransfer: (payload: {
    fromAccountId: number;
    toAccountId: number;
    amount: number;
    description: string;
  }) => Promise<void>;
  onCreateGoal: (payload: {
    name: string;
    targetAmount: number;
    currentAmount: number;
    targetDate: string;
    monthlyContribution: number;
  }) => Promise<void>;
  onContributeGoal: (goalId: number, amount: number) => Promise<void>;
}

export const AccountsGoalsView: React.FC<AccountsGoalsViewProps> = ({
  accounts,
  goals,
  onCreateAccount,
  onTransfer,
  onCreateGoal,
  onContributeGoal,
}) => {
  const [accName, setAccName] = useState('');
  const [accType, setAccType] = useState<AccountType>('SAVINGS');
  const [accBalance, setAccBalance] = useState('');
  const [institution, setInstitution] = useState('');

  const [fromId, setFromId] = useState<number>(accounts[0]?.id ?? 1);
  const [toId, setToId] = useState<number>(accounts[1]?.id ?? accounts[0]?.id ?? 1);
  const [transferAmount, setTransferAmount] = useState('');

  const [goalName, setGoalName] = useState('');
  const [goalTarget, setGoalTarget] = useState('');
  const [goalDate, setGoalDate] = useState('2027-06-01');

  const netWorth = accounts.reduce((sum, a) => sum + Number(a.balance), 0);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Accounts &amp; Savings Goals</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Consolidated Net Worth: <span className="font-bold text-emerald-400 tabular-nums">{formatINR(netWorth)}</span>
          </p>
        </div>
      </div>

      {/* Account Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {accounts.map((acc) => (
          <div key={acc.id} className="glass-card rounded-2xl p-5 space-y-2">
            <div className="flex items-center justify-between">
              <span className="rounded-lg bg-indigo-500/15 px-2.5 py-0.5 text-xs font-semibold text-indigo-300">
                {acc.accountType}
              </span>
              <Landmark className="h-4 w-4 text-slate-400" />
            </div>
            <div className="text-base font-semibold text-slate-900 dark:text-white">{acc.name}</div>
            <div className="text-2xl font-bold tabular-nums text-slate-900 dark:text-white">
              {formatINR(acc.balance)}
            </div>
            <div className="text-xs text-slate-400">{acc.institution || 'Personal Account'}</div>
          </div>
        ))}
      </div>

      {/* Add Account & Transfer */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <form
          onSubmit={async (e) => {
            e.preventDefault();
            await onCreateAccount({
              name: accName,
              accountType: accType,
              initialBalance: Number(accBalance) || 0,
              currency: 'INR',
              institution,
            });
            setAccName('');
            setAccBalance('');
            setInstitution('');
          }}
          className="glass-card rounded-2xl p-5 space-y-3"
        >
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <Plus className="h-4 w-4 text-violet-400" /> Add Financial Account
          </h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <input
              required
              value={accName}
              onChange={(e) => setAccName(e.target.value)}
              placeholder="Account Name"
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
            <select
              value={accType}
              onChange={(e) => setAccType(e.target.value as AccountType)}
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-[#0f1526] px-3 py-2 text-sm text-slate-900 dark:text-white"
            >
              <option value="SAVINGS">Savings</option>
              <option value="SALARY">Salary</option>
              <option value="CASH">Cash Wallet</option>
              <option value="CREDIT_CARD">Credit Card</option>
              <option value="INVESTMENT">Investment</option>
            </select>
            <input
              type="number"
              value={accBalance}
              onChange={(e) => setAccBalance(e.target.value)}
              placeholder="Initial Balance (INR)"
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
            <input
              value={institution}
              onChange={(e) => setInstitution(e.target.value)}
              placeholder="Bank / Institution"
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </div>
          <button type="submit" className="brand-gradient-bg rounded-xl px-4 py-2 text-sm font-semibold text-white">
            Create Account
          </button>
        </form>

        <form
          onSubmit={async (e) => {
            e.preventDefault();
            if (!transferAmount || Number(transferAmount) <= 0) return;
            await onTransfer({
              fromAccountId: fromId,
              toAccountId: toId,
              amount: Number(transferAmount),
              description: 'Account transfer',
            });
            setTransferAmount('');
          }}
          className="glass-card rounded-2xl p-5 space-y-3"
        >
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <ArrowLeftRight className="h-4 w-4 text-sky-400" /> Atomic Account Transfer
          </h2>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <select
              value={fromId}
              onChange={(e) => setFromId(Number(e.target.value))}
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-[#0f1526] px-3 py-2 text-sm text-slate-900 dark:text-white"
            >
              {accounts.map((a) => (
                <option key={a.id} value={a.id}>
                  From: {a.name}
                </option>
              ))}
            </select>
            <select
              value={toId}
              onChange={(e) => setToId(Number(e.target.value))}
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-[#0f1526] px-3 py-2 text-sm text-slate-900 dark:text-white"
            >
              {accounts.map((a) => (
                <option key={a.id} value={a.id}>
                  To: {a.name}
                </option>
              ))}
            </select>
            <input
              type="number"
              min="0.01"
              step="0.01"
              required
              value={transferAmount}
              onChange={(e) => setTransferAmount(e.target.value)}
              placeholder="Amount (INR)"
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white"
            />
          </div>
          <button type="submit" className="brand-gradient-bg rounded-xl px-4 py-2 text-sm font-semibold text-white">
            Transfer Funds
          </button>
        </form>
      </div>

      {/* Savings Goals */}
      <div className="glass-card rounded-2xl p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <Target className="h-4 w-4 text-emerald-400" /> Savings Goals
          </h2>
          <form
            onSubmit={async (e) => {
              e.preventDefault();
              await onCreateGoal({
                name: goalName,
                targetAmount: Number(goalTarget),
                currentAmount: 0,
                targetDate: goalDate,
                monthlyContribution: 5000,
              });
              setGoalName('');
              setGoalTarget('');
            }}
            className="flex flex-wrap gap-2"
          >
            <input
              required
              value={goalName}
              onChange={(e) => setGoalName(e.target.value)}
              placeholder="Goal name"
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-1.5 text-xs text-slate-900 dark:text-white"
            />
            <input
              required
              type="number"
              min="1"
              value={goalTarget}
              onChange={(e) => setGoalTarget(e.target.value)}
              placeholder="Target ₹"
              className="w-28 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-1.5 text-xs text-slate-900 dark:text-white"
            />
            <input
              required
              type="date"
              value={goalDate}
              onChange={(e) => setGoalDate(e.target.value)}
              className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-1.5 text-xs text-slate-900 dark:text-white"
            />
            <button type="submit" className="brand-gradient-bg rounded-xl px-3.5 py-1.5 text-xs font-semibold text-white">
              Add Goal
            </button>
          </form>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {goals.map((g) => (
            <div key={g.id} className="rounded-xl border border-slate-200/80 dark:border-white/10 p-4 space-y-2.5">
              <div className="flex items-center justify-between">
                <div className="font-semibold text-slate-900 dark:text-white">{g.name}</div>
                <span className="text-xs text-slate-400">Target {formatShortDate(g.targetDate)}</span>
              </div>
              <div className="flex items-baseline justify-between text-xs">
                <span className="tabular-nums text-emerald-400 font-semibold">
                  {formatINR(g.currentAmount)} saved
                </span>
                <span className="tabular-nums text-slate-400">of {formatINR(g.targetAmount)}</span>
              </div>
              <div className="h-2.5 rounded-full bg-slate-200 dark:bg-white/10 overflow-hidden">
                <div
                  className="h-full rounded-full brand-gradient-bg"
                  style={{ width: `${Math.min(100, Number(g.progressPercent))}%` }}
                />
              </div>
              <div className="flex items-center justify-between pt-1">
                <span className="text-xs text-slate-400">{Number(g.progressPercent).toFixed(1)}% complete</span>
                <button
                  type="button"
                  onClick={() => onContributeGoal(g.id, 5000)}
                  className="rounded-lg border border-emerald-500/30 bg-emerald-500/10 px-2.5 py-1 text-xs font-semibold text-emerald-400 hover:bg-emerald-500/20"
                >
                  + ₹5,000
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
