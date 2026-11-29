// Pruebas de las utilidades técnicas compartidas.
import { describe, expect, it } from 'vitest';
import { isBlank, isValidEmail, normalizeText, hasErrors } from '../shared/utils/validation';
import { formatDate } from '../shared/utils/format';

describe('shared/utils', () => {
  it('isBlank detecta textos vacíos o con solo espacios', () => {
    expect(isBlank('   ')).toBe(true);
    expect(isBlank(null)).toBe(true);
    expect(isBlank('Ana')).toBe(false);
  });

  it('isValidEmail valida el formato del correo', () => {
    expect(isValidEmail('ana@correo.com')).toBe(true);
    expect(isValidEmail('ana-sin-arroba')).toBe(false);
  });

  it('normalizeText ignora mayúsculas y tildes', () => {
    expect(normalizeText('  Café ANDINO ')).toBe('cafe andino');
  });

  it('hasErrors indica si hay mensajes de error', () => {
    expect(hasErrors({})).toBe(false);
    expect(hasErrors({ nombre: 'El nombre es obligatorio.' })).toBe(true);
  });

  it('formatDate convierte AAAA-MM-DD a DD/MM/AAAA', () => {
    expect(formatDate('2026-10-30')).toBe('30/10/2026');
  });
});
