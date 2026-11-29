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

  const proyectos = [
    { id: 1, usuarioId: 1, clienteId: 1, nombre: 'Identidad visual', descripcion: 'Logotipo, paleta y manual de marca', fechaInicio: '2026-10-12', fechaFin: '2026-10-30', estado: 'EN_CURSO' },
    { id: 2, usuarioId: 1, clienteId: 2, nombre: 'Campaña digital', descripcion: 'Piezas para redes sociales', fechaInicio: '2026-11-01', fechaFin: '2026-11-15', estado: 'PENDIENTE' },
    { id: 3, usuarioId: 1, clienteId: 3, nombre: 'Sesión fotográfica de producto', descripcion: 'Fotos para catálogo', fechaInicio: '2026-10-20', fechaFin: '2026-11-10', estado: 'EN_CURSO' },
    { id: 4, usuarioId: 2, clienteId: 4, nombre: 'Rediseño de empaque', descripcion: '', fechaInicio: '2026-10-01', fechaFin: '2026-12-01', estado: 'PENDIENTE' },
  ];

  const entregables = [
    { id: 1, proyectoId: 1, titulo: 'Propuesta de logotipo', fechaEntrega: '2026-10-20', estado: 'PENDIENTE', fechaMarcado: null },
    { id: 2, proyectoId: 1, titulo: 'Bocetos aprobados', fechaEntrega: '2026-10-15', estado: 'PENDIENTE', fechaMarcado: null },
    { id: 3, proyectoId: 1, titulo: 'Paleta y tipografías', fechaEntrega: '2026-10-14', estado: 'ENTREGADO', fechaMarcado: '2026-10-14' },
    { id: 4, proyectoId: 3, titulo: 'Fotos editadas (20)', fechaEntrega: '2026-11-05', estado: 'PENDIENTE', fechaMarcado: null },
    { id: 5, proyectoId: 2, titulo: 'Piezas para redes', fechaEntrega: '2026-11-15', estado: 'PENDIENTE', fechaMarcado: null },
    { id: 6, proyectoId: 4, titulo: 'Mockup de empaque', fechaEntrega: '2026-10-25', estado: 'PENDIENTE', fechaMarcado: null },
  ];

  return { version: DB_VERSION, usuarios, clientes, proyectos, entregables, sesiones: [] };
}
