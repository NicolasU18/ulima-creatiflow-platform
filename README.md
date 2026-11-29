# CreatiFlow – Incremento funcional del Sprint 01

Plataforma web para freelancers creativos (Softnova – Ingeniería de Software, Universidad de Lima).
Este repositorio contiene el **frontend** del Sprint 01 (`frontend/`). El backend irá en `backend/`
siguiendo la misma arquitectura que el repositorio de referencia del curso (*ulima-market-platform*: Spring Boot, DDD).

> **Idea central del Sprint 01:** *el freelancer se registra, inicia sesión, registra y busca clientes,
> crea y consulta proyectos, y registra y consulta sus entregables pendientes.*

## Cómo ejecutarlo

Requisitos: Node.js 18 o superior. No hace falta backend ni base de datos para la demo (usa una API simulada).

```bash
cd frontend
npm install
npm run dev        # abre http://localhost:5173
npm test           # 56 pruebas: los 42 escenarios Gherkin del Sprint 01, HU-12 (adelanto) y pruebas extra
npm run build      # versión de producción en frontend/dist
```

Cuentas de demostración (se crean la primera vez que se abre la app):

| Correo | Contraseña | Uso |
|--------|-----------|-----|
| demo@creatiflow.pe | Clave2026 | Freelancer con clientes, proyectos y entregables |
| otro@creatiflow.pe | Clave2026 | Segundo freelancer, para demostrar el aislamiento de datos |

Para volver a los datos iniciales: DevTools → Application → Local Storage → borrar `creatiflow_db`.

## Demo en 6 pasos

1. Sin sesión, abrir `/clientes`: redirige al login (HU-02 esc. 3).
2. Registrar una cuenta con `Clave1` (rechazada, HU-01 esc. 3) y luego con `Clave2026` (pide iniciar sesión).
3. Entrar con `demo@creatiflow.pe`: aparece la lista de clientes en orden alfabético. Buscar `LUNA` (HU-06).
4. "Nuevo cliente" con el correo `contacto@estudioluna.pe`: rechazado por duplicado (HU-05 esc. 4).
5. Proyectos → "Nuevo proyecto" con fin antes del inicio (rechazado) y luego válido: nace en **Pendiente** (HU-09). Filtrar por estado (HU-10).
6. "Ver" un proyecto → "Pasar a En curso" (HU-12); intentar finalizar "Identidad visual" con entregables pendientes (rechazado). Registrar entregable con fecha antes del inicio (rechazado) y luego válido (HU-15). Menú Entregables: pendientes ordenados por fecha (HU-17). Cerrar sesión y entrar con `otro@creatiflow.pe`: no ve nada de la cuenta demo.

## Historias de usuario implementadas

| HU | Título | Mockup | Ruta |
|----|--------|--------|------|
| HU-01 | Registrar usuario | M-01 | `/login` |
| HU-02 | Iniciar sesión | M-01 | `/login` |
| HU-05 | Registrar cliente | M-03 | `/clientes` |
| HU-06 | Consultar y buscar clientes | M-03 | `/clientes` |
| HU-09 | Crear proyecto | M-04 | `/proyectos` |
| HU-10 | Listar proyectos y filtrar por estado | M-04 | `/proyectos?estado=EN_CURSO` |
| HU-15 | Registrar entregable | M-05 | `/proyectos/:id` |
| HU-17 | Consultar entregables pendientes | M-06 | `/entregables` |
| HU-12 | Actualizar estado del proyecto (**adelanto del Sprint 2**) | M-05 | `/proyectos/:id` |

Se incluye "Cerrar sesión" porque es necesario para la demo. Como valor agregado se adelantó HU-12 (cambio de estado
del proyecto, Sprint 2) para que los filtros de HU-10 tengan sentido en la demo. Editar/eliminar clientes, perfil,
tareas y "Marcar entregado" siguen siendo del Sprint 2 y **no** están incluidos.

## Estructura

Igual que el repositorio de referencia, el código se organiza **por contexto** y no por tipo de archivo.
Los contextos son los del diagrama de componentes del informe (Figura 5.23):

```
frontend/src/
├── app/          App (rutas) y Layout (barra lateral)
├── shared/       Solo técnico, sin palabras de negocio: cliente HTTP, Field, Alert, fechas, validación genérica
├── iam/          Autenticación (HU-01, HU-02): model/userRules, services/authService, context, ProtectedRoute, pages/AuthPage
├── crm/          Clientes (HU-05, HU-06): model/clientRules, services/clientService, pages/ClientsPage
├── projects/     Proyectos y entregables (HU-09, HU-10, HU-15, HU-17): model/projectRules, services, pages
├── mock-api/     Backend simulado: handlers/ (una API por contexto) y routes.js. Se elimina cuando exista el backend real
└── __tests__/    Una prueba por escenario Gherkin: iam, crm, projects, deliverables (+ shared)
```

Dentro de cada contexto:

| Carpeta | Qué contiene | Equivalente en el backend de referencia |
|---------|--------------|----------------------------------------|
| `model/` | Reglas de negocio y estados (`ProjectStatus`, `validateProject`...) | `domain/model` (invariantes del agregado) |
| `services/` | Llamadas a la API del contexto (`getAll`, `create`...) | Cliente de `interfaces/rest` |
| `pages/` | Pantallas | — |

