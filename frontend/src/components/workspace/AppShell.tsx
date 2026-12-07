import React from 'react';
import {
  BarChart3,
  Bell,
  Bot,
  CalendarClock,
  Landmark,
  LayoutDashboard,
  Moon,
  PieChart,
  Receipt,
  Search,
  Settings,
  Sun,
  TrendingUp,
  Zap,
} from 'lucide-react';
import { BrandLogo } from '../BrandLogo';

export type WorkspaceTab =
  | 'overview'
  | 'transactions'
  | 'accounts'
  | 'analytics'
  | 'budgets'
  | 'predictions'
  | 'subscriptions'
  | 'copilot'
  | 'automations'
  | 'settings';

interface AppShellProps {
  activeTab: WorkspaceTab;
  onSelectTab: (tab: WorkspaceTab) => void;
  userName: string;
  isDemo: boolean;
  unreadNotifications: number;
  darkMode: boolean;
  onToggleTheme: () => void;
  onReturnHome: () => void;
  children: React.ReactNode;
}

const NAV_ITEMS: Array<{ id: WorkspaceTab; label: string; icon: React.FC<{ className?: string }> }> = [
  { id: 'overview', label: 'Overview', icon: LayoutDashboard },
  { id: 'transactions', label: 'Transactions', icon: Receipt },
  { id: 'accounts', label: 'Accounts & Goals', icon: Landmark },
  { id: 'analytics', label: 'Analytics', icon: BarChart3 },
  { id: 'budgets', label: 'Budgets', icon: PieChart },
  { id: 'predictions', label: 'Predictions', icon: TrendingUp },
  { id: 'subscriptions', label: 'Subscriptions', icon: CalendarClock },
  { id: 'copilot', label: 'AI Copilot & RAG', icon: Bot },
  { id: 'automations', label: 'Automations', icon: Zap },
  { id: 'settings', label: 'Settings', icon: Settings },
];

export const AppShell: React.FC<AppShellProps> = ({
  activeTab,
  onSelectTab,
  userName,
  isDemo,
  unreadNotifications,
  darkMode,
  onToggleTheme,
  onReturnHome,
  children,
}) => (
  <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-[#060812] dark:text-slate-100 flex">
    {/* Sidebar */}
    <aside className="hidden lg:flex w-64 shrink-0 flex-col border-r border-slate-200 dark:border-white/10 bg-white/80 dark:bg-[#090d1b] p-4">
      <button type="button" onClick={onReturnHome} className="text-left px-2 py-2 mb-6">
        <BrandLogo />
      </button>

      <nav className="space-y-1 flex-1">
        {NAV_ITEMS.map((item) => {
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelectTab(item.id)}
              className={`w-full flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${
                active
                  ? 'brand-gradient-bg text-white shadow-glow'
                  : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-white/5'
              }`}
            >
              <item.icon className="h-4 w-4 shrink-0" />
              <span>{item.label}</span>
            </button>
          );
        })}
      </nav>

      {isDemo && (
        <div className="mt-4 rounded-xl border border-violet-500/30 bg-violet-500/10 p-3 text-xs text-violet-700 dark:text-violet-300">
          Interactive Demo Mode active. Connect backend or sign up anytime.
        </div>
      )}
    </aside>

    {/* Main Content */}
    <div className="flex-1 flex flex-col min-w-0">
      <header className="sticky top-0 z-20 border-b border-slate-200 dark:border-white/10 bg-white/85 dark:bg-[#080c19]/90 backdrop-blur-md px-5 py-3 flex items-center justify-between gap-4">
        <div className="flex items-center gap-3 flex-1 max-w-md">
          <div className="lg:hidden">
            <BrandLogo compact />
          </div>
          <div className="relative flex-1">
            <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              type="text"
              placeholder="Search anything..."
              onKeyDown={(e) => {
                if (e.key === 'Enter') onSelectTab('transactions');
              }}
              className="w-full rounded-xl border border-slate-200 dark:border-white/10 bg-slate-100 dark:bg-white/5 pl-9 pr-3 py-1.5 text-sm text-slate-900 dark:text-white focus:outline-none"
            />
          </div>
        </div>

        <div className="flex items-center gap-2.5">
          <button
            type="button"
            onClick={() => onSelectTab('automations')}
            aria-label="Open notifications"
            className="relative flex h-9 w-9 items-center justify-center rounded-xl border border-slate-200 dark:border-white/10 hover:bg-slate-100 dark:hover:bg-white/5"
          >
            <Bell className="h-4 w-4 text-slate-600 dark:text-slate-400" />
            {unreadNotifications > 0 && (
              <span className="absolute -top-1 -right-1 flex h-4 w-4 items-center justify-center rounded-full bg-rose-500 text-[10px] font-bold text-white">
                {unreadNotifications}
              </span>
            )}
          </button>

          <button
            type="button"
            onClick={onToggleTheme}
            aria-label="Toggle theme"
            className="flex h-9 w-9 items-center justify-center rounded-xl border border-slate-200 dark:border-white/10 hover:bg-slate-100 dark:hover:bg-white/5"
          >
            {darkMode ? <Sun className="h-4 w-4 text-slate-300" /> : <Moon className="h-4 w-4 text-slate-700" />}
          </button>

          <div className="flex items-center gap-2 rounded-xl border border-slate-200 dark:border-white/10 px-3 py-1.5">
            <span className="flex h-6 w-6 items-center justify-center rounded-full brand-gradient-bg text-xs font-bold text-white">
              {userName.charAt(0).toUpperCase()}
            </span>
            <span className="hidden sm:inline text-xs font-semibold text-slate-800 dark:text-white">
              {userName}
            </span>
          </div>
        </div>
      </header>

      {/* Mobile Nav Strip */}
      <div className="lg:hidden flex overflow-x-auto gap-1.5 px-4 py-2 border-b border-slate-200 dark:border-white/10">
        {NAV_ITEMS.map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => onSelectTab(item.id)}
            className={`shrink-0 rounded-lg px-3 py-1.5 text-xs font-medium ${
              activeTab === item.id ? 'brand-gradient-bg text-white' : 'bg-slate-200/70 dark:bg-white/5 text-slate-700 dark:text-slate-300'
            }`}
          >
            {item.label}
          </button>
        ))}
      </div>

      <main className="flex-1 p-5 sm:p-6 max-w-7xl w-full mx-auto">{children}</main>
    </div>
  </div>
);
