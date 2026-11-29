// API simulada del contexto CRM: HU-05 Registrar cliente y HU-06 Consultar y buscar clientes.
import { saveDb } from '../db';
import { ok, fail, nextId, clean } from '../support';
import { hasErrors, normalizeText } from '../../shared/utils/validation';
import { validateClient } from '../../crm/model/clientRules';

const withoutOwner = ({ usuarioId, ...client }) => client;

function getAllClients({ db, query, user }) {
  const q = normalizeText(query.q);
  const result = db.clientes
    .filter((c) => c.usuarioId === user.id) // solo la cartera del freelancer autenticado
    .filter((c) => !q || normalizeText(c.nombre).includes(q) || normalizeText(c.empresa).includes(q))
    .sort((a, b) => a.nombre.localeCompare(b.nombre, 'es', { sensitivity: 'base' }));
  return ok(result.map(withoutOwner));
}

function createClient({ db, body, user }) {
  const data = {
    nombre: clean(body.nombre), empresa: clean(body.empresa), correo: clean(body.correo).toLowerCase(),
    telefono: clean(body.telefono), notas: clean(body.notas),
  };
  const errors = validateClient(data);
  if (hasErrors(errors)) return fail(400, 'Revisa los datos del cliente.', errors);
  // El correo no se puede repetir dentro de la cartera del MISMO freelancer (HU-05 esc. 4 y 6).
  if (data.correo && db.clientes.some((c) => c.usuarioId === user.id && c.correo === data.correo)) {
    return fail(409, 'Ya tienes un cliente registrado con ese correo.', { correo: 'Ya tienes un cliente registrado con ese correo.' });
  }
  const client = { id: nextId(db, 'clientes'), usuarioId: user.id, ...data };
  db.clientes.push(client);
  saveDb(db);
  return ok(withoutOwner(client), 201);
}

export const crmRoutes = [
  { method: 'GET', path: '/api/v1/clients', handler: getAllClients },
  { method: 'POST', path: '/api/v1/clients', handler: createClient },
];
