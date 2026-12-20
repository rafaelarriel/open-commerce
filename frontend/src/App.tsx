import { useState } from 'react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { HashRouter } from 'react-router-dom';
import { AppShell } from './components/layout/AppShell';
import { ThemeProvider } from './app/theme';
import './app/i18n';

export default function App() {
  const [client] = useState(() => new QueryClient({ defaultOptions: { queries: { retry: false, refetchOnWindowFocus: true } } }));
  return <QueryClientProvider client={client}><ThemeProvider><HashRouter><AppShell /></HashRouter></ThemeProvider></QueryClientProvider>;
}
