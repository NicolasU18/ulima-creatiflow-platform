# CreatiFlow – Backend del Sprint 01

API REST de CreatiFlow (Softnova – Ingeniería de Software, Universidad de Lima). Sigue la misma arquitectura que el
repositorio de referencia del curso (**ulima-market-platform**): Spring Boot, DDD estratégico y táctico, capas
`domain / application / infrastructure / interfaces` y errores `ProblemDetail`. A diferencia del ejemplo, guarda los datos
en una base de datos **PostgreSQL** real y las tablas se crean con **scripts SQL versionados** (Flyway).

> **Idea central del Sprint 01:** *el freelancer se registra, inicia sesión, registra y busca clientes,
> crea y consulta proyectos, y registra y consulta sus entregables pendientes.* Cada freelancer solo ve lo suyo.

## Cómo ejecutarlo (Windows, cmd)

Requisitos: **JDK 21 o superior** (por ejemplo Temurin) con `JAVA_HOME` configurado. Maven no hace falta: viene el
*wrapper* `mvnw.cmd`. Elige **una** de estas tres formas de tener la base de datos:

### Opción A: PostgreSQL con Docker Desktop (recomendada)

```bat
cd backend
docker compose up -d
mvnw.cmd spring-boot:run
```

`docker compose up -d` crea un PostgreSQL 16 con la base `creatiflow`, usuario `creatiflow` y contraseña `creatiflow`.
Los datos se conservan aunque apagues la PC. Para detenerlo: `docker compose stop`. Para borrarlo todo y empezar de cero:
`docker compose down -v`.

### Opción B: PostgreSQL instalado en Windows (sin Docker)

1. Instala PostgreSQL 16 desde https://www.postgresql.org/download/windows/ (incluye pgAdmin). Anota la contraseña del usuario `postgres`.
2. Abre **SQL Shell (psql)**, entra como `postgres` y ejecuta:
   ```sql
   CREATE USER creatiflow WITH PASSWORD 'creatiflow';
   CREATE DATABASE creatiflow OWNER creatiflow;
   ```
3. Inicia el backend:
   ```bat
   cd backend
   mvnw.cmd spring-boot:run
   ```

### Opción C: sin instalar nada (H2 en archivo)

```bat
cd backend
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Usa una base H2 guardada en `backend/data/` con los mismos scripts. Sirve para probar rápido; para la demo usa A o B.

### Al arrancar

- Flyway crea las tablas con los scripts de `src/main/resources/db/migration` y carga los datos de demostración.
- API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html (botón **Authorize** para pegar el token de sign-in)
- Peticiones listas para probar: [`demo.http`](demo.http)

Cuentas de demostración (script `V6__datos_demo.sql`):

| Correo | Contraseña | Uso |
|--------|-----------|-----|
| demo@creatiflow.pe | Clave2026 | Freelancer con clientes, proyectos y entregables |
| otro@creatiflow.pe | Clave2026 | Segundo freelancer, para demostrar el aislamiento de datos |

### Pruebas

```bat
cd backend
mvnw.cmd test
```

86 pruebas: los 42 escenarios Gherkin del Sprint 01 y los 4 de HU-12 (una prueba por escenario, por HTTP real),
reglas del dominio y reglas de arquitectura. Las pruebas usan H2 en memoria con los **mismos** scripts de Flyway,
así que no necesitan Docker ni PostgreSQL.

### Conectar el frontend

Con el backend encendido, en otra ventana de cmd:

```bat
cd frontend
echo VITE_API_URL=http://localhost:8080> .env
npm run dev
```

Abre http://localhost:5173. No hay que cambiar ninguna pantalla: el frontend ya llama a las mismas rutas y el backend
permite el origen `http://localhost:5173` (CORS). Para volver a la API simulada, borra `frontend/.env`.

## Demo en 6 pasos

1. `POST /api/v1/clients` sin token: **401** (HU-02 esc. 3).
2. `POST /api/v1/authentication/sign-up` con `Clave1`: **400** (HU-01 esc. 3). Con `Clave2026`: **201**. En la tabla
   `usuarios` solo hay un hash `$2a$...` (HU-01 esc. 6).
3. `POST /api/v1/authentication/sign-in` con `demo@creatiflow.pe`: devuelve el **token**. `GET /api/v1/clients?q=LUNA`
   encuentra a Estudio Luna por su empresa (HU-06).
