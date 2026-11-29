import { request, tokenStore } from '../../shared/api/http';

const BASE = '/api/v1/authentication';

export const authService = {
  signUp: (data) => request('POST', `${BASE}/sign-up`, data),
  async signIn(data) {
    const result = await request('POST', `${BASE}/sign-in`, data);
    tokenStore.set(result.token);
    return result.user;
  },
  async signOut() {
    try { await request('POST', `${BASE}/sign-out`); } finally { tokenStore.clear(); }
  },
  me: () => request('GET', '/api/v1/users/me'),
  hasToken: () => Boolean(tokenStore.get()),
};
