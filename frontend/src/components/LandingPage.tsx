import React, { useState } from 'react';
import {
  ArrowRight,
  BarChart3,
  Calculator,
  Play,
  ShieldCheck,
  Sparkles,
  Sun,
  Moon,
  TrendingUp,
  Wallet,
  Zap,
} from 'lucide-react';
import {
  Area,
  AreaChart,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { BrandLogo } from './BrandLogo';
import { DEMO_ANALYTICS } from '../data/demoData';
import { formatINR } from '../utils/format';

interface LandingPageProps {
  darkMode: boolean;
  onToggleTheme: () => void;
  onOpenAuth: (mode: 'login' | 'register') => void;
  onLaunchDemo: () => void;
}

const DONUT_COLORS = ['#a855f7', '#ec4899', '#38bdf8', '#22c55e'];

export const LandingPage: React.FC<LandingPageProps> = ({
  darkMode,
  onToggleTheme,
  onOpenAuth,
  onLaunchDemo,
}) => {
  const [activeNav, setActiveNav] = useState<'Home' | 'Features' | 'Analytics' | 'Pricing' | 'FAQ'>('Home');

  const trendData = DEMO_ANALYTICS.monthlyTrend.map((m) => ({
    label: m.month.slice(5),
    Income: m.income,
    Expenses: m.expense,
  }));

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-[#060812] dark:text-slate-100 relative overflow-hidden">
      {/* Ambient radial glows */}
      <div
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 overflow-hidden"
      >
        <div className="absolute -top-40 -left-32 h-[540px] w-[540px] rounded-full bg-violet-600/20 blur-[130px]" />
        <div className="absolute top-1/4 -right-32 h-[520px] w-[520px] rounded-full bg-indigo-500/20 blur-[140px]" />
      </div>

      {/* Top Navigation */}
      <header className="relative z-20 mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
        <BrandLogo />

        <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-600 dark:text-slate-300">
          {(['Home', 'Features', 'Analytics', 'Pricing', 'FAQ'] as const).map((item) => {
            const href = `#${item.toLowerCase()}`;
            return (
              <a
                key={item}
                href={href}
                onClick={() => setActiveNav(item)}
                className={`relative py-1 transition-colors hover:text-slate-950 dark:hover:text-white ${
                  activeNav === item ? 'text-slate-950 dark:text-white' : ''
                }`}
              >
                {item}
                {activeNav === item && (
                  <span className="absolute inset-x-0 -bottom-0.5 h-0.5 rounded-full bg-gradient-to-r from-violet-500 to-sky-400" />
                )}
              </a>
            );
          })}
        </nav>

        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onToggleTheme}
            aria-label="Toggle color theme"
            className="flex h-9 w-9 items-center justify-center rounded-full border border-slate-200 dark:border-white/10 bg-white/70 dark:bg-white/5 text-slate-700 dark:text-slate-200 hover:bg-white dark:hover:bg-white/10 transition"
          >
            {darkMode ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
          </button>
          <button
            type="button"
            onClick={() => onOpenAuth('login')}
            className="hidden sm:inline-flex items-center rounded-full border border-slate-300 dark:border-white/15 px-4 py-2 text-sm font-medium text-slate-800 dark:text-slate-100 hover:bg-slate-100 dark:hover:bg-white/5 transition"
          >
            Sign In
          </button>
          <button
            type="button"
            onClick={() => onOpenAuth('register')}
            className="brand-gradient-bg inline-flex items-center gap-1.5 rounded-full px-5 py-2 text-sm font-semibold text-white shadow-glow hover:opacity-95 transition"
          >
            Get Started <ArrowRight className="h-4 w-4" />
          </button>
        </div>
      </header>

      {/* Hero Section */}
      <main id="home" className="relative z-10 mx-auto max-w-7xl px-6 pt-8 pb-16">
        <div className="grid grid-cols-1 items-center gap-12 lg:grid-cols-12">
          {/* Left Hero Copy */}
          <div className="lg:col-span-5 space-y-6">
            <div className="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-violet-500/10 px-3.5 py-1.5 text-xs font-medium text-violet-600 dark:text-violet-300">
              <Sparkles className="h-3.5 w-3.5 text-violet-400" />
              <span>AI-Powered Finance</span>
              <span className="h-1.5 w-1.5 rounded-full bg-emerald-400" />
              <span className="text-emerald-500 dark:text-emerald-400">Live</span>
            </div>

            <h1 className="text-4xl sm:text-5xl xl:text-[3.5rem] font-extrabold tracking-tight leading-[1.08]">
              Smarter Money.
              <span className="block brand-gradient-text">Brighter Future.</span>
            </h1>

            <p className="max-w-lg text-base sm:text-lg text-slate-600 dark:text-slate-300 leading-relaxed">
              Track, analyze and grow your wealth with AI-powered insights, smart budgeting,
              anomaly alerts, and personalized financial intelligence.
            </p>

            <div className="flex flex-wrap items-center gap-4 pt-1">
              <button
                type="button"
                onClick={() => onOpenAuth('register')}
                className="brand-gradient-bg inline-flex items-center gap-2 rounded-full px-7 py-3.5 text-sm font-semibold text-white shadow-glow hover:opacity-95 transition"
              >
                Get Started Free <ArrowRight className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={onLaunchDemo}
                className="inline-flex items-center gap-2.5 rounded-full border border-slate-300 dark:border-white/15 bg-white/70 dark:bg-white/5 px-6 py-3.5 text-sm font-semibold text-slate-800 dark:text-white hover:bg-slate-100 dark:hover:bg-white/10 transition"
              >
                <span className="flex h-6 w-6 items-center justify-center rounded-full bg-indigo-500/20 text-indigo-400">
                  <Play className="h-3 w-3 fill-current" />
                </span>
                Watch Demo
              </button>
            </div>

            <div className="grid grid-cols-3 gap-4 pt-4 border-t border-slate-200 dark:border-white/10 max-w-md">
              <div>
                <div className="text-lg font-bold text-slate-900 dark:text-white">100K+</div>
                <div className="text-xs text-slate-500 dark:text-slate-400">Active Users</div>
              </div>
              <div>
                <div className="text-lg font-bold text-slate-900 dark:text-white">4.9 ★</div>
                <div className="text-xs text-slate-500 dark:text-slate-400">User Rating</div>
              </div>
              <div>
                <div className="text-lg font-bold text-slate-900 dark:text-white">BCrypt + JWT</div>
                <div className="text-xs text-slate-500 dark:text-slate-400">Bank-Grade Auth</div>
              </div>
            </div>
          </div>

          {/* Right Floating Glass Dashboard Preview */}
          <div id="analytics" className="lg:col-span-7">
            <div className="glass-card rounded-2xl p-4 sm:p-5 shadow-glass">
              {/* Mock Window Header */}
              <div className="flex flex-wrap items-center justify-between gap-3 pb-4 border-b border-slate-200/70 dark:border-white/10">
                <div>
                  <div className="text-xs text-slate-500 dark:text-slate-400">Financial Overview</div>
                  <div className="text-base font-bold text-slate-900 dark:text-white">
                    Welcome back, Santhosh 👋
                  </div>
                </div>
                <span className="rounded-lg border border-slate-200 dark:border-white/10 bg-slate-100 dark:bg-white/5 px-3 py-1 text-xs font-medium text-slate-700 dark:text-slate-300">
                  This Month
                </span>
              </div>

              {/* 4 KPI Cards */}
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-4">
                {[
                  { label: 'Total Balance', value: formatINR(245000), delta: '+12.5%', positive: true },
                  { label: 'Monthly Income', value: formatINR(65000), delta: '+8.2%', positive: true },
                  { label: 'Monthly Expenses', value: formatINR(32500), delta: '-4.1%', positive: false },
                  { label: 'Savings', value: formatINR(32500), delta: '+16.7%', positive: true },
                ].map((kpi) => (
                  <div
                    key={kpi.label}
                    className="rounded-xl border border-slate-200/80 dark:border-white/10 bg-white/60 dark:bg-white/[0.03] p-3"
                  >
                    <div className="text-[11px] text-slate-500 dark:text-slate-400">{kpi.label}</div>
                    <div className="mt-1 text-base sm:text-lg font-bold tabular-nums text-slate-900 dark:text-white">
                      {kpi.value}
                    </div>
                    <div
                      className={`mt-1 text-[11px] font-semibold ${
                        kpi.positive ? 'text-emerald-500' : 'text-rose-400'
                      }`}
                    >
                      {kpi.delta}
                    </div>
                  </div>
                ))}
              </div>

              {/* Charts Row */}
              <div className="grid grid-cols-1 md:grid-cols-12 gap-4 pt-4">
                <div className="md:col-span-7 rounded-xl border border-slate-200/80 dark:border-white/10 bg-white/50 dark:bg-white/[0.02] p-3.5">
                  <div className="flex items-center justify-between mb-2">
                    <span className="text-xs font-semibold text-slate-800 dark:text-slate-200">
                      Spending Trend
                    </span>
                    <div className="flex items-center gap-3 text-[11px] text-slate-400">
                      <span className="flex items-center gap-1">
                        <span className="h-2 w-2 rounded-full bg-sky-400" /> Income
                      </span>
                      <span className="flex items-center gap-1">
                        <span className="h-2 w-2 rounded-full bg-violet-400" /> Expenses
                      </span>
                    </div>
                  </div>
                  <div className="h-40">
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={trendData}>
                        <defs>
                          <linearGradient id="previewInc" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="5%" stopColor="#38bdf8" stopOpacity={0.35} />
                            <stop offset="95%" stopColor="#38bdf8" stopOpacity={0} />
                          </linearGradient>
                          <linearGradient id="previewExp" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="5%" stopColor="#a855f7" stopOpacity={0.35} />
                            <stop offset="95%" stopColor="#a855f7" stopOpacity={0} />
                          </linearGradient>
                        </defs>
                        <XAxis dataKey="label" tick={{ fontSize: 10, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                        <YAxis hide />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: '#0f172a',
                            borderColor: 'rgba(255,255,255,0.1)',
                            borderRadius: '10px',
                            fontSize: '12px',
                          }}
                        />
                        <Area type="monotone" dataKey="Income" stroke="#38bdf8" strokeWidth={2} fill="url(#previewInc)" />
                        <Area type="monotone" dataKey="Expenses" stroke="#a855f7" strokeWidth={2} fill="url(#previewExp)" />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="md:col-span-5 rounded-xl border border-slate-200/80 dark:border-white/10 bg-white/50 dark:bg-white/[0.02] p-3.5">
                  <div className="text-xs font-semibold text-slate-800 dark:text-slate-200 mb-2">
                    Expense Breakdown
                  </div>
                  <div className="flex items-center gap-3">
                    <div className="h-32 w-32 shrink-0">
                      <ResponsiveContainer width="100%" height="100%">
                        <PieChart>
                          <Pie
                            data={DEMO_ANALYTICS.categoryBreakdown}
                            dataKey="sharePercent"
                            nameKey="category"
                            innerRadius={32}
                            outerRadius={50}
                            paddingAngle={3}
                          >
                            {DEMO_ANALYTICS.categoryBreakdown.map((entry, idx) => (
                              <Cell key={entry.category} fill={DONUT_COLORS[idx % DONUT_COLORS.length]} />
                            ))}
                          </Pie>
                        </PieChart>
                      </ResponsiveContainer>
                    </div>
                    <div className="space-y-1.5 text-[11px] flex-1">
                      {DEMO_ANALYTICS.categoryBreakdown.map((c, idx) => (
                        <div key={c.category} className="flex items-center justify-between">
                          <span className="flex items-center gap-1.5 text-slate-600 dark:text-slate-300 capitalize">
                            <span
                              className="h-2 w-2 rounded-full"
                              style={{ backgroundColor: DONUT_COLORS[idx % DONUT_COLORS.length] }}
                            />
                            {c.category.toLowerCase()}
                          </span>
                          <span className="font-semibold tabular-nums text-slate-900 dark:text-white">
                            {c.sharePercent}%
                          </span>
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              </div>

              {/* Recent Transaction Strip */}
              <div className="mt-4 flex items-center justify-between rounded-xl border border-slate-200/80 dark:border-white/10 bg-white/50 dark:bg-white/[0.02] px-3.5 py-2.5">
                <div className="flex items-center gap-3">
                  <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-rose-500/15 text-rose-400 text-xs font-bold">
                    S
                  </span>
                  <div>
                    <div className="text-xs font-semibold text-slate-900 dark:text-white">Swiggy</div>
                    <div className="text-[11px] text-slate-500 dark:text-slate-400">Food &amp; Dining • UPI</div>
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-xs font-bold tabular-nums text-rose-400">-₹450</div>
                  <div className="text-[10px] text-slate-500">Today</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Powerful Features Section */}
        <section id="features" className="pt-20">
          <div className="text-center space-y-2 mb-10">
            <div className="text-xs font-semibold uppercase tracking-[0.2em] text-violet-400">
              Powerful Features
            </div>
            <h2 className="text-2xl sm:text-3xl font-bold text-slate-900 dark:text-white">
              Everything You Need to Take Control
            </h2>
            <p className="text-sm text-slate-600 dark:text-slate-400 max-w-2xl mx-auto">
              From conversational AI guidance and NLP receipt parsing to Scikit-learn anomaly alerts and What-If simulations.
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {[
              {
                icon: Sparkles,
                title: 'AI Financial Copilot',
                desc: 'Ask natural-language affordability questions backed by your real income, expenses, and RAG documents.',
              },
              {
                icon: Wallet,
                title: 'Smart Budgeting',
                desc: 'Dynamic category budgets with threshold warnings, exhaustion forecasts, and AI allocation suggestions.',
              },
              {
                icon: TrendingUp,
                title: 'Predictive Analytics',
                desc: 'Scikit-learn Ridge & Pandas cash-flow forecasting across categories and upcoming months.',
              },
              {
                icon: Calculator,
                title: 'Financial Simulator',
                desc: 'Simulate salary raises, category cuts, and major purchases before committing a single rupee.',
              },
              {
                icon: ShieldCheck,
                title: 'Anomaly Alerts',
                desc: 'Isolation Forest & duplicate-spend detection flags unusual patterns for review without blocking you.',
              },
              {
                icon: Zap,
                title: 'Automated Workflows',
                desc: 'Event-driven Kafka alerts for 80% budget thresholds, subscription price hikes, and PDF statement parsing.',
              },
            ].map((feat) => (
              <div
                key={feat.title}
                className="glass-card rounded-2xl p-5 hover:border-violet-500/40 transition"
              >
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-violet-500/15 text-violet-400 mb-3.5">
                  <feat.icon className="h-5 w-5" />
                </div>
                <h3 className="text-base font-semibold text-slate-900 dark:text-white">{feat.title}</h3>
                <p className="mt-1.5 text-sm text-slate-600 dark:text-slate-400 leading-relaxed">
                  {feat.desc}
                </p>
              </div>
            ))}
          </div>
        </section>

        {/* Pricing + FAQ */}
        <section id="pricing" className="pt-20 grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="glass-card rounded-2xl p-6 flex flex-col justify-between">
            <div>
              <div className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-sky-400">
                <BarChart3 className="h-4 w-4" /> Self-Hosted &amp; Cloud Ready
              </div>
              <h3 className="mt-2 text-2xl font-bold text-slate-900 dark:text-white">
                Open Architecture. Zero Lock-in.
              </h3>
              <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">
                Run the full microservices stack locally via Docker Compose or explore interactively right now in Demo Mode.
              </p>
            </div>
            <div className="mt-6 flex flex-wrap gap-3">
              <button
                type="button"
                onClick={() => onOpenAuth('register')}
                className="brand-gradient-bg rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
              >
                Create Free Account
              </button>
              <button
                type="button"
                onClick={onLaunchDemo}
                className="rounded-xl border border-slate-300 dark:border-white/15 px-5 py-2.5 text-sm font-semibold text-slate-800 dark:text-slate-100"
              >
                Open Interactive Workspace
              </button>
            </div>
          </div>

          <div id="faq" className="glass-card rounded-2xl p-6 space-y-4">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white">Quick FAQ</h3>
            {[
              {
                q: 'How is my financial data secured?',
                a: 'Passwords use BCrypt hashing, APIs require stateless HMAC-SHA256 JWT tokens, and every query enforces strict user ownership.',
              },
              {
                q: 'Does IntelliSpend AI work without a Gemini API key?',
                a: 'Yes! Our built-in Financial Context Engine handles affordability analysis, NLP/CSV/PDF extraction, and RAG Q&A seamlessly offline.',
              },
            ].map((item) => (
              <div key={item.q} className="border-b border-slate-200/70 dark:border-white/10 pb-3 last:border-0 last:pb-0">
                <div className="text-sm font-semibold text-slate-900 dark:text-white">{item.q}</div>
                <div className="mt-1 text-xs text-slate-600 dark:text-slate-400">{item.a}</div>
              </div>
            ))}
          </div>
        </section>
      </main>
    </div>
  );
};
