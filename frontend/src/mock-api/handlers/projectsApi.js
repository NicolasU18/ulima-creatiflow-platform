// API simulada de proyectos: HU-09 Crear proyecto, HU-10 Listar proyectos y filtrar por estado
// y HU-12 Actualizar estado del proyecto (adelanto del Sprint 2).
import { saveDb } from '../db';
import { ok, fail, nextId, clean, toId } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateProject, validateStatusChange, ProjectStatus, PROJECT_FILTERS } from '../../projects/model/projectRules';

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

function updateProjectStatus({ db, body, params, user }) {
  const project = findOwnProject(db, params.projectId, user);
  if (!project) return fail(404, 'Proyecto no encontrado.');
  const estado = clean(body.estado);
  if (!Object.values(ProjectStatus).includes(estado)) {
    // Estado ajeno al catálogo: se rechaza y se conserva el anterior (HU-12 esc. 4).
    const message = validateStatusChange(project.estado, estado, 0);
    return fail(400, message, { estado: message });
  }
  const pending = db.entregables.filter((e) => e.proyectoId === project.id && e.estado === 'PENDIENTE').length;
  const error = validateStatusChange(project.estado, estado, pending);
  if (error) return fail(409, error); // transición no permitida o entregables pendientes (HU-12 esc. 2)
  project.estado = estado;
  saveDb(db);
  return ok(toResource(db, project));
}

export const projectsRoutes = [
  { method: 'GET', path: '/api/v1/projects', handler: getAllProjects },
  { method: 'POST', path: '/api/v1/projects', handler: createProject },
  { method: 'GET', path: '/api/v1/projects/:projectId', handler: getProjectById },
  { method: 'PATCH', path: '/api/v1/projects/:projectId/status', handler: updateProjectStatus },
];
