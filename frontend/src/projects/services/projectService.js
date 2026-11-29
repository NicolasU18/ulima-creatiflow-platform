import { request } from '../../shared/api/http';

const BASE = '/api/v1/projects';

export const projectService = {
  // estado: TODOS | PENDIENTE | EN_CURSO | FINALIZADO
  getAll: (estado = 'TODOS') => request('GET', `${BASE}?estado=${encodeURIComponent(estado)}`),
  getById: (projectId) => request('GET', `${BASE}/${encodeURIComponent(projectId)}`),
  create: (data) => request('POST', BASE, data),
  // HU-12 (adelanto del Sprint 2)
  updateStatus: (projectId, estado) => request('PATCH', `${BASE}/${encodeURIComponent(projectId)}/status`, { estado }),
};
