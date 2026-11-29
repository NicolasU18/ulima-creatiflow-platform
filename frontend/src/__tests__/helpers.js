// Utilidades comunes de las pruebas de aceptación.
// Cada archivo *.test.js corresponde a un contexto y cada prueba a un escenario Gherkin del informe (Tabla 3.2.2).
import { handleRequest, disableSeed } from '../mock-api/mockServer';

disableSeed();

export const call = (method, path, body, token) => handleRequest({ method, path, body, token });

export async function registerAndLogin(nombre, correo, password = 'Clave2026') {
  await call('POST', '/api/v1/authentication/sign-up', { nombre, correo, password });
  const res = await call('POST', '/api/v1/authentication/sign-in', { correo, password });
  return res.data.token;
}

export const createClient = (token, data) => call('POST', '/api/v1/clients', data, token);
