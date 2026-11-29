import { request } from '../../shared/api/http';

const BASE = '/api/v1/clients';

export const clientService = {
  getAll: (q = '') => request('GET', q ? `${BASE}?q=${encodeURIComponent(q)}` : BASE),
  create: (data) => request('POST', BASE, data),
};
