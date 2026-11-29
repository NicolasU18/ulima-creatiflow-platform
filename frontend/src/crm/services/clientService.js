import { request } from '../../shared/api/http';

const BASE = '/api/v1/clients';

export const clientService = {
  getAll: () => request('GET', BASE),
  create: (data) => request('POST', BASE, data),
};