4. `POST /api/v1/clients` con `contacto@estudioluna.pe`: **409** duplicado (HU-05 esc. 4).
5. `POST /api/v1/projects` con fin antes del inicio: **400**; válido: **201** en `PENDIENTE` (HU-09).
   `GET /api/v1/projects?estado=CANCELADO`: **400** (HU-10 esc. 6).
6. `POST /api/v1/projects/1/deliverables` con fecha antes del inicio: **400**; válida: **201** (HU-15).
   `GET /api/v1/deliverables/pending`: ordenados por fecha, sin los entregados (HU-17). Con el token de
   `otro@creatiflow.pe` no aparece nada de la cuenta demo.
7. Extra HU-12: `PATCH /api/v1/projects/1/status` con `FINALIZADO`: **409** porque tiene entregables pendientes.
   El proyecto 4 (*Brochure institucional*) sí se puede finalizar.

## DDD estratégico

| Concepto | En este proyecto |
|---|---|
| **Dominio** | Gestión del trabajo de un freelancer creativo |
| **Subdominio central** | `projects`: proyectos y entregables, lo que diferencia a CreatiFlow |
| **Subdominio de soporte** | `crm`: la cartera de clientes |
| **Subdominio genérico** | `iam`: cuentas y sesiones |
| **Bounded Contexts** | `iam`, `crm` y `projects` (los del diagrama de componentes, Figura 5.23 del informe) |
| **Lenguaje ubicuo** | Freelancer, Cliente, Proyecto, Entregable, Pendiente, En curso, Finalizado (las mismas palabras en el código, la API y la base de datos) |

### Mapa de contextos

```mermaid
flowchart LR
    subgraph IAM["iam (genérico)"]
        AUTH["AuthenticationController<br/>sign-up / sign-in / sign-out"]
        INT["BearerTokenAuthorizationInterceptor<br/>token -> id del usuario"]
    end
    subgraph CRM["crm (upstream)"]
        CLI["ClientsController (OHS)"]
        FAC["CrmContextFacade<br/>(ACL, lado proveedor)"]
    end
    subgraph PRJ["projects (downstream, central)"]
        PC["ProjectsController / DeliverablesController (OHS)"]
        EXT["ExternalCrmService<br/>(ACL, lado consumidor)"]
    end
    FRONT([Frontend React]) --> AUTH
    FRONT -- "Bearer token" --> INT
    INT -- "id del usuario en la petición" --> CLI
    INT -- "id del usuario en la petición" --> PC
    PC --> EXT -- "¿el cliente es de este freelancer? ¿cómo se llama?" --> FAC
```

| Patrón | Dónde |
|---|---|
| **Open Host Service + Published Language** | La API REST `/api/v1/...` de cada contexto, documentada con OpenAPI |
| **ACL, lado proveedor** | `CrmContextFacade`: la única puerta de crm para otros contextos; devuelve `String`, nunca el agregado `Client` |
| **ACL, lado consumidor** | `ExternalCrmService`: la única clase de projects que conoce a crm |
| **Upstream / Downstream** | crm → projects. crm no sabe que projects existe (una prueba lo garantiza) |
| **Identidad compartida** | iam deja el id del usuario en la petición (`AuthenticatedRequest.USER_ID`). crm y projects no importan nada de iam: solo guardan ese id como `FreelancerId` |

## DDD táctico

| Pieza | Ejemplos |
|---|---|
| **Agregado raíz** | `User`, `Session` (iam), `Client` (crm), `Project`, `Deliverable` (projects) |
| **Value Object** | `Credentials`, `FreelancerId`, `ClientId`, `ProjectId`, `ProjectStatusFilter`, `ProjectStatus` |
| **Repositorio** (puerto en el dominio, adaptador en infraestructura) | `ProjectRepository` / `ProjectRepositoryAdapter` |
| **Puerto de dominio** | `PasswordHasher` (dominio) implementado con BCrypt en `iam/infrastructure/hashing` |
| **Command / Query** | `CreateProjectCommand`, `GetPendingDeliverablesQuery`... |
| **Servicio de aplicación** | `ProjectCommandServiceImpl`... (orquestan; no tienen reglas) |
| **Modelo de lectura** | `ProjectView`, `PendingDeliverableView` (proyecto + nombre del cliente, que viene de crm) |
| **Assembler** | `ProjectResourceFromViewAssembler`... (REST ↔ dominio) |

