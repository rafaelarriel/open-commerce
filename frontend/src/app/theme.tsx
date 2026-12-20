import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
type Theme = 'light' | 'dark' | 'system';
const ThemeContext = createContext<{ theme: Theme; setTheme: (value: Theme) => void }>({ theme: 'system', setTheme: () => {} });
export function ThemeProvider({ children }: { children: ReactNode }) {
  const [theme, setTheme] = useState<Theme>(() => { const value = localStorage.getItem('opencommerce.theme'); return value === 'light' || value === 'dark' ? value : 'system'; });
  useEffect(() => {
    const media = window.matchMedia?.('(prefers-color-scheme: dark)');
    const apply = () => { document.documentElement.classList.toggle('dark', theme === 'dark' || (theme === 'system' && !!media?.matches)); };
    apply(); localStorage.setItem('opencommerce.theme', theme);
    media?.addEventListener('change', apply); return () => media?.removeEventListener('change', apply);
  }, [theme]);
  return <ThemeContext.Provider value={{ theme, setTheme }}>{children}</ThemeContext.Provider>;
}
export const useTheme = () => useContext(ThemeContext);
