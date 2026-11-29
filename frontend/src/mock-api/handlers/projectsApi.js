// API simulada de proyectos: HU-09 Crear proyecto y HU-10 Listar proyectos y filtrar por estado.
import { saveDb } from '../db';
import { ok, fail, nextId, clean, toId } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateProject, ProjectStatus, PROJECT_FILTERS } from '../../projects/model/projectRules';

const toResource = (db, { usuarioId, ...project }) => ({
  ...project,
  clienteNombre: db.clientes.find((c) => c.id === project.clienteId)?.nombre ?? '',
});

// Busca un proyecto SOLO entre los del freelancer autenticado. También lo usan los entregables.
export function findOwnProject(db, projectId, user) {
  return db.proyectos.find((p) => p.id === Number(projectId) && p.usuarioId === user.id);
}

function getAllProjects({ db, query, user }) {
  const estado = query.estado || 'TODOS';
  if (!PROJECT_FILTERS.includes(estado)) return fail(400, 'El estado indicado no es válido.');
  const result = db.proyectos
    .filter((p) => p.usuarioId === user.id)
    .filter((p) => estado === 'TODOS' || p.estado === estado)
    .sort((a, b) => a.fechaFin.localeCompare(b.fechaFin))
    .map((p) => toResource(db, p));
  return ok(result);
}

function createProject({ db, body, user }) {
  const data = {
    nombre: clean(body.nombre), clienteId: toId(body.clienteId), descripcion: clean(body.descripcion),
    fechaInicio: clean(body.fechaInicio), fechaFin: clean(body.fechaFin),
  };
  const errors = validateProject(data);
  if (hasErrors(errors)) return fail(400, 'Revisa los datos del proyecto.', errors);
  // El cliente debe pertenecer al freelancer; si no, no se revela nada del cliente ajeno (HU-09 esc. 5).
  const client = db.clientes.find((c) => c.id === data.clienteId && c.usuarioId === user.id);
  if (!client) {
    return fail(404, 'El cliente seleccionado no existe en tu cartera.', { clienteId: 'El cliente seleccionado no existe en tu cartera.' });
  }
  const project = { id: nextId(db, 'proyectos'), usuarioId: user.id, ...data, estado: ProjectStatus.PENDIENTE };
  db.proyectos.push(project);
  saveDb(db);
  return ok(toResource(db, project), 201);
}

function getProjectById({ db, params, user }) {
  const project = findOwnProject(db, params.projectId, user);
  if (!project) return fail(404, 'Proyecto no encontrado.');
  return ok(toResource(db, project));
}

export const projectsRoutes = [
  { method: 'GET', path: '/api/v1/projects', handler: getAllProjects },
  { method: 'POST', path: '/api/v1/projects', handler: createProject },
  { method: 'GET', path: '/api/v1/projects/:projectId', handler: getProjectById },
];
