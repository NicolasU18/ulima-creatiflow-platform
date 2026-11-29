// Reglas de entregables: HU-15 Registrar entregable y HU-17 Consultar pendientes.
import { isBlank } from '../../shared/utils/validation';

export const DeliverableStatus = Object.freeze({ PENDIENTE: 'PENDIENTE', ENTREGADO: 'ENTREGADO' });

const LABELS = Object.freeze({ PENDIENTE: 'Pendiente', ENTREGADO: 'Entregado' });

export const deliverableStatusLabel = (status) => LABELS[status] ?? status;

export function validateDeliverable({ titulo, fechaEntrega }, project) {
  const errors = {};
  if (isBlank(titulo)) errors.titulo = 'El título es obligatorio.';
  if (isBlank(fechaEntrega)) errors.fechaEntrega = 'La fecha de entrega es obligatoria.';
  else if (project?.fechaInicio && fechaEntrega < project.fechaInicio) {
    errors.fechaEntrega = 'La fecha no puede ser anterior al inicio del proyecto.';
  }
  return errors;
}
