// API simulada del contexto IAM: HU-01 Registrar usuario y HU-02 Iniciar sesión.
import { saveDb } from '../db';
import { hashPassword, randomToken, randomSalt } from '../security';
import { ok, fail, nextId, clean } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateSignUp, validateSignIn } from '../../iam/model/userRules';

const SESSION_HOURS = 8;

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

async function signIn({ db, body }) {
  const data = { correo: clean(body.correo).toLowerCase(), password: body.password ?? '' };
  const errors = validateSignIn(data);
  if (hasErrors(errors)) return fail(400, 'Revisa los datos del formulario.', errors);
  const user = db.usuarios.find((u) => u.correo === data.correo);
  // Mismo mensaje para correo inexistente y contraseña errada (HU-02 esc. 2 y 4).
  const generic = 'El correo o la contraseña son incorrectos.';
  if (!user) return fail(401, generic);
  if ((await hashPassword(data.password, user.salt)) !== user.passwordHash) return fail(401, generic);

  const token = randomToken();
  db.sesiones = db.sesiones.filter((s) => s.expiraEn > Date.now());
  db.sesiones.push({ token, usuarioId: user.id, expiraEn: Date.now() + SESSION_HOURS * 3600 * 1000 });
  saveDb(db);
  return ok({ token, user: publicUser(user) });
}

function signOut({ db, token }) {
  db.sesiones = db.sesiones.filter((s) => s.token !== token);
  saveDb(db);
  return ok(null, 204);
}

export const iamRoutes = [
  { method: 'POST', path: '/api/v1/authentication/sign-up', handler: signUp, public: true },
  { method: 'POST', path: '/api/v1/authentication/sign-in', handler: signIn, public: true },
  { method: 'POST', path: '/api/v1/authentication/sign-out', handler: signOut },
  { method: 'GET', path: '/api/v1/users/me', handler: ({ user }) => ok(publicUser(user)) },
];
