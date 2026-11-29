// Utilidades técnicas de validación, sin palabras de negocio
// (misma regla que el paquete `shared` del repositorio de referencia).

export const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

export const isBlank = (value) => value === undefined || value === null || String(value).trim() === '';

export const isValidEmail = (value) => EMAIL_REGEX.test(String(value ?? '').trim());

export const hasErrors = (errors) => Object.keys(errors).length > 0;

// Normaliza texto para búsquedas: sin mayúsculas ni tildes.
export function normalizeText(value) {
  return String(value ?? '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .trim();
}
