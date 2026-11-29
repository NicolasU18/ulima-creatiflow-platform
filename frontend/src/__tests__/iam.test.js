// Pruebas de aceptación del contexto IAM: HU-01 (HU-02 se agrega después).
import { beforeEach, describe, expect, it } from 'vitest';
import { call } from './helpers';
import { resetDb, loadDb } from '../mock-api/db';

beforeEach(() => resetDb());

describe('HU-01 Registrar usuario', () => {
  it('Esc. 1: registro exitoso crea la cuenta y solicita iniciar sesión', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana Torres', correo: 'ana@correo.com', password: 'Clave2026' });
    expect(res.status).toBe(201);
    expect(res.data).toMatchObject({ id: 1, nombre: 'Ana Torres', correo: 'ana@correo.com' });
    expect(loadDb().usuarios).toHaveLength(1);
  });

  it('Esc. 2: correo ya registrado no crea la cuenta', async () => {
    await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana@correo.com', password: 'Clave2026' });
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Otra', correo: 'ANA@correo.com', password: 'Clave2026' });
    expect(res.status).toBe(409);
    expect(res.data.detail).toBe('El correo ya está registrado.');
    expect(loadDb().usuarios).toHaveLength(1);
  });

  it('Esc. 3: contraseña de 6 caracteres es rechazada', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana@correo.com', password: 'Clave1' });
    expect(res.status).toBe(400);
    expect(res.data.errors.password).toBe('La contraseña debe tener al menos 8 caracteres.');
  });

  it('Esc. 4: correo con formato inválido es rechazado', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana-sin-arroba', password: 'Clave2026' });
    expect(res.status).toBe(400);
    expect(res.data.errors.correo).toBe('El correo no tiene un formato válido.');
  });

  it('Esc. 5: contraseña sin números es rechazada', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana@correo.com', password: 'SoloLetras' });
    expect(res.status).toBe(400);
    expect(res.data.errors.password).toBe('La contraseña debe incluir números.');
  });

  it('Esc. 6: la contraseña no se guarda ni se devuelve en texto legible', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana@correo.com', password: 'Clave2026' });
    const stored = loadDb().usuarios[0];
    expect(JSON.stringify(stored)).not.toContain('Clave2026');
    expect(JSON.stringify(res.data)).not.toMatch(/Clave2026|passwordHash|salt/);
    // La parte de "iniciar sesión" de este escenario se prueba al agregar HU-02.
  });

  it('Esc. 7: contraseña de solo números es rechazada', async () => {
    const res = await call('POST', '/api/v1/authentication/sign-up', { nombre: 'Ana', correo: 'ana@correo.com', password: '12345678' });
    expect(res.status).toBe(400);
    expect(res.data.errors.password).toBe('La contraseña debe incluir letras.');
  });
});
