// Reglas del contexto CRM (cartera de clientes): HU-05.
import { isBlank, isValidEmail } from '../../shared/utils/validation';

export const PHONE_REGEX = /^\+?[\d\s-]{6,20}$/;

export function validateClient({ nombre, correo, telefono }) {
  const errors = {};
  if (isBlank(nombre)) errors.nombre = 'El nombre es obligatorio.';
  if (isBlank(correo) && isBlank(telefono)) {
    errors.contacto = 'Debe ingresar al menos un medio de contacto (correo o teléfono).';
  }
  if (!isBlank(correo) && !isValidEmail(correo)) errors.correo = 'El correo no tiene un formato válido.';
  if (!isBlank(telefono) && !PHONE_REGEX.test(String(telefono).trim())) {
    errors.telefono = 'El teléfono solo puede contener números, espacios o guiones (6 a 20 caracteres).';
  }
  return errors;
}
