// Pruebas de aceptación del contexto CRM: HU-05 y HU-06.
import { beforeEach, describe, expect, it } from 'vitest';
import { call, registerAndLogin, createClient } from './helpers';
import { resetDb } from '../mock-api/db';

beforeEach(() => resetDb());

describe('HU-05 Registrar cliente', () => {
  let token;
  beforeEach(async () => { token = await registerAndLogin('Ana', 'ana@correo.com'); });

  it('Sin sesión no se puede consultar la cartera (HU-02 esc. 3)', async () => {
    expect((await call('GET', '/api/v1/clients')).status).toBe(401);
  });

  it('Esc. 1: registro exitoso lo incluye en la lista', async () => {
    const res = await createClient(token, { nombre: 'Estudio Luna', correo: 'contacto@estudioluna.pe' });
    expect(res.status).toBe(201);
    const list = await call('GET', '/api/v1/clients', null, token);
    expect(list.data.map((c) => c.nombre)).toContain('Estudio Luna');
  });

  it('Esc. 2: cliente sin nombre no se guarda', async () => {
    const res = await createClient(token, { nombre: ' ', correo: 'a@b.pe' });
    expect(res.status).toBe(400);
    expect(res.data.errors.nombre).toBe('El nombre es obligatorio.');
  });

  it('Esc. 3: cliente sin correo ni teléfono no se guarda', async () => {
    const res = await createClient(token, { nombre: 'Estudio Luna' });
    expect(res.status).toBe(400);
    expect(res.data.errors.contacto).toMatch(/al menos un medio de contacto/);
  });

  it('Esc. 4: correo duplicado en la misma cartera es rechazado', async () => {
    await createClient(token, { nombre: 'Estudio Luna', correo: 'contacto@estudioluna.pe' });
    const res = await createClient(token, { nombre: 'Otro', correo: 'contacto@estudioluna.pe' });
    expect(res.status).toBe(409);
  });

  it('Esc. 5: se registra sin empresa ni notas', async () => {
    const res = await createClient(token, { nombre: 'Café Andino', telefono: '986 123 456' });
    expect(res.status).toBe(201);
  });

  it('Esc. 6: mismo correo en carteras de usuarios distintos sí se permite', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    expect((await createClient(token, { nombre: 'Estudio Luna', correo: 'contacto@estudioluna.pe' })).status).toBe(201);
    expect((await createClient(token2, { nombre: 'Estudio Luna', correo: 'contacto@estudioluna.pe' })).status).toBe(201);
  });
});

describe('HU-06 Consultar y buscar clientes', () => {
  let token;
  beforeEach(async () => {
    token = await registerAndLogin('Ana', 'ana@correo.com');
    for (const [nombre, empresa] of [['Zeta Films', ''], ['Café Andino', 'Café Andino'], ['Estudio Luna', 'Estudio Luna SAC'], ['Boris', 'Mar Azul'], ['Ana Diseño', '']]) {
      await createClient(token, { nombre, empresa, telefono: '999 888 777' });
    }
  });

  it('Esc. 1: muestra los 5 clientes en orden alfabético', async () => {
    const res = await call('GET', '/api/v1/clients', null, token);
    expect(res.data.map((c) => c.nombre)).toEqual(['Ana Diseño', 'Boris', 'Café Andino', 'Estudio Luna', 'Zeta Films']);
  });

  it('Esc. 2: la búsqueda "andino" muestra solo coincidencias', async () => {
    const res = await call('GET', '/api/v1/clients?q=andino', null, token);
    expect(res.data.map((c) => c.nombre)).toEqual(['Café Andino']);
  });

  it('Esc. 3: búsqueda sin coincidencias devuelve lista vacía', async () => {
    const res = await call('GET', '/api/v1/clients?q=xyz', null, token);
    expect(res.data).toEqual([]);
  });

  it('Esc. 4: busca por empresa sin distinguir mayúsculas', async () => {
    const res = await call('GET', '/api/v1/clients?q=LUNA', null, token);
    expect(res.data.map((c) => c.empresa)).toEqual(['Estudio Luna SAC']);
  });

  it('Esc. 5: no muestra clientes de otro freelancer', async () => {
    const token2 = await registerAndLogin('Luis', 'luis@correo.com');
    await createClient(token2, { nombre: 'Cliente de Luis', telefono: '911 222 333' });
    const res = await call('GET', '/api/v1/clients', null, token);
    expect(res.data.map((c) => c.nombre)).not.toContain('Cliente de Luis');
  });
});
