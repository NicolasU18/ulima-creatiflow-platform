// API simulada del contexto IAM: HU-01 Registrar usuario. HU-02 se agrega después.
import { saveDb } from '../db';
import { hashPassword, randomSalt } from '../security';
import { ok, fail, nextId, clean } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateSignUp } from '../../iam/model/userRules';

// Nunca se devuelve la contraseña ni su hash (HU-01 esc. 6).
const publicUser = ({ id, nombre, correo, especialidad, telefono }) => ({ id, nombre, correo, especialidad, telefono });

async function signUp({ db, body }) {
  const data = { nombre: clean(body.nombre), correo: clean(body.correo).toLowerCase(), password: body.password ?? '' };
  const errors = validateSignUp(data);
  if (hasErrors(errors)) return fail(400, 'Revisa los datos del formulario.', errors);
  if (db.usuarios.some((u) => u.correo === data.correo)) {
    return fail(409, 'El correo ya está registrado.', { correo: 'El correo ya está registrado.' });
  }
  const salt = randomSalt();
  const user = {
    id: nextId(db, 'usuarios'), nombre: data.nombre, correo: data.correo, salt,
    passwordHash: await hashPassword(data.password, salt), especialidad: '', telefono: '',
  };
  db.usuarios.push(user);
  saveDb(db);
  return ok(publicUser(user), 201);
}

export const iamRoutes = [
  { method: 'POST', path: '/api/v1/authentication/sign-up', handler: signUp, public: true },
];
