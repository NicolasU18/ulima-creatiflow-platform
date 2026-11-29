// Utilidades comunes de la API simulada (respuestas, errores e ids).

const TITLES = { 400: 'Bad Request', 401: 'Unauthorized', 404: 'Not Found', 409: 'Conflict' };

export const ok = (data, status = 200) => ({ status, data });

// Errores con el formato ProblemDetail (RFC 9457), igual que el GlobalExceptionHandler de Spring.
// "errors" es una propiedad extra con el mensaje de cada campo.
export const fail = (status, detail, errors) => ({
  status,
  data: { type: 'about:blank', title: TITLES[status], status, detail, ...(errors ? { errors } : {}) },
});

// Ids numéricos autoincrementales, como los genera la base de datos (Long en Java).
export function nextId(db, table) {
  db.secuencias = db.secuencias ?? {};
  const max = Math.max(0, ...db[table].map((row) => row.id));
  db.secuencias[table] = Math.max(db.secuencias[table] ?? 0, max) + 1;
  return db.secuencias[table];
}

export const clean = (value) => (typeof value === 'string' ? value.trim() : value ?? '');

export const toId = (value) => (value === undefined || value === null || String(value).trim() === '' ? '' : Number(value));
