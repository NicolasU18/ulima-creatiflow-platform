// Rutas registradas en la API simulada. Cada contexto agrega aquí las suyas.
import { iamRoutes } from './handlers/iamApi';
import { crmRoutes } from './handlers/crmApi';

export const routes = [...iamRoutes, ...crmRoutes];
