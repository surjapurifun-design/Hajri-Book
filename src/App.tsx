/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useEffect, useRef, useState } from 'react';
import {
  Check,
  ClipboardCheck,
  Copy,
  Download,
  ExternalLink,
  Info,
  Menu,
  Palette,
  ReceiptText,
  Share2,
  Users,
  X,
} from 'lucide-react';
import { AnimatedThemeBackdrop } from './components/AnimatedThemeBackdrop';
import { DailyHajriView } from './components/DailyHajriView';
import { HisabView } from './components/HisabView';
import { WorkersView } from './components/WorkersView';
import { exportMonthlyPdf, exportWorkerPdf } from './lib/pdfExport';
import {
  ANIMATED_THEMES,
  SOLID_THEMES,
  ThemeId,
  getThemeById,
  loadThemeId,
  saveThemeId,
} from './lib/themes';
import {
  MAX_WORKERS,
  MONTH_FILTER_ALL,
  Worker,
  WorkerBookData,
  buildMonthlyWhatsAppText,
  buildWorkerWhatsAppText,
  loadData,
  saveData,
  shiftIsoDate,
  todayIso,
  updateRecord,
} from './lib/workerBook';

type TabKey = 'daily' | 'workers' | 'hisab';

const APP_ICON_URL = '/assets/aistudio/file_00000000be048211aa9301741d34aaf2_f11c8998.png';