Las 4 reglas de agregados del curso, en este código:

1. **Invariantes verdaderas** dentro del agregado: `Project.create(...)` no deja crear un proyecto sin nombre o con fin
   antes del inicio; `User.register(...)` aplica la política de contraseñas.
2. **Agregados pequeños**: `Project` no contiene la lista de entregables; `Deliverable` es otro agregado.
3. **Referencia por identidad**: `Project` guarda un `ClientId`, no un `Client`. En la base de datos son columnas `Long`
   sin `@ManyToOne` (las llaves foráneas sí existen en el SQL, para la integridad de los datos).
4. **Reglas entre agregados en el servicio de aplicación**: "¿el cliente es mío?" (HU-09) y "¿cuántos entregables
   pendientes tiene?" (HU-12) se resuelven en el servicio y se le pasan al agregado.

## Estructura

```
backend/src/main/java/pe/edu/ulima/creatiflow/
├── shared/      Solo técnico, sin palabras de negocio: errores, validación de textos, CORS, OpenAPI, entidad JPA base
├── iam/         Cuentas y sesiones (HU-01, HU-02)
├── crm/         Cartera de clientes (HU-05, HU-06)
└── projects/    Proyectos y entregables (HU-09, HU-10, HU-15, HU-17 y HU-12)
    ├── domain/          Java puro: agregados, value objects, comandos, consultas, puertos
    ├── application/     Servicios de aplicación y ACL hacia crm
    ├── infrastructure/  Entidades JPA, Spring Data y adaptadores
    └── interfaces/      REST (controladores, resources, assemblers)
```

Flujo de una petición:

```
Controller → ServicioDeAplicación → Repositorio (puerto, en domain)
                                         ▲ implementa
                               RepositoryAdapter ──→ JpaRepository ──→ JpaEntity ──→ PostgreSQL
```

## Base de datos

Tablas (nombres del diagrama de base de datos, Figura 5.22): `usuarios`, `sesiones`, `clientes`, `proyectos` y
`entregables`. Cada tabla de negocio tiene `usuario_id` (directo o a través del proyecto), que es lo que permite
filtrar todo por freelancer.

| Script | HU | Qué hace |
|--------|----|----------|
| `V1__crear_tabla_usuarios.sql` | HU-01 | Usuarios con correo único y `password_hash` |
| `V2__crear_tabla_sesiones.sql` | HU-02 | Tokens de sesión con vencimiento |
| `V3__crear_tabla_clientes.sql` | HU-05 | Clientes; correo único **dentro de cada cartera** |
| `V4__crear_tabla_proyectos.sql` | HU-09 | Proyectos con estado y `fecha_fin >= fecha_inicio` |
| `V5__crear_tabla_entregables.sql` | HU-15 | Entregables con estado `PENDIENTE` / `ENTREGADO` |
| `V6__datos_demo.sql` | — | Cuentas y datos de demostración |

Regla del equipo: **un script ya aplicado no se edita**. Un cambio de esquema es un script nuevo (`V7__...`). Así se
cumple el DoD: "El 100 % de los cambios en el esquema o scripts de base de datos está versionado".

¿Por qué PostgreSQL? El informe pide una base de datos relacional (diagramas de base de datos y de despliegue),
PostgreSQL es gratuito, funciona igual en Windows, Docker o la nube, y con Docker se levanta con un solo comando.
H2 queda solo para las pruebas automáticas y como plan B sin instalar nada.

## Seguridad (DoD: "Seguridad de la información")

- Contraseñas con **BCrypt** (sal aleatoria por usuario). La API nunca devuelve la contraseña ni el hash.
- Mismo mensaje para "correo inexistente" y "contraseña incorrecta" (HU-02 esc. 2 y 4).
- Token de sesión aleatorio de 256 bits, guardado en la tabla `sesiones`, que vence a las 8 horas. Cerrar sesión lo borra.
- Todas las rutas, salvo registrarse e iniciar sesión, exigen `Authorization: Bearer <token>` (si no, **401**).
- Cada consulta filtra por el usuario del token. Un recurso de otro freelancer responde **404**, igual que uno que no
  existe, para no revelar que existe.
