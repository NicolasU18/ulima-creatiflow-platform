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

  const clientes = [
    { id: 1, usuarioId: 1, nombre: 'Estudio Luna', empresa: 'Estudio Luna SAC', correo: 'contacto@estudioluna.pe', telefono: '987 654 321', notas: 'Preferencia de contacto por correo' },
    { id: 2, usuarioId: 1, nombre: 'Café Andino', empresa: 'Café Andino', correo: 'hola@cafe.pe', telefono: '986 123 456', notas: '' },
    { id: 3, usuarioId: 1, nombre: 'Taller Quipu', empresa: 'Quipu Textiles EIRL', correo: '', telefono: '945 111 222', notas: '' },
    { id: 4, usuarioId: 2, nombre: 'Panadería Sol', empresa: 'Sol del Norte SAC', correo: 'ventas@sol.pe', telefono: '', notas: '' },
  ];

  const proyectos = [];

  const entregables = [];

  return { version: DB_VERSION, usuarios, clientes, proyectos, entregables, sesiones: [] };
}
