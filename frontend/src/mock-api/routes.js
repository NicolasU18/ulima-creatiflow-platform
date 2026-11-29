// Rutas registradas en la API simulada. Cada contexto agrega aquí las suyas.
import { iamRoutes } from './handlers/iamApi';
import { crmRoutes } from './handlers/crmApi';
import { projectsRoutes } from './handlers/projectsApi';
import { deliverablesRoutes } from './handlers/deliverablesApi';

export const routes = [...iamRoutes, ...crmRoutes, ...projectsRoutes, ...deliverablesRoutes];
