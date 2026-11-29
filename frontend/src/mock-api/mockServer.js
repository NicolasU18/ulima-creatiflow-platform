// API simulada de CreatiFlow (Sprint 01).
// Imita los endpoints REST que expondrá el backend real (Spring Boot, prefijo /api/v1), con las mismas reglas:
//   - valida los datos (no confía en el formulario),
//   - exige un token de sesión en las rutas privadas (HU-02 esc. 3),
//   - filtra SIEMPRE por el freelancer autenticado (aislamiento de datos, DoD),
//   - nunca devuelve la contraseña ni su hash (HU-01 esc. 6).
// Las rutas de cada contexto están en handlers/ y se registran en routes.js.
// Cuando exista el backend, basta con definir VITE_API_URL y esta carpeta deja de usarse.

import { loadDb, saveDb, emptyDb, DB_VERSION } from './db';
import { buildSeed } from './seed';
import { fail } from './support';
import { routes } from './routes';

let seedEnabled = true;

export function disableSeed() { seedEnabled = false; }

async function getDb() {
  let db = loadDb();
  if (!db || db.version !== DB_VERSION) {
    db = seedEnabled ? await buildSeed() : emptyDb();
    saveDb(db);
  }
  return db;
}

function authenticate(db, token) {
  if (!token) return null;
  const session = db.sesiones.find((s) => s.token === token);
  if (!session || session.expiraEn < Date.now()) return null;
  return db.usuarios.find((u) => u.id === session.usuarioId) ?? null;
}

function matchRoute(method, pathname) {
  for (const route of routes) {
    if (route.method !== method) continue;
    const routeParts = route.path.split('/');
    const urlParts = pathname.split('/');
    if (routeParts.length !== urlParts.length) continue;
    const params = {};
    const matches = routeParts.every((part, i) => {
      if (part.startsWith(':')) { params[part.slice(1)] = decodeURIComponent(urlParts[i]); return true; }
      return part === urlParts[i];
    });
    if (matches) return { route, params };
  }
  return null;
}

export async function handleRequest({ method, path, body = {}, token = null }) {
  const [pathname, queryString = ''] = path.split('?');
  const query = Object.fromEntries(new URLSearchParams(queryString));
  const found = matchRoute(method, pathname);
  if (!found) return fail(404, 'Recurso no encontrado.');

  const db = await getDb();
  let user = null;
  if (!found.route.public) {
    user = authenticate(db, token);
    if (!user) return fail(401, 'Debes iniciar sesión para continuar.');
  }
  return found.route.handler({ db, body: body ?? {}, params: found.params, query, token, user });
}
