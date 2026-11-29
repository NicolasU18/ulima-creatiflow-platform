// Pruebas de aceptación de entregables: HU-15 y HU-17.
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb } from '../mock-api/db';

beforeEach(() => resetDb());

describe('HU-15 Registrar entregable', () => {
  let token, projectId;
  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    const clientId = (await createClient(token, { nombre: 'Estudio Luna', telefono: '987 654 321' })).data.id;
    projectId = (await call('POST', '/api/v1/projects', { nombre: 'Identidad visual', clienteId: clientId, fechaInicio: '2026-10-12', fechaFin: '2026-10-30' }, token)).data.id;
  });

  it('Esc. 1: registra el entregable como Pendiente', async () => {
    const res = await call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo: 'Manual de marca', fechaEntrega: '2026-10-30' }, token);
    expect(res.status).toBe(201);
    expect(res.data.estado).toBe('PENDIENTE');
    const list = await call('GET', `/api/v1/projects/${projectId}/deliverables`, null, token);
    expect(list.data.map((e) => e.titulo)).toEqual(['Manual de marca']);
  });

  it('Esc. 2: sin fecha no se guarda', async () => {
    const res = await call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo: 'Manual de marca' }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.fechaEntrega).toBe('La fecha de entrega es obligatoria.');
  });

  it('Esc. 3: fecha anterior al inicio del proyecto no se guarda', async () => {
    const res = await call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo: 'Manual de marca', fechaEntrega: '2026-10-01' }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.fechaEntrega).toBe('La fecha no puede ser anterior al inicio del proyecto.');
  });

  it('Esc. 4: sin título no se guarda', async () => {
    const res = await call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo: '', fechaEntrega: '2026-10-30' }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.titulo).toBe('El título es obligatorio.');
  });

  it('Aislamiento: otro freelancer no puede registrar entregables en este proyecto', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    const res = await call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo: 'X', fechaEntrega: '2026-10-30' }, token2);
    expect(res.status).toBe(404);
  });
});
