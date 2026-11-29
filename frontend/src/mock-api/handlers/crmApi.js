// API simulada del contexto CRM: HU-05 Registrar cliente. La búsqueda y el orden (HU-06) se agregan después.
import { saveDb } from '../db';
import { ok, fail, nextId, clean } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateClient } from '../../crm/model/clientRules';

const withoutOwner = ({ usuarioId, ...client }) => client;

function getAllClients({ db, user }) {
  // Solo la cartera del freelancer autenticado.
  return ok(db.clientes.filter((c) => c.usuarioId === user.id).map(withoutOwner));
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