export default function App() {
  const [data, setData] = useState<WorkerBookData>(() => loadData());
  const [activeTab, setActiveTab] = useState<TabKey>('daily');
  const [selectedDate, setSelectedDate] = useState<string>(() => todayIso());
  const [selectedMonth, setSelectedMonth] = useState<string>(() => MONTH_FILTER_ALL);
  const [editingWorker, setEditingWorker] = useState<Worker | null>(null);
  const [themeId, setThemeId] = useState<ThemeId>(() => loadThemeId());
  const [isExporting, setIsExporting] = useState<boolean>(false);
  const [showDrawer, setShowDrawer] = useState<boolean>(false);
  const [showInfo, setShowInfo] = useState<boolean>(false);
  const [waPreviewText, setWaPreviewText] = useState<string | null>(null);
  const [shareTitle, setShareTitle] = useState<string>('WhatsApp Text Hisab');
  const [toast, setToast] = useState<string | null>(null);
  const toastTimer = useRef<number | null>(null);

  const theme = getThemeById(themeId);

  useEffect(() => {
    saveData(data);
  }, [data]);

  useEffect(() => {
    saveThemeId(themeId);
  }, [themeId]);

  const showToast = (msg: string) => {
    setToast(msg);
    if (toastTimer.current) window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToast(null), 2800);
  };

  const handleStepHajri = (workerId: number, delta: number) => {
    setData((prev) =>
      updateRecord(prev, selectedDate, workerId, (r) => ({ ...r, hajri: r.hajri + delta }))
    );
  };

  const handleSetHajri = (workerId: number, value: number) => {
    setData((prev) =>
      updateRecord(prev, selectedDate, workerId, (r) => ({ ...r, hajri: value }))
    );
  };

  const handleSetAdvance = (workerId: number, value: number) => {
    setData((prev) =>
      updateRecord(prev, selectedDate, workerId, (r) => ({ ...r, adv: value }))
    );
  };

  const handleSetNote = (workerId: number, note: string) => {
    setData((prev) =>
      updateRecord(prev, selectedDate, workerId, (r) => ({ ...r, note }))
    );
  };

  const handleSaveWorker = (nameRaw: string, rateRaw: string, phoneRaw: string): string | null => {
    const name = nameRaw.trim();
    const rate = parseInt(rateRaw.trim(), 10);
    const phone = phoneRaw.trim();

    if (!name) return 'Mazdoor ka naam zaroori hai.';
    if (!Number.isFinite(rate) || rate <= 0) return 'Sahi daily rate (₹) dalein.';
    if (phone && phone.length < 7) return 'Sahi phone number dalein ya khali chhodein.';

    if (editingWorker) {
      setData((prev) => ({
        ...prev,
        workers: prev.workers.map((w) =>
          w.id === editingWorker.id ? { ...w, name, rate, phone } : w
        ),
      }));
      setEditingWorker(null);
      showToast(`${name} update ho gaya.`);
      return null;
    }

    if (data.workers.length >= MAX_WORKERS) {
      return `Maximum ${MAX_WORKERS} mazdoor hi add kar sakte hain.`;
    }
    const nextId = data.workers.reduce((max, w) => Math.max(max, w.id), 0) + 1;
    setData((prev) => ({
      ...prev,
      workers: [...prev.workers, { id: nextId, name, rate, phone }],
    }));
    showToast(`${name} add ho gaya.`);
    return null;
  };

  const handleDeleteWorker = (worker: Worker) => {
    const key = String(worker.id);
    setData((prev) => {
      const records: WorkerBookData['records'] = {};
      for (const [date, dayMap] of Object.entries(prev.records)) {
        const nextDay = { ...dayMap };
        delete nextDay[key];
        if (Object.keys(nextDay).length > 0) records[date] = nextDay;
      }
      return {
        workers: prev.workers.filter((w) => w.id !== worker.id),
        records,
      };
    });
    if (editingWorker?.id === worker.id) setEditingWorker(null);
    showToast(`${worker.name} delete ho gaya.`);
  };

  const handleMonthlyPdf = async (share: boolean) => {
    if (isExporting) return;
    setIsExporting(true);
    try {
      const msg = await exportMonthlyPdf(data, selectedMonth, share);
      showToast(msg);
    } catch {
      showToast('PDF banate waqt error aaya.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleWorkerPdf = async (worker: Worker, share: boolean) => {
    if (isExporting) return;
    setIsExporting(true);
    try {
      const msg = await exportWorkerPdf(data, worker, selectedMonth, share);
      showToast(msg);
    } catch {
      showToast('Worker PDF banate waqt error aaya.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleShareText = async (text: string, title = 'WhatsApp Text Hisab') => {
    if (navigator.share) {
      try {
        await navigator.share({ title, text });
        return;
      } catch (err) {
        if ((err as { name?: string })?.name === 'AbortError') return;
      }
    }
    setShareTitle(title);
    setWaPreviewText(text);
  };

  const handleShareApp = async () => {
    setShowDrawer(false);
    const appLink = typeof window !== 'undefined' ? window.location.href : '';
    const msg =
      `Sn Sharma Hajri Book — Offline Mazdoor Hajri, Advance, Hisab & PDF App (Up to ${MAX_WORKERS} Workers).\n` +
      (appLink ? `App Link: ${appLink}` : '');
    await handleShareText(msg, 'App Share Karein');
  };

  const handleExportBackup = () => {
    try {
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `SnSharmaHajriBook_Backup_${todayIso()}.json`;
      a.click();
      URL.revokeObjectURL(url);
      showToast('Backup JSON download ho gaya.');
      setShowDrawer(false);
    } catch {
      showToast('Backup export failed.');
    }
  };

  const copyShareText = async () => {
    if (!waPreviewText) return;
    try {
      await navigator.clipboard.writeText(waPreviewText);
      showToast('Text copy ho gaya — WhatsApp mein paste karein.');
    } catch {
      showToast('Text select karke copy karein.');
    }
  };

  return (
    <div
      className="relative min-h-screen pb-20 transition-colors duration-200"
      style={{
        backgroundColor: theme.appBg,
        color: theme.text,
        ['--app-primary' as string]: theme.primary,
        ['--app-soft' as string]: theme.softBg,
        ['--app-soft-text' as string]: theme.softText,
      }}
    >
      {/* Optional Live Animated Background Canvas (header & bottom bar stay solid) */}
      {theme.animation !== 'none' && <AnimatedThemeBackdrop animation={theme.animation} />}

      {/* Sticky Header with 3-Line Menu (☰) */}
      <header
        className="sticky top-0 z-40 text-white shadow-md transition-colors duration-200"
        style={{ backgroundColor: theme.headerBg }}
      >
        <div className="mx-auto flex max-w-[600px] items-center justify-between gap-2 px-3 py-2.5">
          <div className="flex min-w-0 items-center gap-2">
            <button
              type="button"
              onClick={() => setShowDrawer(true)}
              aria-label="Open settings menu"
              className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg border border-white/25 bg-white/15 transition active:scale-95"
            >
              <Menu className="h-5 w-5" />
            </button>

            <img
              src={APP_ICON_URL}
              alt="Sn Sharma Hajri Book"
              className="h-9 w-9 shrink-0 rounded-lg border border-white/30 object-cover shadow-sm"
            />
            <div className="truncate font-serif text-[15.5px] font-bold leading-[1.15]">
              Sn Sharma
              <br />
              Hajri Book
            </div>
          </div>

          <div className="flex shrink-0 items-center gap-1.5">
            <div className="rounded-full border border-white/30 bg-white/15 px-2.5 py-1 text-center text-[10.5px] font-bold leading-[1.15]">
              {data.workers.length} / {MAX_WORKERS}
              <br />
              Mazdoor
            </div>
            <button
              type="button"
              onClick={() => setShowInfo(true)}
              className="rounded-lg border border-white/30 bg-white/15 px-2.5 py-1 text-center text-[10.5px] font-bold leading-[1.15] transition active:scale-95"
            >
              App
              <br />
              Info
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="relative z-10 mx-auto max-w-[600px] p-3">
        {activeTab === 'daily' && (
          <DailyHajriView
            data={data}
            selectedDate={selectedDate}
            isDark={theme.isDark}
            onShiftDate={(delta) => setSelectedDate((prev) => shiftIsoDate(prev, delta))}
            onSetDate={setSelectedDate}
            onStepHajri={handleStepHajri}
            onSetHajri={handleSetHajri}
            onSetAdvance={handleSetAdvance}
            onSetNote={handleSetNote}
            onGoToWorkers={() => setActiveTab('workers')}
          />
        )}
        {activeTab === 'workers' && (
          <WorkersView
            workers={data.workers}
            editingWorker={editingWorker}
            isDark={theme.isDark}
            onSaveWorker={handleSaveWorker}
            onEditWorker={(w) => setEditingWorker(w)}
            onCancelEdit={() => setEditingWorker(null)}
            onDeleteWorker={handleDeleteWorker}
          />
        )}
        {activeTab === 'hisab' && (
          <HisabView
            data={data}
            selectedMonth={selectedMonth}
            isDark={theme.isDark}
            isExporting={isExporting}
            onSelectMonth={setSelectedMonth}
            onDownloadMonthlyPdf={() => handleMonthlyPdf(false)}
            onShareMonthlyPdf={() => handleMonthlyPdf(true)}
            onShareMonthlyWhatsApp={() =>
              handleShareText(buildMonthlyWhatsAppText(data, selectedMonth))
            }
            onDownloadWorkerPdf={(w) => handleWorkerPdf(w, false)}
            onShareWorkerPdf={(w) => handleWorkerPdf(w, true)}
            onShareWorkerWhatsApp={(w) =>
              handleShareText(buildWorkerWhatsAppText(data, w, selectedMonth), `${w.name} Hisab`)
            }
          />
        )}
      </main>

      {/* Fixed Bottom Navigation */}
      <nav
        className="fixed bottom-0 left-0 right-0 z-40 border-t transition-colors duration-200"
        style={{ backgroundColor: theme.cardBg, borderColor: theme.border }}
      >
        <div className="mx-auto grid max-w-[600px] grid-cols-3 py-2">
          {([
            { id: 'daily', label: 'Daily Hajri', Icon: ClipboardCheck },
            { id: 'workers', label: 'Rate & Mazdoor', Icon: Users },
            { id: 'hisab', label: 'Hisab & PDF', Icon: ReceiptText },
          ] as const).map(({ id, label, Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setActiveTab(id)}
                className="flex flex-col items-center gap-0.5 text-[11.5px] transition"
                style={{
                  color: active ? theme.primary : theme.muted,
                  fontWeight: active ? 700 : 600,
                }}
              >
                <Icon className="h-5 w-5" />
                <span>{label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* 3-Line Slide-Out Settings Menu Drawer */}
      {showDrawer && (
        <div className="fixed inset-0 z-50 flex">
          <button
            type="button"
            className="fixed inset-0 bg-black/50"
            onClick={() => setShowDrawer(false)}
            aria-label="Close menu"
          />
          <aside
            className="relative z-10 flex h-full w-[82%] max-w-[320px] flex-col shadow-2xl"
            style={{ backgroundColor: theme.cardBg, color: theme.text }}
          >
            {/* Drawer Header */}
            <div
              className="flex items-center justify-between px-4 py-4 text-white"
              style={{ backgroundColor: theme.headerBg }}
            >
              <div className="flex items-center gap-3">
                <img
                  src={APP_ICON_URL}
                  alt="Sn Sharma Hajri Book"
                  className="h-11 w-11 rounded-xl border border-white/30 object-cover"
                />
                <div>
                  <div className="font-serif text-[16px] font-bold leading-tight">Sn Sharma Hajri Book</div>
                  <div className="text-[11px] text-white/80">
                    {data.workers.length} / {MAX_WORKERS} Mazdoor • Settings
                  </div>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setShowDrawer(false)}
                className="rounded-lg p-1 hover:bg-white/15"
                aria-label="Close drawer"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="flex-1 space-y-4 overflow-y-auto p-4">
              {/* Live Animated Theme Picker Section */}
              <div>
                <div className="mb-2.5 flex items-center gap-2 text-xs font-bold uppercase tracking-wide" style={{ color: theme.muted }}>
                  <Palette className="h-4 w-4" />
                  <span>Live Animated Themes (5)</span>
                </div>
                <div className="grid grid-cols-2 gap-2">
                  {ANIMATED_THEMES.map((t) => {
                    const selected = t.id === theme.id;
                    return (
                      <button
                        key={t.id}
                        type="button"
                        onClick={() => setThemeId(t.id)}
                        className="relative overflow-hidden rounded-xl border p-2.5 text-left transition active:scale-95"
                        style={{
                          borderColor: selected ? theme.primary : theme.border,
                          borderWidth: selected ? '2px' : '1px',
                          backgroundColor: theme.isDark ? '#1a294d' : '#f9fafb',
                        }}
                      >
                        <div className="mb-2 flex h-7 overflow-hidden rounded-md border border-black/10">
                          <div className="w-1/2" style={{ backgroundColor: t.swatchTop }} />
                          <div
                            className="flex w-1/2 items-center justify-center text-[9px] font-extrabold text-black/65"
                            style={{ backgroundColor: t.swatchBottom }}
                          >
                            LIVE
                          </div>
                        </div>
                        <div className="flex items-center justify-between gap-1">
                          <div className="min-w-0">
                            <div className="truncate text-[12px] font-bold">{t.name}</div>
                            <div className="truncate text-[10px]" style={{ color: theme.muted }}>
                              {t.subtitle}
                            </div>
                          </div>
                          {selected && (
                            <span
                              className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-white"
                              style={{ backgroundColor: t.swatchTop }}
                            >
                              <Check className="h-3 w-3" />
                            </span>
                          )}
                        </div>
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Classic Solid Theme Picker Section */}
              <div className="border-t pt-3" style={{ borderColor: theme.border }}>
                <div className="mb-2.5 flex items-center gap-2 text-xs font-bold uppercase tracking-wide" style={{ color: theme.muted }}>
                  <Palette className="h-4 w-4" />
                  <span>Classic Solid Themes (6)</span>
                </div>
                <div className="grid grid-cols-2 gap-2">
                  {SOLID_THEMES.map((t) => {
                    const selected = t.id === theme.id;
                    return (
                      <button
                        key={t.id}
                        type="button"
                        onClick={() => setThemeId(t.id)}
                        className="relative overflow-hidden rounded-xl border p-2.5 text-left transition active:scale-95"
                        style={{
                          borderColor: selected ? theme.primary : theme.border,
                          borderWidth: selected ? '2px' : '1px',
                          backgroundColor: theme.isDark ? '#1a294d' : '#f9fafb',
                        }}
                      >
                        <div className="mb-2 flex h-7 overflow-hidden rounded-md border border-black/10">
                          <div className="w-1/2" style={{ backgroundColor: t.swatchTop }} />
                          <div className="w-1/2" style={{ backgroundColor: t.swatchBottom }} />
                        </div>
                        <div className="flex items-center justify-between gap-1">
                          <div className="min-w-0">
                            <div className="truncate text-[12px] font-bold">{t.name}</div>
                            <div className="truncate text-[10px]" style={{ color: theme.muted }}>
                              {t.subtitle}
                            </div>
                          </div>
                          {selected && (
                            <span
                              className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-white"
                              style={{ backgroundColor: t.swatchTop }}
                            >
                              <Check className="h-3 w-3" />
                            </span>
                          )}
                        </div>
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Actions */}
              <div className="space-y-2 border-t pt-3" style={{ borderColor: theme.border }}>
                <button
                  type="button"
                  onClick={handleShareApp}
                  className="flex w-full items-center gap-3 rounded-xl border px-3.5 py-3 text-left text-[13.5px] font-bold transition active:scale-[0.98]"
                  style={{ borderColor: '#bbf7d0', backgroundColor: '#dcfce7', color: '#166534' }}
                >
                  <Share2 className="h-4.5 w-4.5 shrink-0" />
                  <div>
                    <div>App Share Karein</div>
                    <div className="text-[11px] font-normal">Doston aur thekedaron ko bhejein</div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={handleExportBackup}
                  className="flex w-full items-center gap-3 rounded-xl border px-3.5 py-2.5 text-left text-[13px] font-bold transition active:scale-[0.98]"
                  style={{ borderColor: theme.border, backgroundColor: theme.softBg, color: theme.softText }}
                >
                  <Download className="h-4 w-4 shrink-0" />
                  <div>
                    <div>Data Backup Download</div>
                    <div className="text-[10.5px] font-normal opacity-80">Sabhi workers &amp; hajri JSON file</div>
                  </div>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setShowDrawer(false);
                    setShowInfo(true);
                  }}
                  className="flex w-full items-center gap-3 rounded-xl border px-3.5 py-2.5 text-left text-[13px] font-bold transition active:scale-[0.98]"
                  style={{ borderColor: theme.border }}
                >
                  <Info className="h-4 w-4 shrink-0" style={{ color: theme.primary }} />
                  <div>
                    <div>App Info &amp; Version</div>
                    <div className="text-[10.5px] font-normal" style={{ color: theme.muted }}>
                      v1.0.0 • Max {MAX_WORKERS} Workers
                    </div>
                  </div>
                </button>
              </div>
            </div>
          </aside>
        </div>
      )}

      {/* Toast Notification */}
      {toast && (
        <div className="fixed bottom-20 left-1/2 z-50 w-[90%] max-w-sm -translate-x-1/2 rounded-lg bg-[#1f2937] px-4 py-2.5 text-center text-xs font-semibold text-white shadow-lg">
          {toast}
        </div>
      )}

      {/* App Info Modal */}
      {showInfo && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-4">
          <div
            className="w-full max-w-sm rounded-2xl border p-5 shadow-2xl"
            style={{ backgroundColor: theme.cardBg, borderColor: theme.border, color: theme.text }}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <img
                  src={APP_ICON_URL}
                  alt="Sn Sharma Hajri Book"
                  className="h-10 w-10 rounded-lg object-cover shadow-sm"
                />
                <div>
                  <h3 className="text-base font-bold leading-tight">Sn Sharma Hajri Book</h3>
                  <p className="text-[11px]" style={{ color: theme.muted }}>
                    Version 1.0.0 • Up to {MAX_WORKERS} Workers
                  </p>
                </div>
              </div>
              <button type="button" onClick={() => setShowInfo(false)} aria-label="Close">
                <X className="h-5 w-5 opacity-70" />
              </button>
            </div>

            <div className="mt-4 rounded-xl p-3 text-xs leading-relaxed" style={{ backgroundColor: theme.softBg, color: theme.softText }}>
              <p className="font-bold">Native Android APK Ready</p>
              <p className="mt-1">
                Poora Kotlin + Jetpack Compose project <code>/android/</code> mein aur build workflow{' '}
                <code>.github/workflows/android.yml</code> mein synced hai (500 workers + 5 live animated themes + 6 solid themes + Settings menu + App Share).
              </p>
            </div>

            <button
              type="button"
              onClick={() => setShowInfo(false)}
              className="mt-4 w-full rounded-lg py-2.5 text-sm font-bold text-white"
              style={{ backgroundColor: theme.headerBg }}
            >
              OK
            </button>
          </div>
        </div>
      )}

      {/* Share Modal Fallback */}
      {waPreviewText && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-4">
          <div
            className="w-full max-w-sm rounded-2xl border p-4 shadow-2xl"
            style={{ backgroundColor: theme.cardBg, borderColor: theme.border, color: theme.text }}
          >
            <div className="mb-2 flex items-center justify-between">
              <h3 className="text-sm font-bold">{shareTitle}</h3>
              <button type="button" onClick={() => setWaPreviewText(null)} aria-label="Close">
                <X className="h-5 w-5 opacity-70" />
              </button>
            </div>
            <textarea
              readOnly
              value={waPreviewText}
              rows={8}
              className="w-full rounded-lg border p-2.5 font-mono text-[11.5px] outline-none"
              style={{
                backgroundColor: theme.isDark ? '#0f172a' : '#f9fafb',
                borderColor: theme.border,
                color: theme.text,
              }}
            />
            <div className="mt-3 grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={copyShareText}
                className="flex items-center justify-center gap-1.5 rounded-lg py-2.5 text-xs font-bold text-white"
                style={{ backgroundColor: theme.headerBg }}
              >
                <Copy className="h-3.5 w-3.5" />
                Copy Text
              </button>
              <a
                href={`https://wa.me/?text=${encodeURIComponent(waPreviewText)}`}
                target="_blank"
                rel="noopener noreferrer"
                className="flex items-center justify-center gap-1.5 rounded-lg bg-[#16a34a] py-2.5 text-xs font-bold text-white"
              >
                <ExternalLink className="h-3.5 w-3.5" />
                Open WhatsApp
              </a>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
