import { useEffect, useState } from 'react';
import { MAX_WORKERS, Worker } from '../lib/workerBook';

interface WorkersViewProps {
  workers: Worker[];
  editingWorker: Worker | null;
  isDark: boolean;
  onSaveWorker: (name: string, rate: string, phone: string) => string | null;
  onEditWorker: (worker: Worker) => void;
  onCancelEdit: () => void;
  onDeleteWorker: (worker: Worker) => void;
}

export function WorkersView({
  workers,
  editingWorker,
  isDark,
  onSaveWorker,
  onEditWorker,
  onCancelEdit,
  onDeleteWorker,
}: WorkersViewProps) {
  const [name, setName] = useState('');
  const [rate, setRate] = useState('500');
  const [phone, setPhone] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [pendingDelete, setPendingDelete] = useState<Worker | null>(null);

  useEffect(() => {
    if (editingWorker) {
      setName(editingWorker.name);
      setRate(String(editingWorker.rate));
      setPhone(editingWorker.phone);
      setError(null);
    } else {
      setName('');
      setRate('500');
      setPhone('');
      setError(null);
    }
  }, [editingWorker]);

  const remainingSlots = Math.max(0, MAX_WORKERS - workers.length);

  const cardCls = isDark
    ? 'bg-slate-800 border-slate-700 text-slate-100'
    : 'bg-white border-[#e5e7eb] text-[#1f2937]';
  const mutedCls = isDark ? 'text-slate-400' : 'text-[#6b7280]';
  const inputCls = isDark
    ? 'bg-slate-900 border-slate-600 text-slate-100 placeholder:text-slate-500'
    : 'bg-white border-[#d1d5db] text-[#1f2937] placeholder:text-[#9ca3af]';

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const err = onSaveWorker(name, rate, phone);
    if (err) {
      setError(err);
    } else {
      setName('');
      setRate('500');
      setPhone('');
      setError(null);
    }
  };

  return (
    <div className="space-y-3">
      {/* Add Mazdoor Form Card matching screenshot */}
      <form onSubmit={handleSubmit} className={`rounded-2xl border p-4 shadow-sm ${cardCls}`}>
        <div className="mb-3 flex items-center justify-between gap-2">
          <h2 className="font-serif text-[17px] font-bold">
            {editingWorker ? 'Edit Mazdoor' : `Add Mazdoor (Max ${MAX_WORKERS})`}
          </h2>
          <span className={`text-[12px] font-semibold ${mutedCls}`}>
            {remainingSlots} slots available
          </span>
        </div>

        <div className="mb-2.5">
          <label className="mb-1 block text-center text-[12px] font-bold">Worker Name *</label>
          <input
            type="text"
            value={name}
            onChange={(e) => {
              setName(e.target.value);
              setError(null);
            }}
            placeholder="e.g. Ramesh Kumar"
            className={`w-full rounded-lg border px-3 py-2.5 text-[14px] outline-none focus:border-[#1a3a7a] ${inputCls}`}
          />
        </div>

        <div className="mb-3 grid grid-cols-2 gap-2.5">
          <div>
            <label className="mb-1 block text-center text-[12px] font-bold">Rate / 1 Hajri (₹) *</label>
            <input
              type="number"
              min="1"
              value={rate}
              onChange={(e) => {
                setRate(e.target.value);
                setError(null);
              }}
              className={`w-full rounded-lg border px-3 py-2.5 text-[14px] outline-none focus:border-[#1a3a7a] ${inputCls}`}
            />
          </div>
          <div>
            <label className="mb-1 block text-center text-[12px] font-bold">Phone (Optional)</label>
            <input
              type="tel"
              value={phone}
              onChange={(e) => {
                setPhone(e.target.value);
                setError(null);
              }}
              placeholder="9876543210"
              className={`w-full rounded-lg border px-3 py-2.5 text-[14px] outline-none focus:border-[#1a3a7a] ${inputCls}`}
            />
          </div>
        </div>

        {error && (
          <p className="mb-2.5 text-center text-xs font-semibold text-[#dc2626]">{error}</p>
        )}

        <div className="flex gap-2">
          {editingWorker && (
            <button
              type="button"
              onClick={onCancelEdit}
              className={`rounded-lg border px-4 py-2.5 text-sm font-bold transition active:scale-95 ${
                isDark ? 'border-slate-600 bg-slate-900 text-slate-100' : 'border-[#d1d5db] bg-[#f3f4f6] text-[#1f2937]'
              }`}
            >
              Cancel
            </button>
          )}
          <button
            type="submit"
            disabled={!editingWorker && remainingSlots <= 0}
            className="flex-1 rounded-lg bg-[var(--app-primary)] py-3 text-[15px] font-bold text-white transition active:scale-[0.98] disabled:opacity-50"
          >
            {editingWorker ? 'Save Changes' : '+ Add Mazdoor'}
          </button>
        </div>
      </form>

      {/* Worker & Rate List Card matching screenshot */}
      <div className={`rounded-2xl border p-4 shadow-sm ${cardCls}`}>
        <h2 className="mb-2 text-center font-serif text-[17px] font-bold">Worker &amp; Rate List</h2>
        {workers.length === 0 ? (
          <p className={`py-6 text-center text-xs ${mutedCls}`}>Koi mazdoor list mein nahi hai.</p>
        ) : (
          <div className={`divide-y ${isDark ? 'divide-slate-700' : 'divide-[#e5e7eb]'}`}>
            {workers.map((w, idx) => (
              <div key={w.id} className="flex items-center justify-between gap-3 py-3">
                <div className="min-w-0 flex-1 text-center">
                  <div className="truncate font-serif text-[16px] font-bold">
                    {idx + 1}. {w.name}
                  </div>
                  <div className={`truncate text-[12px] ${mutedCls}`}>
                    Rate:{' '}
                    <span className={`font-bold ${isDark ? 'text-blue-400' : 'text-[var(--app-primary)]'}`}>
                      ₹{w.rate} / Hajri
                    </span>{' '}
                    • {w.phone || 'No phone'}
                  </div>
                </div>
                <div className="flex shrink-0 gap-2">
                  <button
                    type="button"
                    onClick={() => onEditWorker(w)}
                    className={`rounded-lg border px-3 py-1.5 text-[13px] font-bold transition active:scale-95 ${
                      isDark
                        ? 'border-slate-600 bg-slate-900 text-slate-100'
                        : 'border-[#d1d5db] bg-[#f3f4f6] text-[#1f2937]'
                    }`}
                  >
                    Edit
                  </button>
                  <button
                    type="button"
                    onClick={() => setPendingDelete(w)}
                    className="rounded-lg border border-[#fecaca] bg-[#fee2e2] px-3 py-1.5 text-[13px] font-bold text-[#dc2626] transition active:scale-95"
                  >
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Custom In-App Delete Confirmation Dialog (no window.confirm!) */}
      {pendingDelete && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className={`w-full max-w-xs rounded-2xl border p-5 shadow-xl ${cardCls}`}>
            <h3 className="text-base font-bold">Mazdoor Delete Karein?</h3>
            <p className={`mt-2 text-xs leading-relaxed ${mutedCls}`}>
              &ldquo;{pendingDelete.name}&rdquo; aur unki saari hajri/advance entries delete ho jayengi. Kya aap confirm karte hain?
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPendingDelete(null)}
                className={`rounded-lg border px-3.5 py-2 text-xs font-bold ${
                  isDark ? 'border-slate-600 bg-slate-900 text-slate-100' : 'border-[#d1d5db] bg-[#f3f4f6] text-[#1f2937]'
                }`}
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onDeleteWorker(pendingDelete);
                  setPendingDelete(null);
                }}
                className="rounded-lg bg-[#dc2626] px-3.5 py-2 text-xs font-bold text-white"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
