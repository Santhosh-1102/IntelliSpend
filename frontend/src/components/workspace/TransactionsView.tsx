import React, { useEffect, useState } from 'react';
import { FileSpreadsheet, FileText, Landmark, Plus, Search, Sparkles, Trash2 } from 'lucide-react';
import type { AccountItem, ExtractedTransaction, TransactionItem, TransactionType } from '../../types/finance';
import { formatINR, formatShortDate } from '../../utils/format';
import { CustomSelect } from '../CustomSelect';

interface TransactionsViewProps {
  accounts: AccountItem[];
  transactions: TransactionItem[];
  onGoToAccounts: () => void;
  onCreateTransaction: (payload: {
    accountId: number;
    type: TransactionType;
    amount: number;
    category: string;
    merchant: string;
    description: string;
    paymentMethod: string;
    recurring: boolean;
  }) => Promise<void>;
  onDeleteTransaction: (id: number) => Promise<void>;
  onExtractText: (text: string) => Promise<ExtractedTransaction>;
  onExtractCsv: (csv: string) => Promise<ExtractedTransaction[]>;
  onExtractPdf: (file: File) => Promise<ExtractedTransaction[]>;
}

export const TransactionsView: React.FC<TransactionsViewProps> = ({
  accounts,
  transactions,
  onGoToAccounts,
  onCreateTransaction,
  onDeleteTransaction,
  onExtractText,
  onExtractCsv,
  onExtractPdf,
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState<'ALL' | TransactionType>('ALL');
  const [nlpInput, setNlpInput] = useState('I spent 450 rupees on dinner yesterday using UPI');
  const [extractedPreview, setExtractedPreview] = useState<ExtractedTransaction | null>(null);
  const [batchExtracted, setBatchExtracted] = useState<ExtractedTransaction[]>([]);
  const [busy, setBusy] = useState(false);

  const [accountId, setAccountId] = useState<string>(accounts[0] ? String(accounts[0].id) : '');
  const [type, setType] = useState<TransactionType>('EXPENSE');
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('FOOD');
  const [merchant, setMerchant] = useState('');
  const [description, setDescription] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [recurring, setRecurring] = useState(false);

  useEffect(() => {
    if (accounts.length > 0 && !accounts.some((a) => String(a.id) === accountId)) {
      setAccountId(String(accounts[0].id));
    }
  }, [accounts, accountId]);

  const filtered = transactions.filter((tx) => {
    const matchesType = typeFilter === 'ALL' || tx.type === typeFilter;
    const q = searchTerm.toLowerCase();
    const matchesSearch =
      !q ||
      tx.category.toLowerCase().includes(q) ||
      (tx.merchant ?? '').toLowerCase().includes(q) ||
      tx.description.toLowerCase().includes(q);
    return matchesType && matchesSearch;
  });

  const handleNlpExtract = async () => {
    if (!nlpInput.trim()) return;
    setBusy(true);
    try {
      const dto = await onExtractText(nlpInput);
      setExtractedPreview(dto);
      if (dto.amount) setAmount(String(dto.amount));
      setType(dto.type);
      setCategory(dto.category || 'OTHER');
      setMerchant(dto.merchant || '');
      setDescription(dto.description || nlpInput);
      setPaymentMethod(dto.paymentMethod || 'UPI');
    } finally {
      setBusy(false);
    }
  };

  const handleManualSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (accounts.length === 0 || !amount || Number(amount) <= 0) return;
    setBusy(true);
    try {
      await onCreateTransaction({
        accountId: Number(accountId || accounts[0].id),
        type,
        amount: Number(amount),
        category,
        merchant,
        description,
        paymentMethod,
        recurring,
      });
      setAmount('');
      setMerchant('');
      setDescription('');
      setExtractedPreview(null);
    } finally {
      setBusy(false);
    }
  };

  const handleCsvUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setBusy(true);
    try {
      const text = await file.text();
      setBatchExtracted(await onExtractCsv(text));
    } finally {
      setBusy(false);
    }
  };

  const handlePdfUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setBusy(true);
    try {
      setBatchExtracted(await onExtractPdf(file));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Intelligent Transactions</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Record manually, extract from natural language, or parse CSV &amp; PDF bank statements.
        </p>
      </div>

      {accounts.length === 0 && (
        <div className="glass-card rounded-2xl border-amber-500/40 bg-amber-500/10 p-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5 text-sm text-amber-800 dark:text-amber-200">
            <Landmark className="h-4 w-4 shrink-0 text-amber-500" />
            <span>You need at least one financial account before recording transactions.</span>
          </div>
          <button
            type="button"
            onClick={onGoToAccounts}
            className="brand-gradient-bg rounded-xl px-4 py-2 text-xs font-semibold text-white"
          >
            Add Account Details →
          </button>
        </div>
      )}

      {/* AI NLP + Statement Extraction Strip */}
      <div className="glass-card rounded-2xl p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2 text-sm font-semibold text-violet-600 dark:text-violet-400">
            <Sparkles className="h-4 w-4" /> AI Transaction Extractor
          </div>
          <div className="flex items-center gap-2">
            <label className="cursor-pointer inline-flex items-center gap-1.5 rounded-xl border border-slate-300 dark:border-white/15 px-3 py-1.5 text-xs font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-white/5">
              <FileSpreadsheet className="h-3.5 w-3.5 text-sky-500" /> Import CSV
              <input type="file" accept=".csv" onChange={handleCsvUpload} className="hidden" />
            </label>
            <label className="cursor-pointer inline-flex items-center gap-1.5 rounded-xl border border-slate-300 dark:border-white/15 px-3 py-1.5 text-xs font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-white/5">
              <FileText className="h-3.5 w-3.5 text-violet-500" /> Import PDF
              <input type="file" accept=".pdf" onChange={handlePdfUpload} className="hidden" />
            </label>
          </div>
        </div>

        <div className="flex flex-col sm:flex-row gap-3">
          <input
            type="text"
            value={nlpInput}
            onChange={(e) => setNlpInput(e.target.value)}
            placeholder="e.g. I spent 450 rupees on dinner yesterday using UPI"
            className="flex-1 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-4 py-2.5 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
          />
          <button
            type="button"
            disabled={busy}
            onClick={handleNlpExtract}
            className="brand-gradient-bg rounded-xl px-5 py-2.5 text-sm font-semibold text-white hover:opacity-95 disabled:opacity-50"
          >
            Extract Fields
          </button>
        </div>

        {extractedPreview && (
          <div className="rounded-xl border border-violet-500/30 bg-violet-500/10 p-3 text-xs flex flex-wrap items-center justify-between gap-2">
            <div>
              <span className="font-semibold text-violet-700 dark:text-violet-300">
                Confidence {(extractedPreview.confidence * 100).toFixed(0)}%
              </span>
              {extractedPreview.requiresConfirmation && (
                <span className="ml-2 rounded-full bg-amber-500/20 px-2 py-0.5 text-amber-700 dark:text-amber-300">
                  Confirmation recommended
                </span>
              )}
              <span className="ml-2 text-slate-700 dark:text-slate-300">
                Fields populated below — review and click &ldquo;Save&rdquo;.
              </span>
            </div>
          </div>
        )}

        {batchExtracted.length > 0 && (
          <div className="rounded-xl border border-sky-500/30 bg-sky-500/10 p-3 text-xs space-y-2">
            <div className="font-semibold text-sky-700 dark:text-sky-300">
              Parsed {batchExtracted.length} candidate statement transactions:
            </div>
            <div className="space-y-1 max-h-36 overflow-y-auto">
              {batchExtracted.map((item, idx) => (
                <div key={idx} className="flex items-center justify-between text-slate-700 dark:text-slate-200">
                  <span>
                    {item.occurredDate} • {item.description} ({item.category})
                  </span>
                  <span className="font-semibold tabular-nums">
                    {item.amount ? formatINR(item.amount) : 'Needs amount'}
                  </span>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Add Transaction Form */}
      <form onSubmit={handleManualSubmit} className="glass-card rounded-2xl p-5 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
        <CustomSelect
          ariaLabel="Select Account"
          value={accountId}
          onChange={setAccountId}
          placeholder="No accounts yet"
          options={accounts.map((a) => ({ value: String(a.id), label: a.name }))}
        />

        <CustomSelect
          ariaLabel="Select Transaction Type"
          value={type}
          onChange={(v) => setType(v as TransactionType)}
          options={[
            { value: 'EXPENSE', label: 'Expense' },
            { value: 'INCOME', label: 'Income' },
          ]}
        />

        <input
          type="number"
          step="0.01"
          min="0.01"
          required
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          placeholder="Amount (INR)"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
        />

        <input
          type="text"
          required
          value={category}
          onChange={(e) => setCategory(e.target.value)}
          placeholder="Category (e.g. FOOD)"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
        />

        <input
          type="text"
          value={merchant}
          onChange={(e) => setMerchant(e.target.value)}
          placeholder="Merchant (e.g. Swiggy)"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
        />

        <input
          type="text"
          required
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Description"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
        />

        <input
          type="text"
          value={paymentMethod}
          onChange={(e) => setPaymentMethod(e.target.value)}
          placeholder="Payment method (UPI / CARD)"
          className="rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
        />

        <div className="flex items-center justify-between gap-2">
          <label className="flex items-center gap-1.5 text-xs text-slate-600 dark:text-slate-400">
            <input
              type="checkbox"
              checked={recurring}
              onChange={(e) => setRecurring(e.target.checked)}
              className="rounded border-slate-300 dark:border-white/20"
            />
            Recurring
          </label>
          <button
            type="submit"
            disabled={busy || accounts.length === 0}
            className="brand-gradient-bg inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-sm font-semibold text-white disabled:opacity-50"
          >
            <Plus className="h-4 w-4" /> Save
          </button>
        </div>
      </form>

      {/* Search & Table */}
      <div className="glass-card rounded-2xl p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="relative flex-1 min-w-[220px]">
            <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search merchant, category, description..."
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 pl-9 pr-3 py-2 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
            />
          </div>
          <div className="flex gap-2">
            {(['ALL', 'EXPENSE', 'INCOME'] as const).map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => setTypeFilter(t)}
                className={`rounded-xl px-3 py-1.5 text-xs font-semibold transition ${
                  typeFilter === t
                    ? 'brand-gradient-bg text-white'
                    : 'border border-slate-300 dark:border-white/10 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-white/5'
                }`}
              >
                {t}
              </button>
            ))}
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase text-slate-500 dark:text-slate-400 border-b border-slate-200 dark:border-white/10">
              <tr>
                <th className="py-2.5 pr-4">Date</th>
                <th className="py-2.5 pr-4">Merchant / Description</th>
                <th className="py-2.5 pr-4">Category</th>
                <th className="py-2.5 pr-4">Account</th>
                <th className="py-2.5 pr-4 text-right">Amount</th>
                <th className="py-2.5 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200/60 dark:divide-white/5">
              {filtered.map((tx) => (
                <tr key={tx.id} className="hover:bg-slate-100/60 dark:hover:bg-white/[0.02]">
                  <td className="py-3 pr-4 text-xs text-slate-500 dark:text-slate-400">{formatShortDate(tx.occurredAt)}</td>
                  <td className="py-3 pr-4">
                    <div className="font-medium text-slate-900 dark:text-white">{tx.merchant || tx.description}</div>
                    <div className="text-xs text-slate-500 dark:text-slate-400">{tx.description}</div>
                  </td>
                  <td className="py-3 pr-4">
                    <span className="rounded-lg bg-violet-500/15 px-2.5 py-0.5 text-xs font-medium text-violet-700 dark:text-violet-300">
                      {tx.category}
                    </span>
                  </td>
                  <td className="py-3 pr-4 text-xs text-slate-500 dark:text-slate-400">{tx.accountName}</td>
                  <td
                    className={`py-3 pr-4 text-right font-semibold tabular-nums ${
                      tx.type === 'INCOME' ? 'text-emerald-600 dark:text-emerald-400' : 'text-rose-600 dark:text-rose-400'
                    }`}
                  >
                    {tx.type === 'INCOME' ? '+' : '-'}
                    {formatINR(tx.amount)}
                  </td>
                  <td className="py-3 text-right">
                    <button
                      type="button"
                      onClick={() => onDeleteTransaction(tx.id)}
                      aria-label={`Delete transaction ${tx.id}`}
                      className="rounded-lg p-1.5 text-slate-400 hover:bg-rose-500/15 hover:text-rose-500"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
