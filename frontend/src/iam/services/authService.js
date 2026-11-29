import { request } from '../../shared/api/http';

const BASE = '/api/v1/authentication';

export const authService = {
  signUp: (data) => request('POST', `${BASE}/sign-up`, data),
};
