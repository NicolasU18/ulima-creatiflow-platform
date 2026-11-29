import { request } from '../../shared/api/http';

const BASE = '/api/v1/projects';

export const projectService = {
  getAll: () => request('GET', BASE),
  create: (data) => request('POST', BASE, data),
};
