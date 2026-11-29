// Datos de demostración. Se cargan solo la primera vez que se abre la aplicación
// (cuando no hay datos guardados). Hay dos freelancers para poder demostrar
// el aislamiento de información entre cuentas.
//   demo@creatiflow.pe  / Clave2026
//   otro@creatiflow.pe  / Clave2026
import { hashPassword, randomSalt } from './security';
import { DB_VERSION } from './db';

export async function buildSeed() {
  const makeUser = async (id, nombre, correo) => {
    const salt = randomSalt();
    return { id, nombre, correo, salt, passwordHash: await hashPassword('Clave2026', salt), especialidad: '', telefono: '' };
  };

  const usuarios = [
    await makeUser(1, 'Ana Torres', 'demo@creatiflow.pe'),
    await makeUser(2, 'Luis Ramos', 'otro@creatiflow.pe'),
  ];

  const clientes = [];

  const proyectos = [];

  const entregables = [];

  return { version: DB_VERSION, usuarios, clientes, proyectos, entregables, sesiones: [] };
}
