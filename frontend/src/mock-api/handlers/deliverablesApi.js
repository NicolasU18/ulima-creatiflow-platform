// API simulada de entregables: HU-15 Registrar entregable y HU-17 Consultar entregables pendientes.
import { saveDb } from '../db';
import { ok, fail, nextId, clean } from '../support';
import { hasErrors } from '../../shared/utils/validation';
import { validateDeliverable, DeliverableStatus } from '../../projects/model/deliverableRules';
import { findOwnProject } from './projectsApi';

function getProjectDeliverables({ db, params, user }) {
  const project = findOwnProject(db, params.projectId, user);
  if (!project) return fail(404, 'Proyecto no encontrado.');
  const result = db.entregables
    .filter((e) => e.proyectoId === project.id)
    .sort((a, b) => a.fechaEntrega.localeCompare(b.fechaEntrega));
  return ok(result);
}

function createDeliverable({ db, body, params, user }) {
  const project = findOwnProject(db, params.projectId, user);
  if (!project) return fail(404, 'Proyecto no encontrado.');
  const data = { titulo: clean(body.titulo), fechaEntrega: clean(body.fechaEntrega) };
  const errors = validateDeliverable(data, project);
  if (hasErrors(errors)) return fail(400, 'Revisa los datos del entregable.', errors);
  const deliverable = {
    id: nextId(db, 'entregables'), proyectoId: project.id, ...data, estado: DeliverableStatus.PENDIENTE, fechaMarcado: null,
  };
  db.entregables.push(deliverable);
  saveDb(db);
  return ok(deliverable, 201);
}

function getPendingDeliverables({ db, user }) {
  const ownProjects = db.proyectos.filter((p) => p.usuarioId === user.id);
  const result = db.entregables
    .filter((e) => e.estado === DeliverableStatus.PENDIENTE)
    .map((e) => ({ e, p: ownProjects.find((p) => p.id === e.proyectoId) }))
    .filter(({ p }) => p) // solo entregables de proyectos propios
    .sort((a, b) => a.e.fechaEntrega.localeCompare(b.e.fechaEntrega))
    .map(({ e, p }) => ({
      ...e,
      proyectoNombre: p.nombre,
      clienteNombre: db.clientes.find((c) => c.id === p.clienteId)?.nombre ?? '',
    }));
  return ok(result);
}

export const deliverablesRoutes = [
  { method: 'GET', path: '/api/v1/projects/:projectId/deliverables', handler: getProjectDeliverables },
  { method: 'POST', path: '/api/v1/projects/:projectId/deliverables', handler: createDeliverable },
  { method: 'GET', path: '/api/v1/deliverables/pending', handler: getPendingDeliverables },
];
