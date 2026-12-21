export const MAX_WORKERS = 500;
export const MONTH_FILTER_ALL = 'all';
export const STORAGE_KEY = 'sn_sharma_hajri_book_v2';

export interface Worker {
  id: number;
  name: string;
  rate: number;
  phone: string;
}

export interface AttendanceRecord {
  hajri: number;
  adv: number;
  note: string;
}

export interface WorkerBookData {
  workers: Worker[];
  records: Record<string, Record<string, AttendanceRecord>>;
}

export interface WorkerPeriodSummary {
  worker: Worker;
  totalHajri: number;
  totalEarned: number;
  totalAdvance: number;
  netBaki: number;
}

export interface DaySummary {
  totalHajri: number;
  totalWages: number;
  totalAdvance: number;
}

export interface HisabSummary {
  rows: WorkerPeriodSummary[];
  totalHajri: number;
  totalEarned: number;
  totalAdvance: number;
  netBaki: number;
}

export interface WorkerDailyEntry {
  date: string;
  hajri: number;
  earned: number;
  advance: number;
  note: string;
}

export function initialSeedData(): WorkerBookData {
  return {
    workers: [],
    records: {},
  };
}

export function loadData(): WorkerBookData {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return initialSeedData();
    const parsed = JSON.parse(raw) as Partial<WorkerBookData>;
    if (!Array.isArray(parsed.workers) || typeof parsed.records !== 'object' || !parsed.records) {
      return initialSeedData();
    }
    return {
      workers: parsed.workers.map((w) => ({
        id: Number(w.id),
        name: String(w.name ?? ''),
        rate: Number(w.rate) || 0,
        phone: String(w.phone ?? ''),
      })),
      records: parsed.records,
    };
  } catch {
    return initialSeedData();
  }
}

export function saveData(data: WorkerBookData): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
  } catch {
    // Ignore storage quota errors
  }
}

