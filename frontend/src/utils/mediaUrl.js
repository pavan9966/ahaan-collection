import defaultSareeImg from '../assets/products/default-saree.jpg';

const API_ORIGIN = (import.meta.env.VITE_API_BASE_URL || '')
  .replace(/\/api\/?$/i, '')
  .replace(/\/+$/, '');

/**
 * Normalizes product/return/CMS media URLs so relative `/uploads/...` paths,
 * legacy `http://localhost:8080/uploads/...` DB rows, and optional `VITE_API_BASE_URL`
 * origins all resolve cleanly across desktop, LAN IPs, and dev tunnels.
 */
export function resolveMediaUrl(rawUrl, fallback = defaultSareeImg) {
  if (!rawUrl || typeof rawUrl !== 'string') return fallback;
  const trimmed = rawUrl.trim();
  if (!trimmed) return fallback;
  if (trimmed.startsWith('data:') || trimmed.startsWith('blob:')) return trimmed;

  // Rewrite legacy localhost/127.0.0.1 backend upload URLs to relative paths
  const normalized = trimmed.replace(/^https?:\/\/(localhost|127\.0\.0\.1)(:\d+)?/i, '');

  if (normalized.startsWith('/uploads/')) {
    return API_ORIGIN ? `${API_ORIGIN}${normalized}` : normalized;
  }
  if (normalized.startsWith('/')) {
    return normalized;
  }
  if (/^https?:\/\//i.test(normalized)) {
    return normalized;
  }
  return `/${normalized}`;
}
