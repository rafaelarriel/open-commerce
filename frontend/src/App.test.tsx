// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from './App';

afterEach(() => { cleanup(); vi.unstubAllGlobals(); });
describe('health screen', () => {
  it('shows loading and only reports OK after a successful response', async () => {
    let resolve!: (value: unknown) => void;
    vi.stubGlobal('fetch', vi.fn(() => new Promise(r => { resolve = r; })));
    render(<App />);
    expect(screen.getByText('Connecting...')).toBeTruthy();
    resolve({ ok: true, json: async () => ({ status: 'OK' }) });
    expect(await screen.findByText('OK')).toBeTruthy();
  });
  it('shows unavailable on network failure and retries', async () => {
    const fetchMock = vi.fn().mockRejectedValueOnce(new Error('offline')).mockResolvedValueOnce({ ok: true, json: async () => ({ status: 'OK' }) });
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);
    fireEvent.click(await screen.findByText('Retry'));
    await waitFor(() => expect(screen.getByText('OK')).toBeTruthy());
    expect(fetchMock).toHaveBeenCalledTimes(2);
  });
  it('does not report OK for an unhealthy response', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false }));
    render(<App />);
    expect(await screen.findByText('Unavailable')).toBeTruthy();
  });
});
