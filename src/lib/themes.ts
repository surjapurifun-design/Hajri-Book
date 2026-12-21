export type ThemeAnimation = 'none' | 'river' | 'mustard' | 'rain' | 'petals' | 'fireflies';

export type ThemeId =
  | 'navy'
  | 'forest'
  | 'sunset'
  | 'sky'
  | 'violet'
  | 'dark'
  | 'river'
  | 'mustard'
  | 'rain'
  | 'petals'
  | 'fireflies';

export interface AppTheme {
  id: ThemeId;
  name: string;
  subtitle: string;
  isDark: boolean;
  animation: ThemeAnimation;
  headerBg: string;
  primary: string;
  appBg: string;
  cardBg: string;
  border: string;
  softBg: string;
  softText: string;
  text: string;
  muted: string;
  swatchTop: string;
  swatchBottom: string;
}

export const THEME_STORAGE_KEY = 'sn_sharma_theme_v1';

export const APP_THEMES: AppTheme[] = [
  // 5 Live Animated Background Themes (header & bottom bar remain solid)
  {
    id: 'river',
    name: 'Behta Paani',
    subtitle: 'Live River Waves',
    isDark: false,
    animation: 'river',
    headerBg: '#0e7490',
    primary: '#0284c7',
    appBg: '#cffafe',
    cardBg: '#ffffff',
    border: '#bae6fd',
    softBg: '#e0f2fe',
    softText: '#0c4a6e',
    text: '#0f172a',
    muted: '#475569',
    swatchTop: '#0e7490',
    swatchBottom: '#67e8f9',
  },
  {
    id: 'mustard',
    name: 'Sarso Khet',
    subtitle: 'Swaying Flowers',
    isDark: false,
    animation: 'mustard',
    headerBg: '#2e6b46',
    primary: '#15803d',
    appBg: '#fef9c3',
    cardBg: '#ffffff',
    border: '#d9f99d',
    softBg: '#fef9c3',
    softText: '#3f6212',
    text: '#1f2d23',
    muted: '#4d6b43',
    swatchTop: '#2e6b46',
    swatchBottom: '#facc15',
  },
  {
    id: 'rain',
    name: 'Halki Baarish',
    subtitle: 'Live Monsoon Rain',
    isDark: false,
    animation: 'rain',
    headerBg: '#334155',
    primary: '#0369a1',
    appBg: '#cbd5e1',
    cardBg: '#ffffff',
    border: '#cbd5e1',
    softBg: '#f1f5f9',
    softText: '#1e293b',
    text: '#0f172a',
    muted: '#475569',
    swatchTop: '#334155',
    swatchBottom: '#94a3b8',
  },
  {
    id: 'petals',
    name: 'Gulab Breeze',
    subtitle: 'Floating Petals',
    isDark: false,
    animation: 'petals',
    headerBg: '#9f1239',
    primary: '#be123c',
    appBg: '#fff1f2',
    cardBg: '#ffffff',
    border: '#fecdd3',
    softBg: '#ffe4e6',
    softText: '#881337',
    text: '#3b1628',
    muted: '#7f4c60',
    swatchTop: '#9f1239',
    swatchBottom: '#fda4af',
  },
  {
    id: 'fireflies',
    name: 'Raat Ke Jugnu',
    subtitle: 'Night Fireflies',
    isDark: true,
    animation: 'fireflies',
    headerBg: '#0f172a',
    primary: '#2563eb',
    appBg: '#090f24',
    cardBg: '#13203d',
    border: '#24355a',
    softBg: '#172c54',
    softText: '#fef08a',
    text: '#f1f5f9',
    muted: '#94a3b8',
    swatchTop: '#0f172a',
    swatchBottom: '#fde047',
  },
  // 6 Classic Solid Themes
  {
    id: 'navy',
    name: 'Classic Navy',
    subtitle: 'Original',
    isDark: false,
    animation: 'none',
    headerBg: '#1a3a7a',
    primary: '#1a3a7a',
    appBg: '#f4f6f9',
    cardBg: '#ffffff',
    border: '#e5e7eb',
    softBg: '#f0f4ff',
    softText: '#102a5e',
    text: '#1f2937',
    muted: '#6b7280',
    swatchTop: '#1a3a7a',
    swatchBottom: '#eff6ff',
  },
  {
    id: 'forest',
    name: 'Forest Green',
    subtitle: 'Calm Sage',
    isDark: false,
    animation: 'none',
    headerBg: '#2e6b46',
    primary: '#2e6b46',
    appBg: '#f3f7f2',
    cardBg: '#ffffff',
    border: '#d6e4d6',
    softBg: '#eaf4ec',
    softText: '#1b432b',
    text: '#1f2d23',
    muted: '#5c7262',
    swatchTop: '#2e6b46',
    swatchBottom: '#cfe2cf',
  },
  {
    id: 'sunset',
    name: 'Golden Sunset',
    subtitle: 'Warm Coral',
    isDark: false,
    animation: 'none',
    headerBg: '#be185d',
    primary: '#db2777',
    appBg: '#fff7ed',
    cardBg: '#ffffff',
    border: '#fbd5e3',
    softBg: '#fdf2f8',
    softText: '#831843',
    text: '#3b1628',
    muted: '#86536b',
    swatchTop: '#db2777',
    swatchBottom: '#fde68a',
  },
  {
    id: 'sky',
    name: 'Sky Breeze',
    subtitle: 'Fresh Blue',
    isDark: false,
    animation: 'none',
    headerBg: '#0369a1',
    primary: '#0284c7',
    appBg: '#f0f9ff',
    cardBg: '#ffffff',
    border: '#cce7f7',
    softBg: '#e0f2fe',
    softText: '#0c4a6e',
    text: '#0c2f4a',
    muted: '#52738c',
    swatchTop: '#0284c7',
    swatchBottom: '#bae6fd',
  },
  {
    id: 'violet',
    name: 'Royal Violet',
    subtitle: 'Pastel Pop',
    isDark: false,
    animation: 'none',
    headerBg: '#6d28d9',
    primary: '#7c3aed',
    appBg: '#f7f4ff',
    cardBg: '#ffffff',
    border: '#e2d7fa',
    softBg: '#f3e8ff',
    softText: '#4c1d95',
    text: '#2a1847',
    muted: '#6e5a8c',
    swatchTop: '#7c3aed',
    swatchBottom: '#f5d0fe',
  },
  {
    id: 'dark',
    name: 'Night Sky',
    subtitle: 'Dark Mode',
    isDark: true,
    animation: 'none',
    headerBg: '#0b1938',
    primary: '#60a5fa',
    appBg: '#0a1226',
    cardBg: '#13203d',
    border: '#24355a',
    softBg: '#172c54',
    softText: '#dbeafe',
    text: '#f1f5f9',
    muted: '#94a3b8',
    swatchTop: '#0b1938',
    swatchBottom: '#1d4ed8',
  },
];

export const ANIMATED_THEMES = APP_THEMES.filter((t) => t.animation !== 'none');
export const SOLID_THEMES = APP_THEMES.filter((t) => t.animation === 'none');

export function loadThemeId(): ThemeId {
  try {
    const saved = localStorage.getItem(THEME_STORAGE_KEY) as ThemeId | null;
    if (saved && APP_THEMES.some((t) => t.id === saved)) return saved;
  } catch {
    // Ignore storage errors
  }
  return 'navy';
}

export function saveThemeId(id: ThemeId): void {
  try {
    localStorage.setItem(THEME_STORAGE_KEY, id);
  } catch {
    // Ignore storage errors
  }
}

export function getThemeById(id: ThemeId): AppTheme {
  return APP_THEMES.find((t) => t.id === id) ?? SOLID_THEMES[0];
}
