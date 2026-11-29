# Matriz de trazabilidad HU – escenario – prueba (Sprint 01)

Pruebas automáticas en `frontend/src/__tests__/` (`iam`, `crm`, `projects`, `deliverables`; `npm test`). Resultado: **56/56 aprobadas** (los 42 escenarios Gherkin, más pruebas extra de seguridad y de utilidades). Las respuestas de error siguen el formato ProblemDetail (RFC 9457).
La columna "Prueba manual" indica qué revisar en la demostración en vivo.

| HU | Escenario Gherkin | Prueba automática | Prueba manual en la interfaz |
|----|-------------------|-------------------|------------------------------|
| HU-01 | 1. Registro exitoso | ✔ | Registrar cuenta nueva → mensaje "Cuenta creada… inicia sesión" y correo copiado al login |
| HU-01 | 2. Correo ya registrado | ✔ | Registrarse con demo@creatiflow.pe → "El correo ya está registrado." |
| HU-01 | 3. Contraseña < 8 caracteres | ✔ | `Clave1` → "La contraseña debe tener al menos 8 caracteres." |
| HU-01 | 4. Correo con formato inválido | ✔ | `ana-sin-arroba` → "El correo no tiene un formato válido." |
| HU-01 | 5. Contraseña sin número | ✔ | `SoloLetras` → "La contraseña debe incluir números." |
| HU-01 | 6. Protección de la contraseña | ✔ | DevTools → Local Storage → `creatiflow_db`: solo se ve `passwordHash` |
| HU-01 | 7. Contraseña sin letras | ✔ | `12345678` → "La contraseña debe incluir letras." |
| HU-02 | 1. Inicio de sesión exitoso | ✔ | Entrar con demo@creatiflow.pe / Clave2026 → lista de clientes |
| HU-02 | 2. Credenciales incorrectas | ✔ | Contraseña errada → "El correo o la contraseña son incorrectos." |
| HU-02 | 3. Acceso sin sesión | ✔ | Sin sesión abrir `/clientes` → redirige a `/login` |
| HU-02 | 4. Correo inexistente | ✔ | Mismo mensaje general que el escenario 2 |
| HU-05 | 1. Registro exitoso | ✔ | Nuevo cliente con nombre y correo → aparece en la tabla |
| HU-05 | 2. Cliente sin nombre | ✔ | "El nombre es obligatorio." |
| HU-05 | 3. Sin medio de contacto | ✔ | "Debe ingresar al menos un medio de contacto (correo o teléfono)." |
| HU-05 | 4. Correo duplicado en la cartera | ✔ | Correo contacto@estudioluna.pe → "Ya tienes un cliente registrado con ese correo." |
| HU-05 | 5. Sin campos opcionales | ✔ | Solo nombre y teléfono → se guarda |
| HU-05 | 6. Mismo correo en otra cartera | ✔ | Con otro@creatiflow.pe registrar contacto@estudioluna.pe → se guarda |
| HU-06 | 1. Listado alfabético | ✔ | Tabla ordenada por nombre |
| HU-06 | 2. Búsqueda con coincidencias | ✔ | Buscar `andino` → solo Café Andino |
| HU-06 | 3. Búsqueda sin resultados | ✔ | Buscar `zzz` → "No existen clientes que coincidan con la búsqueda." |
| HU-06 | 4. Búsqueda por empresa sin mayúsculas | ✔ | Buscar `LUNA` → Estudio Luna |
| HU-06 | 5. Aislamiento de cartera | ✔ | Con otro@creatiflow.pe no aparecen los clientes de demo |
| HU-09 | 1. Creación exitosa | ✔ | Nuevo proyecto → aparece con estado Pendiente |
| HU-09 | 2. Sin cliente | ✔ | "El cliente es obligatorio." |
| HU-09 | 3. Fechas inconsistentes | ✔ | Fin antes del inicio → "La fecha de fin no puede ser anterior a la de inicio." |
| HU-09 | 4. Sin nombre | ✔ | "El nombre es obligatorio." |
| HU-09 | 5. Cliente de otro usuario | ✔ (API) | La lista de clientes solo muestra los propios; la API responde 404 sin datos ajenos |
| HU-09 | 6. Fechas iguales | ✔ | Inicio = fin → se guarda |
| HU-10 | 1. Listado | ✔ | Tabla con proyecto, cliente, estado y fecha fin |
| HU-10 | 2. Filtro En curso | ✔ | Pestaña "En curso" |
| HU-10 | 3. Filtro sin resultados | ✔ | Pestaña "Finalizado" → "No hay proyectos con estado Finalizado." |
| HU-10 | 4. Ocultar proyectos ajenos | ✔ | Con otro@creatiflow.pe solo se ve "Rediseño de empaque" |
| HU-10 | 5. Filtro Todos | ✔ | Pestaña "Todos" |
| HU-10 | 6. Estado no previsto | ✔ | Abrir `/proyectos?estado=CANCELADO` → aviso y se conserva el último filtro válido |
| HU-15 | 1. Registro exitoso | ✔ | En "Ver" de un proyecto, registrar entregable → aparece como Pendiente |
| HU-15 | 2. Sin fecha | ✔ | "La fecha de entrega es obligatoria." |
| HU-15 | 3. Fecha antes del inicio | ✔ | 01/10/2026 en Identidad visual → "La fecha no puede ser anterior al inicio del proyecto." |
| HU-15 | 4. Sin título | ✔ | "El título es obligatorio." |
| HU-17 | 1. Pendientes ordenados | ✔ | Menú Entregables → ordenados por fecha con proyecto y cliente |
| HU-17 | 2. Sin pendientes | ✔ | Cuenta nueva → "No hay entregables pendientes." |
| HU-17 | 3. Pendientes de otros | ✔ | Con otro@creatiflow.pe solo aparece "Mockup de empaque" |
| HU-17 | 4. Excluir entregados | ✔ | "Paleta y tipografías" (Entregado) no aparece en la lista |

## Adelanto del Sprint 2 (valor agregado)

Se implementó HU-12 para que el filtro por estado de HU-10 se pueda demostrar con datos reales. Pruebas en
`frontend/src/__tests__/projectStatus.test.js`.

| HU | Escenario Gherkin | Prueba automática | Prueba manual en la interfaz |
|----|-------------------|-------------------|------------------------------|
| HU-12 | 1. Cambio de estado exitoso | ✔ | "Ver" un proyecto Pendiente → "Pasar a En curso" |
| HU-12 | 2. Finalizar con entregables pendientes | ✔ | "Identidad visual" (En curso, con pendientes) → "Pasar a Finalizado" → "No se puede finalizar: el proyecto tiene 2 entregable(s) pendiente(s)." |
| HU-12 | 3. Finalizar con todo entregado | ✔ (API) | Un proyecto En curso sin entregables pendientes → "Pasar a Finalizado" |
| HU-12 | 4. Estado ajeno al catálogo | ✔ (API) | La interfaz solo ofrece el siguiente estado; la API responde 400 |

Regla adicional: el estado solo avanza un paso (Pendiente → En curso → Finalizado); saltar o retroceder responde 409.

Pruebas adicionales: cierre de sesión invalida el token; un freelancer no puede registrar entregables en proyectos ajenos.
