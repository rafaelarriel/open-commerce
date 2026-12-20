declare global {
  interface Window { openCommerce?: { health(): Promise<boolean> } }
}

export async function checkHealth(signal?: AbortSignal): Promise<boolean> {
  if (window.openCommerce) return window.openCommerce.health();
  const baseUrl = import.meta.env.VITE_BACKEND_URL || 'http://127.0.0.1:8080';
  const response = await fetch(`${baseUrl}/health`, { cache: 'no-store', signal });
  if (!response.ok) return false;
  const body: unknown = await response.json();
  return typeof body === 'object' && body !== null && 'status' in body && body.status === 'OK';
}
