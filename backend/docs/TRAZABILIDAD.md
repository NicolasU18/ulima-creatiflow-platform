# Matriz de trazabilidad del backend: HU – escenario – prueba

Evidencia para el DoD ("El 100 % de los escenarios Gherkin y reglas de negocio de la historia se ejecuta satisfactoriamente").
Cada escenario del informe tiene una prueba automática que llama a la API por HTTP real. Se ejecutan con `mvnw.cmd test`
(carpeta `backend`) y el reporte queda en `backend/target/surefire-reports`.

Ruta de las pruebas: `backend/src/test/java/pe/edu/ulima/creatiflow/acceptance/`.

| HU | Escenario | Prueba | Regla en el código |
|----|-----------|--------|--------------------|
| HU-01 | 1. Registro exitoso | `Hu01RegistrarUsuarioTest.registroExitoso` | `User.register` |
| HU-01 | 2. Correo ya registrado | `Hu01RegistrarUsuarioTest.correoYaRegistrado` | `UserCommandServiceImpl` (409) + `uk_usuarios_correo` |
| HU-01 | 3. Contraseña que no cumple el mínimo | `Hu01RegistrarUsuarioTest.contrasenaCorta` | `User.passwordPolicyViolation` |
| HU-01 | 4. Correo con formato inválido | `Hu01RegistrarUsuarioTest.correoInvalido` | `TextRules.isValidEmail` |
| HU-01 | 5. Contraseña sin número | `Hu01RegistrarUsuarioTest.contrasenaSinNumero` | `User.passwordPolicyViolation` |
| HU-01 | 6. Protección de la contraseña | `Hu01RegistrarUsuarioTest.proteccionDeLaContrasena` | `BCryptPasswordHasher`, `UserResource` sin hash |
| HU-01 | 7. Contraseña sin letras | `Hu01RegistrarUsuarioTest.contrasenaSinLetras` | `User.passwordPolicyViolation` |
| HU-02 | 1. Inicio de sesión exitoso | `Hu02IniciarSesionTest.inicioDeSesionExitoso` | `UserCommandServiceImpl` (sign-in), `Session.open` |
| HU-02 | 2. Credenciales incorrectas | `Hu02IniciarSesionTest.credencialesIncorrectas` | `User.passwordMatches` (401 genérico) |
| HU-02 | 3. Acceso sin sesión | `Hu02IniciarSesionTest.accesoSinSesion` | `BearerTokenAuthorizationInterceptor` |
| HU-02 | 4. Correo inexistente | `Hu02IniciarSesionTest.correoInexistente` | Mismo mensaje que el esc. 2 |
| HU-05 | 1. Registro exitoso de cliente | `Hu05RegistrarClienteTest.registroExitoso` | `Client.register` |
| HU-05 | 2. Cliente sin nombre | `Hu05RegistrarClienteTest.clienteSinNombre` | `Client.register` |
| HU-05 | 3. Cliente sin medio de contacto | `Hu05RegistrarClienteTest.clienteSinMedioDeContacto` | `Client.register` |
| HU-05 | 4. Correo duplicado en la misma cartera | `Hu05RegistrarClienteTest.correoDuplicadoEnLaMismaCartera` | `ClientCommandServiceImpl` (409) + `uk_clientes_usuario_correo` |
| HU-05 | 5. Registro sin campos opcionales | `Hu05RegistrarClienteTest.registroSinCamposOpcionales` | `Client.register` |
| HU-05 | 6. Mismo correo en carteras diferentes | `Hu05RegistrarClienteTest.mismoCorreoEnCarterasDiferentes` | Unicidad por `(usuario_id, correo)` |
| HU-06 | 1. Listado de clientes | `Hu06ConsultarClientesTest.listadoDeClientes` | `ClientQueryServiceImpl` (orden alfabético) |
| HU-06 | 2. Búsqueda con coincidencias | `Hu06ConsultarClientesTest.busquedaConCoincidencias` | `Client.matchesSearch` |
| HU-06 | 3. Búsqueda sin resultados | `Hu06ConsultarClientesTest.busquedaSinResultados` | Lista vacía (el frontend muestra el aviso) |
| HU-06 | 4. Búsqueda por empresa sin mayúsculas | `Hu06ConsultarClientesTest.busquedaPorEmpresaSinMayusculas` | `TextRules.normalize` |
| HU-06 | 5. Aislamiento de cartera | `Hu06ConsultarClientesTest.aislamientoDeCartera` | `ClientRepository.findAllByFreelancerId` |
| HU-09 | 1. Creación exitosa de proyecto | `Hu09CrearProyectoTest.creacionExitosa` | `Project.create` (nace `PENDIENTE`) |
| HU-09 | 2. Proyecto sin cliente | `Hu09CrearProyectoTest.proyectoSinCliente` | `Project.create` |
| HU-09 | 3. Fechas inconsistentes | `Hu09CrearProyectoTest.fechasInconsistentes` | `Project.create` + `ck_proyectos_fechas` |
| HU-09 | 4. Proyecto sin nombre | `Hu09CrearProyectoTest.proyectoSinNombre` | `Project.create` |
| HU-09 | 5. Cliente de otro usuario | `Hu09CrearProyectoTest.clienteDeOtroUsuario` | `ExternalCrmService` → `CrmContextFacade` (404) |
| HU-09 | 6. Fechas de inicio y fin iguales | `Hu09CrearProyectoTest.fechasIguales` | `Project.create` |
| HU-10 | 1. Listado de proyectos | `Hu10ListarProyectosTest.listadoDeProyectos` | `ProjectQueryServiceImpl` + `ProjectView` |
| HU-10 | 2. Filtro por estado | `Hu10ListarProyectosTest.filtroPorEstado` | `ProjectStatusFilter` |
| HU-10 | 3. Filtro sin resultados | `Hu10ListarProyectosTest.filtroSinResultados` | Lista vacía (el frontend muestra el aviso) |
| HU-10 | 4. Ocultamiento de proyectos ajenos | `Hu10ListarProyectosTest.ocultamientoDeProyectosAjenos` | `ProjectRepository.findAllByFreelancerId` |
| HU-10 | 5. Filtro Todos | `Hu10ListarProyectosTest.filtroTodos` | `ProjectStatusFilter.ALL` |
| HU-10 | 6. Filtro con estado no previsto | `Hu10ListarProyectosTest.filtroConEstadoNoPrevisto` | `ProjectStatusFilter` (400) |
| HU-15 | 1. Registro exitoso de entregable | `Hu15RegistrarEntregableTest.registroExitoso` | `Project.registerDeliverable` |
| HU-15 | 2. Entregable sin fecha | `Hu15RegistrarEntregableTest.entregableSinFecha` | `Deliverable.register` |
| HU-15 | 3. Fecha anterior al inicio | `Hu15RegistrarEntregableTest.fechaAnteriorAlInicio` | `Deliverable.register` |
| HU-15 | 4. Entregable sin título | `Hu15RegistrarEntregableTest.entregableSinTitulo` | `Deliverable.register` |
| HU-17 | 1. Lista de pendientes ordenada | `Hu17EntregablesPendientesTest.listaOrdenada` | `DeliverableQueryServiceImpl` |
| HU-17 | 2. Sin entregables pendientes | `Hu17EntregablesPendientesTest.sinPendientes` | Lista vacía (el frontend muestra el aviso) |
| HU-17 | 3. Protección de pendientes ajenos | `Hu17EntregablesPendientesTest.proteccionDePendientesAjenos` | Solo proyectos del freelancer |
| HU-17 | 4. Exclusión de completados | `Hu17EntregablesPendientesTest.exclusionDeCompletados` | `findAllPendingByProjectIds` |
| HU-12 (extra) | 1. Cambio de estado exitoso | `Hu12EstadoProyectoTest.cambioExitoso` | `Project.changeStatus` |
| HU-12 (extra) | 2. Finalizar con entregables pendientes | `Hu12EstadoProyectoTest.finalizarConPendientes` | `Project.changeStatus` (409) |
| HU-12 (extra) | 3. Finalización con todo entregado | `Hu12EstadoProyectoTest.finalizarConTodoEntregado` | `Project.changeStatus` |
| HU-12 (extra) | 4. Estado ajeno al catálogo | `Hu12EstadoProyectoTest.estadoAjenoAlCatalogo` | `ProjectStatus.fromCatalog` (400) |

Pruebas adicionales:
- Seguridad: cerrar sesión invalida el token (`Hu02IniciarSesionTest`), proyectos ajenos responden 404 (`Hu10`, `Hu15`, `Hu12`), CORS (`CorsTest`).
- Dominio sin Spring: `UserTest`, `SessionTest`, `ClientTest`, `ProjectTest`, `DeliverableTest`.
- Arquitectura (ArchUnit): `ArchitectureTest`.

## Resultado

| Fecha | Quién ejecutó | Comando | Resultado |
|-------|---------------|---------|-----------|
| _(completar)_ | _(completar)_ | `mvnw.cmd test` | _(completar: debe decir "Tests run: 86, Failures: 0")_ |
