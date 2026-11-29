// Pruebas de aceptación de proyectos: HU-09 y HU-10.
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb, loadDb } from '../mock-api/db';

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

describe('HU-10 Listar proyectos y filtrar por estado', () => {
  let token;
  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    const clientId = (await createClient(token, { nombre: 'Estudio Luna', telefono: '987 654 321' })).data.id;
    for (let i = 1; i <= 4; i += 1) {
      await call('POST', '/api/v1/projects', { nombre: `P${i}`, clienteId: clientId, fechaInicio: '2026-10-01', fechaFin: `2026-11-0${i}` }, token);
    }
  });

  // Hasta el Sprint 2 no hay pantalla para cambiar estados; se ajustan directamente en los datos de prueba.
  const setStates = async (states) => {
    const { saveDb } = await import('../mock-api/db');
    const db = loadDb();
    db.proyectos.forEach((p, i) => { p.estado = states[i] ?? p.estado; });
    saveDb(db);
  };

  it('Esc. 1: lista los 4 proyectos con nombre, cliente, estado y fecha fin', async () => {
    const res = await call('GET', '/api/v1/projects', null, token);
    expect(res.data).toHaveLength(4);
    expect(res.data[0]).toMatchObject({ nombre: 'P1', clienteNombre: 'Estudio Luna', estado: 'PENDIENTE', fechaFin: '2026-11-01' });
  });

  it('Esc. 2: filtro En curso muestra solo esos proyectos', async () => {
    await setStates(['EN_CURSO', 'PENDIENTE', 'EN_CURSO', 'PENDIENTE']);
    const res = await call('GET', '/api/v1/projects?estado=EN_CURSO', null, token);
    expect(res.data.map((p) => p.nombre)).toEqual(['P1', 'P3']);
  });

  it('Esc. 3: filtro sin resultados devuelve lista vacía', async () => {
    const res = await call('GET', '/api/v1/projects?estado=FINALIZADO', null, token);
    expect(res.data).toEqual([]);
  });

  it('Esc. 4: no muestra proyectos de otro freelancer', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    const res = await call('GET', '/api/v1/projects', null, token2);
    expect(res.data).toEqual([]);
  });

  it('Esc. 5: filtro Todos muestra los tres estados', async () => {
    await setStates(['PENDIENTE', 'EN_CURSO', 'FINALIZADO']);
    const res = await call('GET', '/api/v1/projects?estado=TODOS', null, token);
    expect(new Set(res.data.map((p) => p.estado))).toEqual(new Set(['PENDIENTE', 'EN_CURSO', 'FINALIZADO']));
  });

  it('Esc. 6: estado no previsto es rechazado (la interfaz conserva el último filtro válido)', async () => {
    const res = await call('GET', '/api/v1/projects?estado=CANCELADO', null, token);
    expect(res.status).toBe(400);
  });
});
