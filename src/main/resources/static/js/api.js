// Relative base — served by the same Spring Boot instance
const API_BASE = '/api';

// ---------------------------------------------------------------------------
// Core fetch wrapper
// ---------------------------------------------------------------------------

async function apiFetch(path, options = {}) {
  const token = Auth.getAccessToken();
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });

  if (res.status === 401) return _refreshAndRetry(path, options);
  if (res.status === 204 || res.headers.get('content-length') === '0') return null;

  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`);
  return data;
}

async function _refreshAndRetry(path, options) {
  const refreshToken = Auth.getRefreshToken();
  if (!refreshToken) { Auth.logout(); throw new Error('Session expired'); }

  try {
    const res = await fetch(`${API_BASE}/auth/refresh-token`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    });
    if (!res.ok) { Auth.logout(); throw new Error('Session expired'); }
    const { access_token, refresh_token } = await res.json();
    Auth.saveTokens(access_token, refresh_token);
    return apiFetch(path, options);
  } catch (e) {
    Auth.logout();
    throw e;
  }
}

// ---------------------------------------------------------------------------
// Shared utilities
// ---------------------------------------------------------------------------

const Utils = {
  formatDate(iso, includeTime = false) {
    if (!iso) return '—';
    const d = new Date(iso);
    const opts = { day: '2-digit', month: 'short', year: 'numeric' };
    if (includeTime) { opts.hour = '2-digit'; opts.minute = '2-digit'; }
    return d.toLocaleString('en-GB', opts);
  },

  truncate(str, len = 24) {
    if (!str) return '—';
    return str.length > len ? str.slice(0, len) + '…' : str;
  },

  computeDeviceStatus(device) {
    if (!device.is_authorized) return 'pending';
    if (device.expires_at && new Date(device.expires_at) <= new Date()) return 'expired';
    if (device.is_trial) return 'trial';
    return 'authorized';
  },

  statusBadge(status) {
    const map = {
      authorized: ['bg-green-100 text-green-700 ring-green-600/20', 'Authorized'],
      trial:      ['bg-yellow-100 text-yellow-700 ring-yellow-600/20', 'Trial'],
      expired:    ['bg-red-100 text-red-700 ring-red-600/20', 'Expired'],
      pending:    ['bg-gray-100 text-gray-600 ring-gray-500/20', 'Pending'],
    };
    const [cls, label] = map[status] || map.pending;
    return `<span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ring-1 ring-inset ${cls}">${label}</span>`;
  },

  trialDaysLeft(expiresAt) {
    if (!expiresAt) return null;
    const ms = new Date(expiresAt) - new Date();
    return Math.max(0, Math.ceil(ms / 86400000));
  },

  showToast(message, type = 'info') {
    const colors = { success: 'bg-green-600', error: 'bg-red-600', info: 'bg-blue-600', warning: 'bg-amber-500' };
    const t = document.createElement('div');
    t.className = `fixed top-4 right-4 z-[200] flex items-center gap-3 px-4 py-3 rounded-lg shadow-xl text-white text-sm max-w-sm ${colors[type] || colors.info} transition-all`;
    t.innerHTML = `<span class="flex-1">${message}</span><button onclick="this.parentElement.remove()" class="opacity-70 hover:opacity-100 text-lg leading-none">&times;</button>`;
    document.body.appendChild(t);
    setTimeout(() => t?.remove(), 5000);
  },

  openModal(id) {
    const el = document.getElementById(id);
    if (el) { el.classList.remove('hidden'); }
  },

  closeModal(id) {
    const el = document.getElementById(id);
    if (el) { el.classList.add('hidden'); }
  },

  skeletonRows(cols, count = 5) {
    return Array.from({ length: count }, () =>
      `<tr>${Array.from({ length: cols }, () =>
        `<td class="px-4 py-3"><div class="h-4 bg-gray-200 rounded animate-pulse"></div></td>`
      ).join('')}</tr>`
    ).join('');
  },

  emptyState(message = 'No data found', cols = 6) {
    return `<tr><td colspan="${cols}" class="px-4 py-16 text-center text-gray-400">
      <svg class="mx-auto h-12 w-12 text-gray-300 mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"/>
      </svg>
      <p>${message}</p></td></tr>`;
  },
};

// ---------------------------------------------------------------------------
// Auth API
// ---------------------------------------------------------------------------

const AuthAPI = {
  async login(username, password) {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || 'Login failed');
    return data;
  },
};

// ---------------------------------------------------------------------------
// Stats API (derived from paginated endpoints)
// ---------------------------------------------------------------------------

const StatsAPI = {
  async getDeviceStats() {
    const [all, authorized, trial, expired, pending] = await Promise.all([
      apiFetch('/admin/devices?size=1&status=all'),
      apiFetch('/admin/devices?size=1&status=authorized'),
      apiFetch('/admin/devices?size=1&status=trial'),
      apiFetch('/admin/devices?size=1&status=expired'),
      apiFetch('/admin/devices?size=1&status=pending'),
    ]);
    return {
      total:      all.totalElements,
      authorized: authorized.totalElements,
      trial:      trial.totalElements,
      expired:    expired.totalElements,
      pending:    pending.totalElements,
    };
  },

  async getUserStats() {
    const d = await apiFetch('/admin/users?size=1');
    return { total: d.totalElements };
  },

  async getSourceStats() {
    const d = await apiFetch('/admin/sources?size=1');
    return { total: d.totalElements };
  },
};

// ---------------------------------------------------------------------------
// Devices API
// ---------------------------------------------------------------------------

const DevicesAPI = {
  list: (page = 0, size = 20, status = 'all') =>
    apiFetch(`/admin/devices?page=${page}&size=${size}&status=${status}`),

  getById: (id) => apiFetch(`/admin/devices/${id}`),

  authorize: (id, expiresAt) => apiFetch(`/admin/devices/${id}/authorize`, {
    method: 'POST',
    body: JSON.stringify({ expires_at: expiresAt || null }),
  }),

  revoke: (id) => apiFetch(`/admin/devices/${id}/revoke`, { method: 'POST' }),

  update: (id, data) => apiFetch(`/admin/devices/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  }),
};

// ---------------------------------------------------------------------------
// Users API
// ---------------------------------------------------------------------------

const UsersAPI = {
  list: (page = 0, size = 20) => apiFetch(`/admin/users?page=${page}&size=${size}`),
  getById: (id) => apiFetch(`/admin/users/${id}`),
  create: (data) => apiFetch('/admin/users', { method: 'POST', body: JSON.stringify(data) }),
  update: (id, data) => apiFetch(`/admin/users/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id) => apiFetch(`/admin/users/${id}`, { method: 'DELETE' }),
};

// ---------------------------------------------------------------------------
// Sources API
// ---------------------------------------------------------------------------

const SourcesAPI = {
  list: (page = 0, size = 20) => apiFetch(`/admin/sources?page=${page}&size=${size}`),
  create: (data) => apiFetch('/admin/sources', { method: 'POST', body: JSON.stringify(data) }),
  update: (id, data) => apiFetch(`/admin/sources/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id) => apiFetch(`/admin/sources/${id}`, { method: 'DELETE' }),
  assignToDevices: (id, deviceIds) => apiFetch(`/admin/sources/${id}/assign`, {
    method: 'POST',
    body: JSON.stringify({ deviceIds }),
  }),
  makeGlobal: (id) => apiFetch(`/admin/sources/${id}/global`, { method: 'POST' }),
};
