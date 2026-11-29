// Datos de demostración. Se cargan solo la primera vez que se abre la aplicación
// (cuando no hay datos guardados). Hay dos freelancers para poder demostrar
// el aislamiento de información entre cuentas.
//   demo@creatiflow.pe  / Clave2026
//   otro@creatiflow.pe  / Clave2026
import { DB_VERSION } from './db';

// Los datos de demostración se agregan junto con cada módulo.
export async function buildSeed() {
  const usuarios = [];

  const clientes = [];

  const proyectos = [];

  const entregables = [];

  return { version: DB_VERSION, usuarios, clientes, proyectos, entregables, sesiones: [] };
}
