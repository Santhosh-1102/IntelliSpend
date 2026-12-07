import React, { useState } from 'react';
import { Bot, FileUp, Send, Sparkles } from 'lucide-react';
import type { CopilotChatResponse, RagAskResponse, RagDocument } from '../../types/finance';

interface CopilotRagViewProps {
  documents: RagDocument[];
  onChat: (question: string) => Promise<CopilotChatResponse>;
  onUploadDoc: (title: string, documentType: string, content: string) => Promise<void>;
  onUploadPdfDoc: (title: string, file: File) => Promise<void>;
  onAskDocs: (question: string) => Promise<RagAskResponse>;
}

interface ChatTurn {
  role: 'USER' | 'ASSISTANT';
  text: string;
  meta?: string;
}

export const CopilotRagView: React.FC<CopilotRagViewProps> = ({
  documents,
  onChat,
  onUploadDoc,
  onUploadPdfDoc,
  onAskDocs,
}) => {
  const [question, setQuestion] = useState('Can I afford to purchase a laptop worth ₹75,000 next month?');
  const [turns, setTurns] = useState<ChatTurn[]>([
    {
      role: 'ASSISTANT',
      text: 'Hello! I am IntelliSpend AI Copilot. Ask me about affordability, monthly savings, or your uploaded bills.',
      meta: 'Financial Context Engine',
    },
  ]);
  const [busy, setBusy] = useState(false);

  const [docTitle, setDocTitle] = useState('');
  const [docContent, setDocContent] = useState('');
  const [ragQuestion, setRagQuestion] = useState('Compare my electricity bills');
  const [ragAnswer, setRagAnswer] = useState<RagAskResponse | null>(null);

  const handleSendChat = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!question.trim()) return;
    const q = question.trim();
    setTurns((prev) => [...prev, { role: 'USER', text: q }]);
    setQuestion('');
    setBusy(true);
    try {
      const res = await onChat(q);
      setTurns((prev) => [...prev, { role: 'ASSISTANT', text: res.answer, meta: res.providerUsed }]);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          AI Financial Copilot &amp; Knowledge Base (RAG)
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Natural-language financial intelligence grounded in your real transactions and private documents.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        {/* Copilot Chat */}
        <div className="lg:col-span-7 glass-card rounded-2xl p-5 flex flex-col h-[520px]">
          <div className="flex items-center gap-2 text-sm font-semibold text-violet-600 dark:text-violet-300 pb-3 border-b border-slate-200 dark:border-white/10">
            <Sparkles className="h-4 w-4" /> Conversational Copilot
          </div>

          <div className="flex-1 overflow-y-auto py-4 space-y-3">
            {turns.map((t, idx) => (
              <div
                key={idx}
                className={`flex ${t.role === 'USER' ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`max-w-[85%] rounded-2xl px-4 py-3 text-sm leading-relaxed ${
                    t.role === 'USER'
                      ? 'brand-gradient-bg text-white'
                      : 'border border-slate-200 dark:border-white/10 bg-slate-100 dark:bg-white/[0.04] text-slate-800 dark:text-slate-200'
                  }`}
                >
                  {t.role === 'ASSISTANT' && (
                    <div className="flex items-center gap-1.5 text-[11px] font-semibold text-sky-600 dark:text-sky-400 mb-1">
                      <Bot className="h-3.5 w-3.5" /> {t.meta || 'IntelliSpend AI'}
                    </div>
                  )}
                  {t.text}
                </div>
              </div>
            ))}
          </div>

          <form onSubmit={handleSendChat} className="pt-3 border-t border-slate-200 dark:border-white/10 flex gap-2">
            <input
              type="text"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              placeholder="Ask about affordability, savings, or expenses..."
              className="flex-1 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-4 py-2.5 text-sm text-slate-900 dark:text-white focus:border-violet-500 focus:outline-none"
            />
            <button
              type="submit"
              disabled={busy}
              className="brand-gradient-bg inline-flex items-center gap-1.5 rounded-xl px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50"
            >
              <Send className="h-4 w-4" /> Ask
            </button>
          </form>
        </div>

        {/* RAG Document Knowledge Base */}
        <div className="lg:col-span-5 glass-card rounded-2xl p-5 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-900 dark:text-white">
              Private Financial Documents (RAG)
            </h2>
            <label className="cursor-pointer inline-flex items-center gap-1.5 rounded-xl border border-slate-300 dark:border-white/15 px-3 py-1.5 text-xs font-medium text-sky-600 dark:text-sky-300 hover:bg-slate-100 dark:hover:bg-white/5">
              <FileUp className="h-3.5 w-3.5" /> Upload PDF
              <input
                type="file"
                accept=".pdf"
                onChange={async (e) => {
                  const file = e.target.files?.[0];
                  if (file) await onUploadPdfDoc(file.name, file);
                }}
                className="hidden"
              />
            </label>
          </div>

          <form
            onSubmit={async (e) => {
              e.preventDefault();
              await onUploadDoc(docTitle, 'BILL', docContent);
              setDocTitle('');
              setDocContent('');
            }}
            className="space-y-2.5"
          >
            <input
              required
              value={docTitle}
              onChange={(e) => setDocTitle(e.target.value)}
              placeholder="Document title (e.g. Electricity Bills H2)"
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-xs text-slate-900 dark:text-white"
            />
            <textarea
              required
              rows={3}
              value={docContent}
              onChange={(e) => setDocContent(e.target.value)}
              placeholder="Paste bill, invoice, or statement text..."
              className="w-full rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-xs text-slate-900 dark:text-white"
            />
            <button type="submit" className="brand-gradient-bg rounded-xl px-4 py-2 text-xs font-semibold text-white">
              Index Document
            </button>
          </form>

          <div className="space-y-1.5 max-h-28 overflow-y-auto text-xs">
            {documents.map((d) => (
              <div key={d.id} className="flex justify-between rounded-lg bg-slate-100 dark:bg-white/[0.03] px-3 py-1.5 text-slate-700 dark:text-slate-300">
                <span>{d.title}</span>
                <span className="text-slate-500 dark:text-slate-400">{d.chunkCount} chunks</span>
              </div>
            ))}
          </div>

          <div className="pt-2 border-t border-slate-200 dark:border-white/10 space-y-2">
            <div className="flex gap-2">
              <input
                value={ragQuestion}
                onChange={(e) => setRagQuestion(e.target.value)}
                placeholder="Ask over your uploaded docs..."
                className="flex-1 rounded-xl border border-slate-300 dark:border-white/10 bg-white dark:bg-white/5 px-3 py-2 text-xs text-slate-900 dark:text-white"
              />
              <button
                type="button"
                onClick={async () => setRagAnswer(await onAskDocs(ragQuestion))}
                className="rounded-xl bg-sky-500/15 border border-sky-500/30 px-3 py-2 text-xs font-semibold text-sky-700 dark:text-sky-300"
              >
                Query Docs
              </button>
            </div>
            {ragAnswer && (
              <div className="rounded-xl border border-slate-200 dark:border-white/10 bg-slate-100 dark:bg-white/[0.03] p-3 text-xs text-slate-800 dark:text-slate-200 space-y-1">
                <div>{ragAnswer.answer}</div>
                {ragAnswer.sources.length > 0 && (
                  <div className="text-[11px] text-sky-600 dark:text-sky-400">
                    Sources: {ragAnswer.sources.map((s) => s.documentTitle).join(', ')}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
