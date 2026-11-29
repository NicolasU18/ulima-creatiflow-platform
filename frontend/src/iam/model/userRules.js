// Reglas del contexto IAM (cuenta del freelancer): HU-01 y HU-02.
// Las usa el formulario (aviso inmediato) y la API (validación real). El backend debe replicarlas.
import { isBlank, isValidEmail } from '../../shared/utils/validation';

// Contraseña: mínimo 8 caracteres, con letras y números (HU-01 esc. 3, 5 y 7).
export function validatePassword(password) {
  const value = String(password ?? '');
  if (value.length === 0) return 'La contraseña es obligatoria.';
  if (value.length < 8) return 'La contraseña debe tener al menos 8 caracteres.';
  if (!/[A-Za-zÁÉÍÓÚáéíóúÑñ]/.test(value)) return 'La contraseña debe incluir letras.';
  if (!/\d/.test(value)) return 'La contraseña debe incluir números.';
  return null;
}

export function validateSignUp({ nombre, correo, password }) {
  const errors = {};
  if (isBlank(nombre)) errors.nombre = 'El nombre es obligatorio.';
  else if (String(nombre).trim().length > 100) errors.nombre = 'El nombre no puede superar 100 caracteres.';

  if (isBlank(correo)) errors.correo = 'El correo es obligatorio.';
  else if (!isValidEmail(correo)) errors.correo = 'El correo no tiene un formato válido.';

  const passwordError = validatePassword(password);
  if (passwordError) errors.password = passwordError;
  return errors;
}

export function validateSignIn({ correo, password }) {
  const errors = {};
  if (isBlank(correo)) errors.correo = 'El correo es obligatorio.';
  else if (!isValidEmail(correo)) errors.correo = 'El correo no tiene un formato válido.';
  if (isBlank(password)) errors.password = 'La contraseña es obligatoria.';
  return errors;
}
