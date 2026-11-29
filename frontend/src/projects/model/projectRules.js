// Reglas de proyectos: HU-09 Crear proyecto, HU-10 Listar y filtrar por estado
// y HU-12 Actualizar estado del proyecto (adelanto del Sprint 2).
// Los estados viajan en la API como constantes (igual que un enum de Java: PENDIENTE, EN_CURSO...)
// y la interfaz muestra su etiqueta legible.
import { isBlank } from '../../shared/utils/validation';

export const ProjectStatus = Object.freeze({ PENDIENTE: 'PENDIENTE', EN_CURSO: 'EN_CURSO', FINALIZADO: 'FINALIZADO' });

export const PROJECT_FILTERS = ['TODOS', ...Object.values(ProjectStatus)];

const LABELS = Object.freeze({ TODOS: 'Todos', PENDIENTE: 'Pendiente', EN_CURSO: 'En curso', FINALIZADO: 'Finalizado' });

export const projectStatusLabel = (status) => LABELS[status] ?? status;

// Las fechas llegan como texto 'AAAA-MM-DD' (formato de <input type="date"> y de LocalDate en Java).
export function validateProject({ nombre, clienteId, fechaInicio, fechaFin }) {
  const errors = {};
  if (isBlank(nombre)) errors.nombre = 'El nombre es obligatorio.';
  if (isBlank(clienteId)) errors.clienteId = 'El cliente es obligatorio.';
  if (isBlank(fechaInicio)) errors.fechaInicio = 'La fecha de inicio es obligatoria.';
  if (isBlank(fechaFin)) errors.fechaFin = 'La fecha estimada de fin es obligatoria.';
  if (!isBlank(fechaInicio) && !isBlank(fechaFin) && fechaFin < fechaInicio) {
    errors.fechaFin = 'La fecha de fin no puede ser anterior a la de inicio.';
  }
  return errors;
}

// HU-12: el estado solo avanza un paso (Pendiente → En curso → Finalizado), debe ser del catálogo
// y no se puede finalizar con entregables pendientes.
const NEXT_STATUS = Object.freeze({ PENDIENTE: 'EN_CURSO', EN_CURSO: 'FINALIZADO', FINALIZADO: null });

export const nextProjectStatus = (status) => NEXT_STATUS[status] ?? null;

export function validateStatusChange(current, next, pendingDeliverables) {
  if (!Object.values(ProjectStatus).includes(next)) {
    return 'El estado debe ser Pendiente, En curso o Finalizado.';
  }
  if (nextProjectStatus(current) !== next) {
    return `No se puede pasar de ${projectStatusLabel(current)} a ${projectStatusLabel(next)}.`;
  }
  if (next === ProjectStatus.FINALIZADO && pendingDeliverables > 0) {
    return `No se puede finalizar: el proyecto tiene ${pendingDeliverables} entregable(s) pendiente(s).`;
  }
  return null;
}