Flujo de una acción: **Página → Servicio → `shared/api/http.js` → (`mock-api` | backend real)**.

Las reglas se validan dos veces: en el formulario (aviso inmediato) y en la API (no se confía en el navegador).
Ambos usan las mismas funciones de `model/`.

## Convenciones tomadas del repositorio de referencia

| Convención | En ulima-market-platform | En CreatiFlow |
|------------|--------------------------|---------------|
| Prefijo de la API | `/api/v1/products` | `/api/v1/clients`, `/api/v1/projects`... |
| Ids | `Long` autoincremental | Números autoincrementales |
| Estados | Enum `ProductStatus` (`DRAFT`, `PUBLISHED`) | `ProjectStatus` (`PENDIENTE`, `EN_CURSO`, `FINALIZADO`), `DeliverableStatus` (`PENDIENTE`, `ENTREGADO`) |
| Errores | `ProblemDetail` (RFC 9457) desde `GlobalExceptionHandler` | Mismo formato, más `errors` por campo |
| Códigos | 400 regla violada, 404 no existe, 409 conflicto de estado | Igual (409 = correo duplicado) |
| `shared` | Solo infraestructura, nunca palabras de negocio | Igual |
| Peticiones de ejemplo | `demo.http` | [`docs/api.http`](docs/api.http) |

Los nombres de los campos van en español porque son el lenguaje ubicuo del informe (diagrama de base de datos, Figura 5.22):
`nombre`, `correo`, `clienteId`, `fechaInicio`, `fechaFin`, `estado`, `titulo`, `fechaEntrega`.

## Seguridad (DoD: "Seguridad de la información")
- Las pantallas internas exigen sesión (`ProtectedRoute`) y la API responde 401 sin token válido.
- Cada consulta se filtra por el freelancer autenticado: nadie ve ni usa clientes, proyectos o entregables ajenos.
- La contraseña nunca se guarda ni se devuelve en texto legible (hash SHA-256 con sal). En el backend se usará BCrypt.
- Mismo mensaje para "correo inexistente" y "contraseña incorrecta".
- El token se guarda en `sessionStorage` y vence a las 8 horas.

## Contrato de la API (para el backend)

Rutas privadas con `Authorization: Bearer <token>`. Fechas como `AAAA-MM-DD` (`LocalDate`). Errores:
`{ "type": "about:blank", "title": "Bad Request", "status": 400, "detail": "...", "errors": { "campo": "mensaje" } }`.

| Método | Ruta | Correcto | Errores |
|--------|------|----------|---------|
| POST | `/api/v1/authentication/sign-up` `{nombre, correo, password}` | 201 `{id, nombre, correo}` | 400, 409 correo registrado |
| POST | `/api/v1/authentication/sign-in` `{correo, password}` | 200 `{token, user}` | 400, 401 |
| POST | `/api/v1/authentication/sign-out` | 204 | 401 |
| GET | `/api/v1/users/me` | 200 `user` | 401 |
| GET | `/api/v1/clients?q=texto` | 200 `[cliente]` por nombre | 401 |
| POST | `/api/v1/clients` `{nombre, empresa, correo, telefono, notas}` | 201 `cliente` | 400, 409 correo duplicado en la cartera |
| GET | `/api/v1/projects?estado=TODOS\|PENDIENTE\|EN_CURSO\|FINALIZADO` | 200 `[proyecto + clienteNombre]` | 400 estado no válido |
| POST | `/api/v1/projects` `{nombre, clienteId, descripcion, fechaInicio, fechaFin}` | 201 `proyecto` en `PENDIENTE` | 400, 404 cliente ajeno |
| GET | `/api/v1/projects/{projectId}` | 200 `proyecto + clienteNombre` | 404 |
| PATCH | `/api/v1/projects/{projectId}/status` `{estado}` (HU-12, adelanto) | 200 `proyecto + clienteNombre` | 400 estado no válido, 404, 409 salto/retroceso o entregables pendientes |
| GET | `/api/v1/projects/{projectId}/deliverables` | 200 `[entregable]` por fecha | 404 |
| POST | `/api/v1/projects/{projectId}/deliverables` `{titulo, fechaEntrega}` | 201 `entregable` en `PENDIENTE` | 400, 404 |
| GET | `/api/v1/deliverables/pending` | 200 `[entregable + proyectoNombre + clienteNombre]` por fecha | 401 |

Para conectar el backend: copiar `frontend/.env.example` a `frontend/.env` con `VITE_API_URL=http://localhost:8080`
y reiniciar `npm run dev`. No hay que cambiar ninguna pantalla (el backend debe habilitar CORS para `http://localhost:5173`).

## Lo que NO usamos (a propósito)

| Qué | Por qué |
|-----|---------|
| Redux u otra librería de estado | Solo hay un estado global (la sesión); basta con un Context de React |
| Librería de componentes (MUI, Bootstrap) | Los mockups son simples; CSS propio en `styles.css` |
| Axios | `fetch` es suficiente para el cliente HTTP |
| TypeScript | Mantener el código fácil de explicar en la demostración |

## Documentación
- [`docs/TRAZABILIDAD.md`](docs/TRAZABILIDAD.md): matriz HU – escenario – prueba (evidencia para el DoD).
- [`docs/api.http`](docs/api.http): peticiones listas para probar el backend.
- [`docs/USO_IA.md`](docs/USO_IA.md): registro del uso de IA para el Anexo C.
