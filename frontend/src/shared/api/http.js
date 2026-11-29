// Cliente HTTP único de la aplicación.
// - Si VITE_API_URL está definida (archivo .env), las peticiones van al backend real con fetch
//   (por ejemplo http://localhost:8080, el puerto por defecto de Spring Boot).
// - Si no, se atienden con la API simulada (src/mock-api).
// Las pantallas nunca llaman a esto directamente: usan los servicios de cada contexto.

import { handleRequest } from '../../mock-api/mockServer';

const API_URL = import.meta.env.VITE_API_URL;
const TOKEN_KEY = 'creatiflow_token';

// El token se guarda en sessionStorage: se borra al cerrar el navegador.
export const tokenStore = {
  get: () => sessionStorage.getItem(TOKEN_KEY),
  set: (token) => sessionStorage.setItem(TOKEN_KEY, token),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

// Los errores siguen el formato ProblemDetail (RFC 9457) que usa Spring Boot:
// { "type", "title", "status", "detail", "errors": { campo: mensaje } }
export class ApiError extends Error {
  constructor(status, detail, errors) {
    super(detail);
    this.status = status;
    this.errors = errors;
  }
}

async function send(method, path, body, token) {
  if (!API_URL) return handleRequest({ method, path, body, token });
  const response = await fetch(`${API_URL}${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = await response.json().catch(() => ({}));
  return { status: response.status, data };
}

export async function request(method, path, body) {
  const token = tokenStore.get();
  const { status, data } = await send(method, path, body, token);
  if (status >= 400) {
    // Sesión vencida o inválida: se avisa a la app para que vuelva al login.
    if (status === 401 && token) {
      tokenStore.clear();
      window.dispatchEvent(new Event('auth:expired'));
    }
    throw new ApiError(status, data?.detail || 'Ocurrió un error inesperado.', data?.errors);
  }
  return data;
}
