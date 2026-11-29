// Pruebas de aceptación de proyectos: HU-09 y HU-10.
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb } from '../mock-api/db';

beforeEach(() => resetDb());

describe('HU-09 Crear proyecto', () => {
  let token, clientId;
  const base = { nombre: 'Identidad visual', fechaInicio: '2026-10-12', fechaFin: '2026-10-30' };
  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    clientId = (await createClient(token, { nombre: 'Estudio Luna', correo: 'contacto@estudioluna.pe' })).data.id;
  });

  it('Esc. 1: crea el proyecto con estado Pendiente', async () => {
    const res = await call('POST', '/api/v1/projects', { ...base, clienteId: clientId }, token);
    expect(res.status).toBe(201);
    expect(res.data.estado).toBe('PENDIENTE');
    expect(res.data.clienteNombre).toBe('Estudio Luna');
  });

  it('Esc. 2: sin cliente no se guarda', async () => {
    const res = await call('POST', '/api/v1/projects', { ...base, clienteId: '' }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.clienteId).toBe('El cliente es obligatorio.');
  });

  it('Esc. 3: fecha de fin anterior a la de inicio no se guarda', async () => {
    const res = await call('POST', '/api/v1/projects', { ...base, clienteId: clientId, fechaFin: '2026-10-01' }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.fechaFin).toBe('La fecha de fin no puede ser anterior a la de inicio.');
  });

  it('Esc. 4: sin nombre no se guarda', async () => {
    const res = await call('POST', '/api/v1/projects', { ...base, nombre: '', clienteId: clientId }, token);
    expect(res.status).toBe(400);
    expect(res.data.errors.nombre).toBe('El nombre es obligatorio.');
  });

  it('Esc. 5: cliente de otro freelancer es rechazado sin exponer datos', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    const res = await call('POST', '/api/v1/projects', { ...base, clienteId: clientId }, token2);
    expect(res.status).toBe(404);
    expect(JSON.stringify(res.data)).not.toContain('Estudio Luna');
  });

  it('Esc. 6: fecha de inicio y fin iguales se permite', async () => {
    const res = await call('POST', '/api/v1/projects', { ...base, clienteId: clientId, fechaInicio: '2026-10-30', fechaFin: '2026-10-30' }, token);
    expect(res.status).toBe(201);
  });
});
