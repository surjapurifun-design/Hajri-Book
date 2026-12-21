import { Calendar } from 'lucide-react';
import {
  WorkerBookData,
  formatHajri,
  formatHajriCompact,
  formatSlashDate,
  getDaySummary,
  getRecord,
  getWorkerPeriodSummary,
} from '../lib/workerBook';

interface DailyHajriViewProps {
  data: WorkerBookData;
  selectedDate: string;
  isDark: boolean;
  onShiftDate: (delta: number) => void;
  onSetDate: (iso: string) => void;
  onStepHajri: (workerId: number, delta: number) => void;
  onSetHajri: (workerId: number, value: number) => void;
  onSetAdvance: (workerId: number, value: number) => void;
  onSetNote: (workerId: number, note: string) => void;
  onGoToWorkers: () => void;
}

export function DailyHajriView({
  data,
  selectedDate,
  isDark,
  onShiftDate,
  onSetDate,
  onStepHajri,
  onSetHajri,
  onSetAdvance,
  onSetNote,
  onGoToWorkers,
}: DailyHajriViewProps) {
  const daySummary = getDaySummary(data, selectedDate);
  const monthPrefix = selectedDate.slice(0, 7);

  const cardCls = isDark
    ? 'bg-slate-800 border-slate-700 text-slate-100'
    : 'bg-white border-[#e5e7eb] text-[#1f2937]';
  const mutedCls = isDark ? 'text-slate-400' : 'text-[#6b7280]';
  const inputCls = isDark
    ? 'bg-slate-900 border-slate-600 text-slate-100 placeholder:text-slate-500'
    : 'bg-white border-[#d1d5db] text-[#1f2937] placeholder:text-[#9ca3af]';
  const controlBoxCls = isDark
    ? 'bg-slate-900/60 border-slate-700'
    : 'bg-[#f8fafc] border-[#e5e7eb]';

  return (
    <div className="space-y-3">
      {/* Date Navigator matching screenshot */}
      <div className={`flex items-center justify-between gap-2 rounded-xl border p-3 shadow-sm ${cardCls}`}>
        <button
          type="button"
          onClick={() => onShiftDate(-1)}
          className={`shrink-0 rounded-lg border px-3 py-2 text-[13px] font-bold transition active:scale-95 ${
            isDark
              ? 'border-slate-600 bg-slate-900 text-slate-100'
              : 'border-[#d1d5db] bg-[#f9fafb] text-[#1f2937]'
          }`}
        >
          ◀ Prev
        </button>

        <label className={`relative flex flex-1 cursor-pointer items-center justify-between gap-2 rounded-lg border px-3 py-2 ${inputCls}`}>
          <span className="font-serif text-[15px] font-bold tracking-tight">
            {formatSlashDate(selectedDate)}
          </span>
          <Calendar className="h-4 w-4 shrink-0 opacity-80" />
          <input
            type="date"
            value={selectedDate}
            onChange={(e) => e.target.value && onSetDate(e.target.value)}
            className="absolute inset-0 cursor-pointer opacity-0"
            aria-label="Select date"
          />
        </label>

        <button
          type="button"
          onClick={() => onShiftDate(1)}
          className={`shrink-0 rounded-lg border px-3 py-2 text-[13px] font-bold transition active:scale-95 ${
            isDark
              ? 'border-slate-600 bg-slate-900 text-slate-100'
              : 'border-[#d1d5db] bg-[#f9fafb] text-[#1f2937]'
          }`}
        >
          Next ▶
        </button>
      </div>

      {/* 3 Equal-Height Summary Boxes matching screenshot */}
      <div className="grid grid-cols-3 gap-2">
        <div className={`flex flex-col items-center justify-center rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Today Hajri</div>
          <div className="mt-1 font-serif text-[20px] font-extrabold leading-none">
            {formatHajri(daySummary.totalHajri)}
          </div>
        </div>
        <div className={`flex flex-col items-center justify-center rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase tracking-wide ${mutedCls}`}>Today Wages</div>
          <div className={`mt-1 font-serif text-[20px] font-extrabold leading-none ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
            ₹{daySummary.totalWages}
          </div>
        </div>
        <div className={`flex flex-col items-center justify-center rounded-xl border px-2 py-3 text-center shadow-sm ${cardCls}`}>
          <div className={`text-[10px] font-bold uppercase leading-tight tracking-wide ${mutedCls}`}>
            Today
            <br />
            Advance
          </div>
          <div className="mt-1 font-serif text-[20px] font-extrabold leading-none text-[#dc2626]">
            ₹{daySummary.totalAdvance}
          </div>
        </div>
      </div>

      {/* Worker Daily Cards */}
      {data.workers.length === 0 ? (
        <div className={`rounded-xl border p-6 text-center shadow-sm ${cardCls}`}>
          <p className="text-base font-bold">Abhi koi mazdoor add nahi hai</p>
          <p className={`mt-1 text-xs ${mutedCls}`}>
            Daily hajri lagane ke liye pehle Rate &amp; Mazdoor tab se mazdoor add karein.
          </p>
          <button
            type="button"
            onClick={onGoToWorkers}
            className="mt-4 rounded-lg bg-[var(--app-primary)] px-4 py-2 text-sm font-bold text-white transition active:scale-95"
          >
            + Add Mazdoor
          </button>
        </div>
      ) : (
        data.workers.map((worker, idx) => {
          const rec = getRecord(data, selectedDate, worker.id);
          const isPresent = rec.hajri > 0;
          const earnToday = Math.round(rec.hajri * worker.rate);
          const mTot = getWorkerPeriodSummary(data, worker, monthPrefix);

          return (
            <div
              key={worker.id}
              className={`rounded-2xl border border-l-[5px] p-3 shadow-sm transition-colors ${cardCls} ${
                isPresent ? 'border-l-[#16a34a]' : isDark ? 'border-l-slate-600' : 'border-l-[#d1d5db]'
              }`}
            >
              {/* Card Header: Badge, Centered Name/Rate, Today Earn */}
              <div className="mb-2.5 flex items-center justify-between gap-2">
                <div
                  className={`flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-[13px] font-bold ${
                    isDark ? 'bg-blue-950 text-blue-300' : 'bg-[#eff6ff] text-[var(--app-primary)]'
                  }`}
                >
                  {idx + 1}
                </div>

                <div className="min-w-0 flex-1 px-1 text-center">
                  <div className="truncate font-serif text-[17px] font-bold leading-tight">
                    {worker.name}
                  </div>
                  <div className={`truncate text-[12px] ${mutedCls}`}>
                    Rate: ₹{worker.rate}/दिन{worker.phone ? ` • ${worker.phone}` : ''}
                  </div>
                </div>

                <div className={`shrink-0 font-serif text-[15px] font-extrabold ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                  आज: ₹{earnToday}
                </div>
              </div>

              {/* Month summary strip */}
              <div
                className={`mb-2.5 flex flex-wrap items-center justify-between gap-1 rounded-lg px-2.5 py-2 text-[11.5px] font-semibold ${
                  isDark ? 'bg-blue-950/70 text-blue-100' : 'bg-[#f0f4ff] text-[#102a5e]'
                }`}
              >
                <span>
                  इस महीने हाजिरी:{' '}
                  <strong className={isDark ? 'text-blue-300' : 'text-[var(--app-primary)]'}>
                    {formatHajriCompact(mTot.totalHajri)}
                  </strong>
                </span>
                <span>
                  कमाई:{' '}
                  <strong className={isDark ? 'text-blue-300' : 'text-[var(--app-primary)]'}>₹{mTot.totalEarned}</strong>
                </span>
                <span>
                  बकाया:{' '}
                  <strong className={mTot.netBaki < 0 ? 'text-[#dc2626]' : isDark ? 'text-blue-300' : 'text-[var(--app-primary)]'}>
                    ₹{mTot.netBaki}
                  </strong>
                </span>
              </div>

              {/* Soft gray controls box (ONLY Hajri & Advance — Note sits outside below) */}
              <div className={`mb-2.5 grid grid-cols-[1.48fr_0.92fr] gap-2.5 rounded-xl border p-2.5 ${controlBoxCls}`}>
                <div>
                  <div className="mb-1.5 text-center text-[11px] font-bold">आज की हाजिरी (Hajri)</div>
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => onSetHajri(worker.id, 0)}
                      className="shrink-0 rounded-lg border border-[#fecaca] bg-[#fee2e2] px-2.5 py-1.5 text-[12px] font-bold text-[#dc2626] transition active:scale-95"
                    >
                      Absent
                    </button>
                    <div className={`flex h-9 flex-1 items-center overflow-hidden rounded-lg border ${inputCls}`}>
                      <button
                        type="button"
                        onClick={() => onStepHajri(worker.id, -0.5)}
                        className="flex h-full w-7 shrink-0 items-center justify-center text-lg font-bold active:bg-black/5"
                        aria-label="Decrease hajri"
                      >
                        -
                      </button>
                      <input
                        type="number"
                        step="0.5"
                        min="0"
                        value={formatHajriCompact(rec.hajri)}
                        onChange={(e) => {
                          const val = parseFloat(e.target.value);
                          onSetHajri(worker.id, Number.isFinite(val) ? val : 0);
                        }}
                        className="h-full w-full min-w-0 bg-transparent text-center font-serif text-[15px] font-bold outline-none"
                      />
                      <button
                        type="button"
                        onClick={() => onStepHajri(worker.id, 0.5)}
                        className="flex h-full w-7 shrink-0 items-center justify-center text-lg font-bold active:bg-black/5"
                        aria-label="Increase hajri"
                      >
                        +
                      </button>
                    </div>
                  </div>
                </div>

                <div>
                  <div className="mb-1.5 text-center text-[11px] font-bold">आज का एडवांस (₹)</div>
                  <div className={`flex h-9 items-center rounded-lg border px-2 ${inputCls}`}>
                    <span className={`mr-1 text-xs font-semibold ${mutedCls}`}>₹</span>
                    <input
                      type="number"
                      min="0"
                      placeholder="0"
                      value={rec.adv === 0 ? '' : rec.adv}
                      onChange={(e) => {
                        const val = parseInt(e.target.value, 10);
                        onSetAdvance(worker.id, Number.isFinite(val) ? val : 0);
                      }}
                      className="h-full w-full min-w-0 bg-transparent text-[14px] font-semibold outline-none"
                    />
                  </div>
                </div>
              </div>

              {/* Note field OUTSIDE gray controls box matching latest screenshot */}
              <div className="mb-2.5">
                <div className="mb-1.5 text-center text-[12px] font-bold">काम का विवरण / Note</div>
                <input
                  type="text"
                  value={rec.note}
                  onChange={(e) => onSetNote(worker.id, e.target.value)}
                  placeholder="e.g. दीवाल चिनाई, ढलाई, प्लास्टर"
                  className={`w-full rounded-lg border px-3 py-2 text-[13px] outline-none focus:border-[#1a3a7a] ${inputCls}`}
                />
              </div>

              {/* Footer */}
              <div
                className={`flex items-center justify-between border-t pt-2 text-[11px] font-semibold ${
                  isDark ? 'border-slate-700' : 'border-[#e5e7eb]'
                }`}
              >
                <span className={isPresent ? mutedCls : 'text-[#dc2626]'}>
                  Status: {isPresent ? `${formatHajriCompact(rec.hajri)} Hajri` : 'Absent'}
                </span>
                <span className={rec.adv > 0 ? 'text-[#dc2626]' : mutedCls}>
                  आज एडवांस: ₹{rec.adv}
                </span>
              </div>
            </div>
          );
        })
      )}
    </div>
  );
}