- CORS solo permite el origen del frontend (`creatiflow.cors.allowed-origins`).

## Contrato de la API

Rutas privadas con `Authorization: Bearer <token>`. Fechas `AAAA-MM-DD`. Errores en formato ProblemDetail con
`errors` por campo: `{ "title": "Bad Request", "status": 400, "detail": "...", "errors": { "campo": "mensaje" } }`.

| Método | Ruta | Correcto | Errores |
|--------|------|----------|---------|
| POST | `/api/v1/authentication/sign-up` `{nombre, correo, password}` | 201 `{id, nombre, correo}` | 400, 409 correo registrado |
| POST | `/api/v1/authentication/sign-in` `{correo, password}` | 200 `{token, user}` | 400, 401 |
| POST | `/api/v1/authentication/sign-out` | 204 | 401 |
| GET | `/api/v1/users/me` | 200 `user` | 401 |
| GET | `/api/v1/clients?q=texto` | 200 `[cliente]` en orden alfabético | 401 |
| POST | `/api/v1/clients` `{nombre, empresa, correo, telefono, notas}` | 201 `cliente` | 400, 409 correo duplicado en la cartera |
| GET | `/api/v1/projects?estado=TODOS\|PENDIENTE\|EN_CURSO\|FINALIZADO` | 200 `[proyecto + clienteNombre]` por fecha de fin | 400 estado no válido |
| POST | `/api/v1/projects` `{nombre, clienteId, descripcion, fechaInicio, fechaFin}` | 201 `proyecto` en `PENDIENTE` | 400, 404 cliente ajeno |
| GET | `/api/v1/projects/{projectId}` | 200 `proyecto + clienteNombre` | 404 |
| PATCH | `/api/v1/projects/{projectId}/status` `{estado}` (HU-12, adelanto) | 200 `proyecto + clienteNombre` | 400 estado no válido, 404, 409 salto/retroceso o entregables pendientes |
| GET | `/api/v1/projects/{projectId}/deliverables` | 200 `[entregable]` por fecha | 404 |
| POST | `/api/v1/projects/{projectId}/deliverables` `{titulo, fechaEntrega}` | 201 `entregable` en `PENDIENTE` | 400, 404 |
| GET | `/api/v1/deliverables/pending` | 200 `[entregable + proyectoNombre + clienteNombre]` por fecha | 401 |

## Pruebas

| Tipo | Clases | Qué demuestran |
|------|--------|----------------|
| Aceptación (Gherkin) | `acceptance/Hu01...Test` a `Hu17...Test` | Un `@Test` por escenario del informe, por HTTP real contra la app completa |
| Dominio | `UserTest`, `ClientTest`, `ProjectTest`, `DeliverableTest`... | Las invariantes, sin Spring ni base de datos (milisegundos) |
| Arquitectura | `ArchitectureTest` (ArchUnit) | Dominio puro, shared sin negocio, crm no conoce projects, projects solo usa la fachada de crm |
| Integración | `ApplicationTest`, `CorsTest` | La app arranca con los scripts de Flyway; el frontend puede llamar a la API |

La matriz HU – escenario – prueba está en [`docs/TRAZABILIDAD.md`](docs/TRAZABILIDAD.md).

## Lo que NO usamos (a propósito)

| Qué | Por qué |
|-----|---------|
| Spring Security completo / JWT | Basta un interceptor y un token aleatorio guardado en la base de datos: es más fácil de explicar y permite cerrar sesión de verdad. Solo usamos `spring-security-crypto` para BCrypt |
| Eventos de dominio | En el Sprint 01 ningún contexto necesita reaccionar a lo que pasa en otro; las consultas entre contextos van por la ACL |
| `@ManyToOne` / `@OneToMany` | Regla 3 de agregados: las relaciones son ids. Las llaves foráneas están en el SQL |
| `ddl-auto=update` | Las tablas las crean los scripts versionados; Hibernate solo valida (`validate`) |
| Bean Validation en los resources | Las reglas viven en el dominio para no duplicarlas; los mensajes por campo salen de `FieldErrors` |
| Microservicios | Es un monolito modular: los contextos se podrían separar después |
