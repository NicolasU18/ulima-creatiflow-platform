// Utilidades de seguridad de la API simulada.
// La contraseña nunca se guarda en texto legible: se guarda un hash SHA-256 con "sal"
// aleatoria por usuario (Web Crypto API). El backend real debe usar bcrypt o argon2.

const toHex = (buffer) => Array.from(new Uint8Array(buffer)).map((b) => b.toString(16).padStart(2, '0')).join('');

// Token de sesión aleatorio (el backend real puede usar JWT).
export function randomToken() {
  if (globalThis.crypto?.randomUUID) return globalThis.crypto.randomUUID();
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2)}`;
}

export function randomSalt() {
  const bytes = new Uint8Array(16);
  globalThis.crypto.getRandomValues(bytes);
  return toHex(bytes);
}

export async function hashPassword(password, salt) {
  const data = new TextEncoder().encode(`${salt}:${password}`);
  const digest = await globalThis.crypto.subtle.digest('SHA-256', data);
  return toHex(digest);
}