export function todayIso(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function shiftIsoDate(iso: string, deltaDays: number): string {
  const [y, m, d] = iso.split('-').map(Number);
  if (!y || !m || !d) return todayIso();
  const dt = new Date(y, m - 1, d);
  dt.setDate(dt.getDate() + deltaDays);
  return `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}`;
}

export function formatSlashDate(iso: string): string {
  const parts = iso.split('-');
  if (parts.length !== 3) return iso;
  return `${parts[2]}/${parts[1]}/${parts[0]}`;
}

export function formatMonthLabel(monthKey: string): string {
  if (monthKey === MONTH_FILTER_ALL) return 'All Months (सभी महीने)';
  const [y, m] = monthKey.split('-').map(Number);
  if (!y || !m) return monthKey;
  const dt = new Date(y, m - 1, 1);
  return dt.toLocaleString('en-US', { month: 'long', year: 'numeric' });
}

export function roundOne(value: number): number {
  return Math.round(value * 10) / 10;
}

export function formatHajri(value: number): string {
  return roundOne(value).toFixed(1);
}

export function formatHajriCompact(value: number): string {
  const r = roundOne(value);
  return r % 1 === 0 ? String(Math.trunc(r)) : r.toFixed(1);
}

export function sanitizeHajri(value: number): number {
  if (!Number.isFinite(value) || value < 0) return 0;
  return roundOne(value);
}

export function getRecord(data: WorkerBookData, date: string, workerId: number): AttendanceRecord {
  const rec = data.records[date]?.[String(workerId)];
  return rec ?? { hajri: 0, adv: 0, note: '' };
}

export function updateRecord(
  data: WorkerBookData,
  date: string,
  workerId: number,
  updater: (prev: AttendanceRecord) => AttendanceRecord
): WorkerBookData {
  const key = String(workerId);
  const current = getRecord(data, date, workerId);
  const nextRaw = updater(current);
  const next: AttendanceRecord = {
    hajri: sanitizeHajri(nextRaw.hajri),
    adv: Math.max(0, Math.round(Number(nextRaw.adv) || 0)),
    note: String(nextRaw.note ?? ''),
  };

  const dayMap = { ...(data.records[date] ?? {}) };
  if (next.hajri === 0 && next.adv === 0 && next.note.trim() === '') {
    delete dayMap[key];
  } else {
    dayMap[key] = next;
  }

  const records = { ...data.records };
  if (Object.keys(dayMap).length === 0) {
    delete records[date];
  } else {
    records[date] = dayMap;
  }
  return { ...data, records };
}

export function getDaySummary(data: WorkerBookData, date: string): DaySummary {
  let totalHajri = 0;
  let totalWages = 0;
  let totalAdvance = 0;
  for (const w of data.workers) {
    const r = getRecord(data, date, w.id);
    totalHajri += r.hajri;
    totalWages += Math.round(r.hajri * w.rate);
    totalAdvance += r.adv;
  }
  return {
    totalHajri: roundOne(totalHajri),
    totalWages,
    totalAdvance,
  };
}

export function getWorkerPeriodSummary(
  data: WorkerBookData,
  worker: Worker,
  monthFilter: string
): WorkerPeriodSummary {
  let hajri = 0;
  let adv = 0;
  const key = String(worker.id);
  for (const date of Object.keys(data.records)) {
    if (monthFilter === MONTH_FILTER_ALL || date.startsWith(monthFilter)) {
      const r = data.records[date]?.[key];
      if (r) {
        hajri += r.hajri || 0;
        adv += r.adv || 0;
      }
    }
  }
  const totalHajri = roundOne(hajri);
  const totalEarned = Math.round(totalHajri * worker.rate);
  return {
    worker,
    totalHajri,
    totalEarned,
    totalAdvance: adv,
    netBaki: totalEarned - adv,
  };
}

export function getHisabSummary(data: WorkerBookData, monthFilter: string): HisabSummary {
  const rows = data.workers.map((w) => getWorkerPeriodSummary(data, w, monthFilter));
  const totalHajri = roundOne(rows.reduce((sum, r) => sum + r.totalHajri, 0));
  const totalEarned = rows.reduce((sum, r) => sum + r.totalEarned, 0);
  const totalAdvance = rows.reduce((sum, r) => sum + r.totalAdvance, 0);
  return {
    rows,
    totalHajri,
    totalEarned,
    totalAdvance,
    netBaki: totalEarned - totalAdvance,
  };
}

export function getWorkerDailyEntries(
  data: WorkerBookData,
  worker: Worker,
  monthFilter: string
): WorkerDailyEntry[] {
  const key = String(worker.id);
  return Object.keys(data.records)
    .filter((date) => monthFilter === MONTH_FILTER_ALL || date.startsWith(monthFilter))
    .sort()
    .map((date) => {
      const r = data.records[date]?.[key];
      if (!r || (r.hajri === 0 && r.adv === 0 && !r.note.trim())) return null;
      return {
        date,
        hajri: roundOne(r.hajri),
        earned: Math.round(r.hajri * worker.rate),
        advance: r.adv,
        note: r.note,
      };
    })
    .filter((e): e is WorkerDailyEntry => e !== null);
}

export function getAvailableMonths(data: WorkerBookData): string[] {
  const set = new Set<string>([todayIso().slice(0, 7)]);
  for (const date of Object.keys(data.records)) {
    if (date.length >= 7) set.add(date.slice(0, 7));
  }
  return Array.from(set).sort().reverse();
}

export function buildMonthlyWhatsAppText(
  data: WorkerBookData,
  monthFilter: string
): string {
  const summary = getHisabSummary(data, monthFilter);
  const lines = [
    '*Sn Sharma Hajri Book - Hisab*',
    `Period: ${formatMonthLabel(monthFilter)}`,
    '----------------------------',
  ];
  if (summary.rows.length === 0) {
    lines.push('Abhi koi mazdoor add nahi hai.');
  } else {
    summary.rows.forEach((row, i) => {
      lines.push(
        `${i + 1}. ${row.worker.name} (Rate: ₹${row.worker.rate})\n` +
          `   Hajri: ${formatHajri(row.totalHajri)} | Earned: ₹${row.totalEarned}\n` +
          `   Advance: ₹${row.totalAdvance} | Baki: ₹${row.netBaki}`
      );
    });
  }
  lines.push(
    '----------------------------',
    `Total Hajri: ${formatHajri(summary.totalHajri)}`,
    `Total Earned: ₹${summary.totalEarned}`,
    `Total Advance: ₹${summary.totalAdvance}`,
    `*Net Baki: ₹${summary.netBaki}*`
  );
  return lines.join('\n');
}

export function buildWorkerWhatsAppText(
  data: WorkerBookData,
  worker: Worker,
  monthFilter: string
): string {
  const s = getWorkerPeriodSummary(data, worker, monthFilter);
  const entries = getWorkerDailyEntries(data, worker, monthFilter);
  const lines = [
    '*Sn Sharma Hajri Book - Worker Hisab*',
    `Worker: ${worker.name}`,
    `Rate: ₹${worker.rate}/hajri`,
    ...(worker.phone ? [`Phone: ${worker.phone}`] : []),
    `Period: ${formatMonthLabel(monthFilter)}`,
    '----------------------------',
    `Total Hajri: ${formatHajri(s.totalHajri)}`,
    `Total Earned: ₹${s.totalEarned}`,
    `Total Advance: ₹${s.totalAdvance}`,
    `*Net Baki: ₹${s.netBaki}*`,
  ];
  if (entries.length > 0) {
    lines.push('----------------------------', 'Daily Details:');
    for (const e of entries) {
      const note = e.note.trim() ? ` (${e.note.trim()})` : '';
      lines.push(`${formatSlashDate(e.date)}: ${formatHajriCompact(e.hajri)} hajri | ₹${e.earned} | Adv ₹${e.advance}${note}`);
    }
  }
  return lines.join('\n');
}
