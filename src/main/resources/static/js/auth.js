const Auth = {
  _ACCESS_KEY: 'cobra_access_token',
  _REFRESH_KEY: 'cobra_refresh_token',

  saveTokens(accessToken, refreshToken) {
    localStorage.setItem(this._ACCESS_KEY, accessToken);
    localStorage.setItem(this._REFRESH_KEY, refreshToken);
  },

  getAccessToken() {
    return localStorage.getItem(this._ACCESS_KEY);
  },

  getRefreshToken() {
    return localStorage.getItem(this._REFRESH_KEY);
  },

  clearTokens() {
    localStorage.removeItem(this._ACCESS_KEY);
    localStorage.removeItem(this._REFRESH_KEY);
  },

  decodeToken(token) {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      // Base64url → Base64 → decode
      const b64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const padded = b64 + '==='.slice((b64.length % 4) || 4);
      return JSON.parse(atob(padded));
    } catch {
      return null;
    }
  },

  isLoggedIn() {
    const token = this.getAccessToken();
    if (!token) return false;
    const payload = this.decodeToken(token);
    if (!payload || !payload.exp) return false;
    return payload.exp * 1000 > Date.now();
  },

  isAdmin() {
    const token = this.getAccessToken();
    if (!token) return false;
    const payload = this.decodeToken(token);
    return payload?.isAdmin === true;
  },

  getUsername() {
    const token = this.getAccessToken();
    if (!token) return null;
    return this.decodeToken(token)?.username || null;
  },

  requireAdmin() {
    if (!this.isLoggedIn() || !this.isAdmin()) {
      window.location.href = '/index.html';
    }
  },

  async logout() {
    try {
      const refreshToken = this.getRefreshToken();
      if (refreshToken) {
        await fetch('/api/auth/logout', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ refreshToken }),
        });
      }
    } catch (_) { /* best-effort */ }
    this.clearTokens();
    window.location.href = '/index.html';
  },
};
