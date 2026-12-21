export type ThemeId = 'navy' | 'forest' | 'sunset' | 'sky' | 'violet' | 'dark';

export interface AppTheme {
  id: ThemeId;
  name: string;
  subtitle: string;
  isDark: boolean;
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
  {
    id: 'navy',
    name: 'Classic Navy',
    subtitle: 'Original',
    isDark: false,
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
  return APP_THEMES.find((t) => t.id === id) ?? APP_THEMES[0];
}
