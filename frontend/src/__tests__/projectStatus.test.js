// Pruebas de aceptación de HU-12 Actualizar estado del proyecto (adelanto del Sprint 2).
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb, loadDb, saveDb } from '../mock-api/db';
import { nextProjectStatus, validateStatusChange } from '../projects/model/projectRules';

beforeEach(() => resetDb());

describe('HU-12 Actualizar estado del proyecto', () => {
  let token, projectId;
  const changeStatus = (estado, tk = token) => call('PATCH', `/api/v1/projects/${projectId}/status`, { estado }, tk);
  const addDeliverable = (titulo) =>
    call('POST', `/api/v1/projects/${projectId}/deliverables`, { titulo, fechaEntrega: '2026-10-20' }, token);

  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    const clientId = (await createClient(token, { nombre: 'Estudio Luna', telefono: '987 654 321' })).data.id;
    projectId = (await call('POST', '/api/v1/projects', { nombre: 'Identidad visual', clienteId: clientId, fechaInicio: '2026-10-12', fechaFin: '2026-10-30' }, token)).data.id;
  });

  it('Esc. 1: cambia de Pendiente a En curso', async () => {
    const res = await changeStatus('EN_CURSO');
    expect(res.status).toBe(200);
    expect(res.data).toMatchObject({ estado: 'EN_CURSO', clienteNombre: 'Estudio Luna' });
    const list = await call('GET', '/api/v1/projects?estado=EN_CURSO', null, token);
    expect(list.data.map((p) => p.nombre)).toEqual(['Identidad visual']);
  });

  it('Esc. 2: no finaliza si hay entregables pendientes', async () => {
    await addDeliverable('Manual de marca');
    await changeStatus('EN_CURSO');
    const res = await changeStatus('FINALIZADO');
    expect(res.status).toBe(409);
    expect(res.data.detail).toBe('No se puede finalizar: el proyecto tiene 1 entregable(s) pendiente(s).');
    expect(loadDb().proyectos[0].estado).toBe('EN_CURSO');
  });

  it('Esc. 3: finaliza cuando todos los entregables están entregados', async () => {
    await addDeliverable('Manual de marca');
    await changeStatus('EN_CURSO');
    // "Marcar entregado" es HU-16 (Sprint 2); aquí se simula en los datos de prueba.
    const db = loadDb();
    db.entregables[0].estado = 'ENTREGADO';
    saveDb(db);
    const res = await changeStatus('FINALIZADO');
    expect(res.status).toBe(200);
    expect(res.data.estado).toBe('FINALIZADO');
  });

  it('Esc. 4: estado ajeno al catálogo es rechazado y se conserva el anterior', async () => {
    const res = await changeStatus('CANCELADO');
    expect(res.status).toBe(400);
    expect(res.data.errors.estado).toBe('El estado debe ser Pendiente, En curso o Finalizado.');
    expect(loadDb().proyectos[0].estado).toBe('PENDIENTE');
  });

  it('Solo avanza un paso: no salta de Pendiente a Finalizado ni retrocede', async () => {
    expect((await changeStatus('FINALIZADO')).data.detail).toBe('No se puede pasar de Pendiente a Finalizado.');
    await changeStatus('EN_CURSO');
    expect((await changeStatus('PENDIENTE')).status).toBe(409);
    expect(nextProjectStatus('FINALIZADO')).toBeNull();
    expect(validateStatusChange('PENDIENTE', 'EN_CURSO', 0)).toBeNull();
  });

  it('Aislamiento: otro freelancer no puede cambiar el estado', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    expect((await changeStatus('EN_CURSO', token2)).status).toBe(404);
    expect(loadDb().proyectos[0].estado).toBe('PENDIENTE');
  });
});
