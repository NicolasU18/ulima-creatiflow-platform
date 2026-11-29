// Pruebas de aceptación de entregables: HU-15 y HU-17.
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb, loadDb } from '../mock-api/db';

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

describe('HU-17 Consultar entregables pendientes', () => {
  let token, projectId;
  const addDeliverable = (titulo, fechaEntrega, tk = token, pid = projectId) =>
    call('POST', `/api/v1/projects/${pid}/deliverables`, { titulo, fechaEntrega }, tk);

  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    const clientId = (await createClient(token, { nombre: 'Estudio Luna', telefono: '987 654 321' })).data.id;
    projectId = (await call('POST', '/api/v1/projects', { nombre: 'Identidad visual', clienteId: clientId, fechaInicio: '2026-10-01', fechaFin: '2026-11-30' }, token)).data.id;
  });

  it('Esc. 1: muestra pendientes ordenados por fecha con proyecto y cliente', async () => {
    await addDeliverable('A', '2026-10-20');
    await addDeliverable('B', '2026-11-05');
    await addDeliverable('C', '2026-10-15');
    const res = await call('GET', '/api/v1/deliverables/pending', null, token);
    expect(res.data.map((e) => e.fechaEntrega)).toEqual(['2026-10-15', '2026-10-20', '2026-11-05']);
    expect(res.data[0]).toMatchObject({ titulo: 'C', proyectoNombre: 'Identidad visual', clienteNombre: 'Estudio Luna' });
  });

  it('Esc. 2: sin entregables pendientes devuelve lista vacía', async () => {
    const res = await call('GET', '/api/v1/deliverables/pending', null, token);
    expect(res.data).toEqual([]);
  });

  it('Esc. 3: no muestra pendientes de otro freelancer', async () => {
    await addDeliverable('Mío', '2026-10-20');
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    const res = await call('GET', '/api/v1/deliverables/pending', null, token2);
    expect(res.data).toEqual([]);
  });

  it('Esc. 4: excluye los entregables con estado Entregado', async () => {
    await addDeliverable('Pendiente', '2026-10-20');
    await addDeliverable('Ya entregado', '2026-10-21');
    // "Marcar entregado" es del Sprint 2 (HU-16); aquí se simula en los datos de prueba.
    const { saveDb } = await import('../mock-api/db');
    const db = loadDb();
    db.entregables.find((e) => e.titulo === 'Ya entregado').estado = 'ENTREGADO';
    saveDb(db);
    const res = await call('GET', '/api/v1/deliverables/pending', null, token);
    expect(res.data.map((e) => e.titulo)).toEqual(['Pendiente']);
  });
});
