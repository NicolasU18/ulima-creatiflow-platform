// Persistencia de la API simulada.
// En el navegador se guarda en localStorage (los datos sobreviven a recargas);
// en las pruebas automáticas (sin navegador) se usa un objeto en memoria.
// Cuando exista el backend, este archivo deja de usarse: la persistencia real
// será la base de datos relacional (ver Figura 5.22 del informe).

const STORAGE_KEY = 'creatiflow_db';

// Si cambian la forma de los datos o los datos de demostración (seed.js), se sube la versión:
// así el navegador descarta lo guardado y vuelve a cargar los datos de demostración.
export const DB_VERSION = 5;

const emptyDb = () => ({ version: DB_VERSION, usuarios: [], clientes: [], proyectos: [], entregables: [], sesiones: [] });

let memoryDb = null;

const hasLocalStorage = () => typeof localStorage !== 'undefined';

export function loadDb() {
  if (hasLocalStorage()) {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  }
  return memoryDb ? structuredClone(memoryDb) : null;
}

export function saveDb(db) {
  if (hasLocalStorage()) localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
  else memoryDb = structuredClone(db);
}

export function resetDb() {
  if (hasLocalStorage()) localStorage.removeItem(STORAGE_KEY);
  memoryDb = null;
}

export { emptyDb };
