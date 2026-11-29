import { request } from '../../shared/api/http';

export const deliverableService = {
  getByProject: (projectId) => request('GET', `/api/v1/projects/${encodeURIComponent(projectId)}/deliverables`),
  create: (projectId, data) => request('POST', `/api/v1/projects/${encodeURIComponent(projectId)}/deliverables`, data),
  getPending: () => request('GET', '/api/v1/deliverables/pending'),
};
