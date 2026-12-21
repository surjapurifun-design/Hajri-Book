import { useState } from 'react';
import { ClipboardList, FileText, MessageCircle, Share2, X } from 'lucide-react';
import {
  MONTH_FILTER_ALL,
  Worker,
  WorkerBookData,
  formatHajri,
  formatHajriCompact,
  formatMonthLabel,
  formatSlashDate,
  getAvailableMonths,
  getHisabSummary,
  getWorkerDailyEntries,
  getWorkerPeriodSummary,
} from '../lib/workerBook';

interface HisabViewProps {
  data: WorkerBookData;
  selectedMonth: string;
  isDark: boolean;
  isExporting: boolean;
  onSelectMonth: (month: string) => void;
  onDownloadMonthlyPdf: () => void;
  onShareMonthlyPdf: () => void;
  onShareMonthlyWhatsApp: () => void;
  onDownloadWorkerPdf: (worker: Worker) => void;
  onShareWorkerPdf: (worker: Worker) => void;
  onShareWorkerWhatsApp: (worker: Worker) => void;
}

export function HisabView({
  data,
  selectedMonth,
  isDark,
  isExporting,
  onSelectMonth,
  onDownloadMonthlyPdf,
  onShareMonthlyPdf,
  onShareMonthlyWhatsApp,
  onDownloadWorkerPdf,
  onShareWorkerPdf,
  onShareWorkerWhatsApp,
}: HisabViewProps) {
  const [detailWorker, setDetailWorker] = useState<Worker | null>(null);

  const months = getAvailableMonths(data);
  const summary = getHisabSummary(data, selectedMonth);

  const cardCls = isDark
    ? 'bg-slate-800 border-slate-700 text-slate-100'
    : 'bg-white border-[#e5e7eb] text-[#1f2937]';
  const mutedCls = isDark ? 'text-slate-400' : 'text-[#6b7280]';
  const inputCls = isDark
    ? 'bg-slate-900 border-slate-600 text-slate-100'
    : 'bg-white border-[#d1d5db] text-[#1f2937]';

  const detailSummary = detailWorker ? getWorkerPeriodSummary(data, detailWorker, selectedMonth) : null;
  const detailEntries = detailWorker ? getWorkerDailyEntries(data, detailWorker, selectedMonth) : [];

  return (
    <div className="space-y-3">
      {/* Month selector */}
      <div className={`flex items-center gap-2.5 rounded-xl border p-3 shadow-sm ${cardCls}`}>
        <label className="shrink-0 text-[13px] font-bold">Select Month:</label>
        <select
          value={selectedMonth}
          onChange={(e) => onSelectMonth(e.target.value)}
          className={`flex-1 rounded-lg border px-2.5 py-2 text-[13.5px] font-semibold outline-none ${inputCls}`}
        >
          <option value={MONTH_FILTER_ALL}>All Months (सभी महीने)</option>
          {months.map((m) => (
            <option key={m} value={m}>
              {formatMonthLabel(m)}
            </option>
          ))}
        </select>
      </div>

      {/* 2x2 Summary Grid (properly fitted with zero clipping) */}
      <div className="grid grid-cols-2 gap-2">
        <div className={`rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Month Total Hajri</div>
          <div className="mt-1 font-serif text-[20px] font-extrabold text-[#d97706]">
            {formatHajri(summary.totalHajri)}
          </div>
        </div>
        <div className={`rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Total Earned</div>
          <div className={`mt-1 font-serif text-[20px] font-extrabold ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
            ₹{summary.totalEarned}
          </div>
        </div>
        <div className={`rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Total Advance</div>
          <div className="mt-1 font-serif text-[20px] font-extrabold text-[#dc2626]">
            ₹{summary.totalAdvance}
          </div>
        </div>
        <div className={`rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Net Baki (बकाया)</div>
          <div
            className={`mt-1 font-serif text-[20px] font-extrabold ${
              summary.netBaki < 0 ? 'text-[#dc2626]' : isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'
            }`}
          >
            ₹{summary.netBaki}
          </div>
        </div>
      </div>

      {/* Action buttons */}
      <div className="grid grid-cols-2 gap-2">
        <button
          type="button"
          disabled={isExporting}
          onClick={onDownloadMonthlyPdf}
          className="flex items-center justify-center gap-1.5 rounded-lg bg-[var(--app-primary)] px-3 py-3 text-[13px] font-bold text-white transition active:scale-95 disabled:opacity-60"
        >
          <FileText className="h-4 w-4" />
          PDF Download
        </button>
        <button
          type="button"
          disabled={isExporting}
          onClick={onShareMonthlyPdf}
          className="flex items-center justify-center gap-1.5 rounded-lg bg-[#16a34a] px-3 py-3 text-[13px] font-bold text-white transition active:scale-95 disabled:opacity-60"
        >
          <Share2 className="h-4 w-4" />
          PDF Share
        </button>
        <button
          type="button"
          onClick={onShareMonthlyWhatsApp}
          className="col-span-2 flex items-center justify-center gap-2 rounded-lg border border-[#bbf7d0] bg-[#dcfce7] px-3 py-2.5 text-[13px] font-bold text-[#166534] transition active:scale-[0.98]"
        >
          <MessageCircle className="h-4 w-4" />
          WhatsApp par Text Hisab Bhejein
        </button>
      </div>

      {/* Worker-by-Worker Hisab List Table matching screenshot */}
      <div className={`rounded-2xl border p-3.5 shadow-sm ${cardCls}`}>
        <h2 className="font-serif text-[17px] font-bold">Worker-by-Worker Hisab List</h2>
        <p className={`mb-3 text-[11.5px] ${mutedCls}`}>हर मजदूर का अपना महीना हाजिरी व अलग हिसाब</p>

        <div className="overflow-x-auto">
          <table className="w-full min-w-[540px] border-collapse text-[13px]">
            <thead>
              <tr className={`border-b text-left text-[12px] ${isDark ? 'border-slate-700 bg-slate-900' : 'border-[#e5e7eb] bg-[#f9fafb]'}`}>
                <th className="px-2 py-2.5 font-bold">#</th>
                <th className="px-2 py-2.5 font-bold">Worker Name</th>
                <th className="px-2 py-2.5 font-bold">Rate</th>
                <th className="px-2 py-2.5 text-center font-bold">Total Hajri</th>
                <th className="px-2 py-2.5 text-right font-bold">Earned (कमाई)</th>
                <th className="px-2 py-2.5 text-right font-bold">Advance</th>
                <th className="px-2 py-2.5 text-right font-bold">Baki</th>
              </tr>
            </thead>
            <tbody className={`divide-y ${isDark ? 'divide-slate-700' : 'divide-[#e5e7eb]'}`}>
              {summary.rows.length === 0 ? (
                <tr>
                  <td colSpan={7} className={`py-6 text-center text-xs ${mutedCls}`}>
                    Abhi koi mazdoor add nahi hai.
                  </td>
                </tr>
              ) : (
                <>
                  {summary.rows.map((row, idx) => (
                    <tr key={row.worker.id}>
                      <td className={`px-2 py-2.5 align-top ${mutedCls}`}>{idx + 1}</td>
                      <td className="px-2 py-2.5">
                        <div className="font-serif text-[14px] font-bold">{row.worker.name}</div>
                        <button
                          type="button"
                          onClick={() => setDetailWorker(row.worker)}
                          className={`mt-1 inline-flex items-center gap-1 rounded border px-2 py-0.5 text-[11px] font-bold transition active:scale-95 ${
                            isDark
                              ? 'border-blue-800 bg-blue-950 text-blue-300'
                              : 'border-[#bfdbfe] bg-[#eff6ff] text-[var(--app-primary)]'
                          }`}
                        >
                          <ClipboardList className="h-3 w-3" />
                          हाजिरी विवरण
                        </button>
                      </td>
                      <td className="px-2 py-2.5 font-medium">₹{row.worker.rate}</td>
                      <td className={`px-2 py-2.5 text-center font-bold ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                        {formatHajri(row.totalHajri)}
                      </td>
                      <td className="px-2 py-2.5 text-right font-semibold">₹{row.totalEarned}</td>
                      <td className="px-2 py-2.5 text-right font-semibold text-[#dc2626]">₹{row.totalAdvance}</td>
                      <td
                        className={`px-2 py-2.5 text-right font-bold ${
                          row.netBaki < 0 ? 'text-[#dc2626]' : isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'
                        }`}
                      >
                        ₹{row.netBaki}
                      </td>
                    </tr>
                  ))}
                  <tr className={isDark ? 'bg-slate-900 font-extrabold' : 'bg-[#f3f4f6] font-extrabold'}>
                    <td colSpan={3} className="px-2 py-3 text-right font-serif text-[13px]">
                      Total (सभी का कुल योग):
                    </td>
                    <td className={`px-2 py-3 text-center ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                      {formatHajri(summary.totalHajri)}
                    </td>
                    <td className={`px-2 py-3 text-right ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                      ₹{summary.totalEarned}
                    </td>
                    <td className="px-2 py-3 text-right text-[#dc2626]">₹{summary.totalAdvance}</td>
                    <td className={`px-2 py-3 text-right ${summary.netBaki < 0 ? 'text-[#dc2626]' : 'text-[#16a34a]'}`}>
                      ₹{summary.netBaki}
                    </td>
                  </tr>
                </>
              )}
            </tbody>
          </table>
        </div>
        <p className={`mt-2 text-center text-[11px] ${mutedCls}`}>
          ← Table ko left/right swipe karke Advance aur Baki dekhein →
        </p>
      </div>

      {/* Individual Worker हाजिरी विवरण Modal */}
      {detailWorker && detailSummary && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-3">
          <div className={`flex max-h-[85vh] w-full max-w-md flex-col overflow-hidden rounded-2xl border shadow-2xl ${cardCls}`}>
            <div className="flex items-center justify-between bg-[var(--app-primary)] px-4 py-3 text-white">
              <div>
                <h3 className="text-[15px] font-bold">{detailWorker.name} — हाजिरी विवरण</h3>
                <p className="text-[11px] text-blue-100">
                  Rate: ₹{detailWorker.rate}/hajri • {formatMonthLabel(selectedMonth)}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setDetailWorker(null)}
                className="rounded-lg p-1 hover:bg-white/15"
                aria-label="Close"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className={`grid grid-cols-4 gap-1 px-3 py-2.5 text-center ${isDark ? 'bg-blue-950/70' : 'bg-[#eff6ff]'}`}>
              <div>
                <div className={`text-[10px] ${mutedCls}`}>Hajri</div>
                <div className="text-sm font-extrabold text-[#d97706]">{formatHajri(detailSummary.totalHajri)}</div>
              </div>
              <div>
                <div className={`text-[10px] ${mutedCls}`}>Earned</div>
                <div className={`text-sm font-extrabold ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                  ₹{detailSummary.totalEarned}
                </div>
              </div>
              <div>
                <div className={`text-[10px] ${mutedCls}`}>Advance</div>
                <div className="text-sm font-extrabold text-[#dc2626]">₹{detailSummary.totalAdvance}</div>
              </div>
              <div>
                <div className={`text-[10px] ${mutedCls}`}>Baki</div>
                <div className={`text-sm font-extrabold ${detailSummary.netBaki < 0 ? 'text-[#dc2626]' : 'text-[#16a34a]'}`}>
                  ₹{detailSummary.netBaki}
                </div>
              </div>
            </div>

            <div className="flex-1 space-y-2 overflow-y-auto p-3">
              {detailEntries.length === 0 ? (
                <p className={`py-8 text-center text-xs ${mutedCls}`}>
                  Is mahine mein abhi koi hajri ya advance entry nahi hai.
                </p>
              ) : (
                detailEntries.map((entry) => (
                  <div
                    key={entry.date}
                    className={`rounded-lg border p-2.5 text-xs ${
                      isDark ? 'border-slate-700 bg-slate-900/60' : 'border-[#e5e7eb] bg-[#f9fafb]'
                    }`}
                  >
                    <div className="flex items-center justify-between font-bold">
                      <span>{formatSlashDate(entry.date)}</span>
                      <span className={isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}>₹{entry.earned}</span>
                    </div>
                    <div className="mt-1 flex items-center justify-between">
                      <span>Hajri: {formatHajriCompact(entry.hajri)}</span>
                      <span className={entry.advance > 0 ? 'text-[#dc2626] font-semibold' : mutedCls}>
                        Advance: ₹{entry.advance}
                      </span>
                    </div>
                    {entry.note && <div className={`mt-1 text-[11px] ${mutedCls}`}>Note: {entry.note}</div>}
                  </div>
                ))
              )}
            </div>

            <div className={`grid grid-cols-3 gap-2 border-t p-3 ${isDark ? 'border-slate-700' : 'border-[#e5e7eb]'}`}>
              <button
                type="button"
                onClick={() => onDownloadWorkerPdf(detailWorker)}
                disabled={isExporting}
                className="flex items-center justify-center gap-1 rounded-lg bg-[var(--app-primary)] py-2 text-xs font-bold text-white"
              >
                <FileText className="h-3.5 w-3.5" />
                PDF
              </button>
              <button
                type="button"
                onClick={() => onShareWorkerPdf(detailWorker)}
                disabled={isExporting}
                className="flex items-center justify-center gap-1 rounded-lg bg-[#16a34a] py-2 text-xs font-bold text-white"
              >
                <Share2 className="h-3.5 w-3.5" />
                Share
              </button>
              <button
                type="button"
                onClick={() => onShareWorkerWhatsApp(detailWorker)}
                className="flex items-center justify-center gap-1 rounded-lg border border-[#bbf7d0] bg-[#dcfce7] py-2 text-xs font-bold text-[#166534]"
              >
                <MessageCircle className="h-3.5 w-3.5" />
                WhatsApp
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
