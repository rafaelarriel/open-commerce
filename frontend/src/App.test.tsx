// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App';
import i18n from './app/i18n';

beforeEach(async () => { localStorage.clear(); location.hash = '#/'; await i18n.changeLanguage('en'); });
afterEach(() => { cleanup(); vi.unstubAllGlobals(); });
describe('application shell', () => {
  it('shows connecting until the real backend responds successfully', async () => {
    let resolve!: (value: unknown) => void;
    vi.stubGlobal('fetch', vi.fn(() => new Promise(r => { resolve = r; })));
    render(<App />);
    expect(screen.getAllByText('Connecting...').length).toBeGreaterThan(0);
    resolve({ ok: true, json: async () => ({ status: 'OK' }) });
    expect((await screen.findAllByText('Connected')).length).toBeGreaterThan(0);
  });
  it('reports network failure and retries', async () => {
    const fetchMock = vi.fn().mockRejectedValueOnce(new Error('offline')).mockResolvedValueOnce({ ok: true, json: async () => ({ status: 'OK' }) });
    vi.stubGlobal('fetch', fetchMock); render(<App />);
    fireEvent.click(await screen.findByText('Retry'));
    await waitFor(() => expect(screen.getAllByText('Connected').length).toBeGreaterThan(0));
    expect(fetchMock).toHaveBeenCalledTimes(2);
  });
  it('never reports a failed response as connected', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false })); render(<App />);
    expect((await screen.findAllByText('Backend unavailable')).length).toBeGreaterThan(0);
    expect(screen.queryByText('Connected')).toBeNull();
  });
  it('rejects an invalid successful response', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: true, json: async () => ({ status: 'DOWN' }) })); render(<App />);
    expect((await screen.findAllByText('Backend unavailable')).length).toBeGreaterThan(0);
    expect(screen.queryByText('Connected')).toBeNull();
  });
  it('follows changes to the operating system theme', () => {
    let notify!: () => void;
    const media = { matches: false, addEventListener: (_: string, listener: () => void) => { notify = listener; }, removeEventListener: () => {} };
    vi.stubGlobal('matchMedia', () => media);
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false })); render(<App />);
    expect(document.documentElement.classList.contains('dark')).toBe(false);
    media.matches = true; notify();
    expect(document.documentElement.classList.contains('dark')).toBe(true);
  });
  it('updates contextual navigation and persists the collapsed state', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false })); render(<App />);
    fireEvent.click(within(screen.getByRole('navigation', { name: 'Module navigation' })).getByText('Catalog'));
    expect(screen.getByRole('link', { name: 'Units of measure' })).toBeTruthy();
    expect(screen.getByText('In development')).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Collapse sidebar' }));
    expect(localStorage.getItem('opencommerce.sidebar')).toBe('collapsed');
    expect(screen.getByRole('button', { name: 'Expand sidebar' })).toBeTruthy();
  });
  it('switches language and theme and persists preferences', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false })); render(<App />);
    fireEvent.change(screen.getByLabelText('Theme'), { target: { value: 'dark' } });
    expect(document.documentElement.classList.contains('dark')).toBe(true);
    expect(localStorage.getItem('opencommerce.theme')).toBe('dark');
    fireEvent.change(screen.getByLabelText('Language'), { target: { value: 'pt-BR' } });
    expect((await screen.findAllByText('Visão geral')).length).toBeGreaterThan(0);
    expect(localStorage.getItem('opencommerce.language')).toBe('pt-BR');
  });
});
