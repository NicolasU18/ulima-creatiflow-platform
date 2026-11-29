# Registro de uso de IA (insumo para el Anexo C / D)

| Campo | Detalle |
|-------|---------|
| Herramienta | Claude (Anthropic), asistente de programación |
| Fecha | 29/11/2026 |
| Solicitado por | Nicolas Uceda |
| Alcance | Generación del frontend del Sprint 01 (React + Vite), API simulada, pruebas automáticas y esta documentación |

## Qué se le pidió
Implementar un frontend funcional para las 8 HU del Sprint 01 (HU-01, 02, 05, 06, 09, 10, 15, 17) siguiendo los
criterios de aceptación Gherkin, el Definition of Done y los mockups M-01 a M-06 del informe, con una estructura
simple que permita conectar luego un backend.

## Qué generó la IA
- Estructura del proyecto (React 18 + Vite 5 + React Router 6) y estilos basados en los mockups.
- Pantallas: acceso (registro e inicio de sesión), clientes, proyectos, detalle de proyecto y entregables pendientes.
- Capa de servicios y cliente HTTP que permite cambiar de la API simulada al backend real con una variable de entorno.
- API simulada con validaciones, control de sesión, aislamiento de datos por freelancer y hash de contraseñas.
- 50 pruebas automáticas con Vitest: una por escenario Gherkin, más pruebas de seguridad y de utilidades.
- README, contrato de API (`docs/api.http`) y matriz de trazabilidad.
- Segunda iteración (mismo día): se reorganizó el código por contextos (`iam`, `crm`, `projects`, `shared`) y se adoptaron
  las convenciones del repositorio de referencia del curso (ulima-market-platform): prefijo `/api/v1`, ids numéricos,
  estados como constantes tipo enum, errores en formato ProblemDetail y archivo `.http` de ejemplo.

## Decisiones tomadas
- La persistencia del Sprint 01 en este frontend es `localStorage` mediante una API simulada; la conexión a base de
  datos se completa con el backend (pendiente).
- Las funciones del Sprint 2 que aparecen en los mockups (editar/eliminar cliente, perfil, tareas, cambio de estado y
  "Marcar entregado") no se incluyeron para respetar el alcance del Sprint 01.
- Se usó SHA-256 con sal en la API simulada; el backend debe usar bcrypt.

## Verificación realizada por el equipo
_(completar)_ Quién revisó el código, qué se modificó, resultado de `npm test` y de las pruebas manuales de `TRAZABILIDAD.md`.

## Puntos que el equipo debe saber explicar en la demostración
1. Por qué el código está separado por contextos y por qué las pantallas no llaman a la API directamente (`services/` y `shared/api/http.js`).
2. Cómo se garantiza el aislamiento de datos (filtro por `usuarioId` del token en `mock-api/mockServer.js`).
3. Por qué la contraseña nunca se guarda en texto plano (`mock-api/security.js`).
4. Dónde están las reglas de negocio (carpetas `model/` de cada contexto) y por qué se validan en el formulario y en la API.
5. Cómo funciona la ruta protegida (`iam/components/ProtectedRoute.jsx`) y el filtro inválido de proyectos (HU-10 esc. 6).
