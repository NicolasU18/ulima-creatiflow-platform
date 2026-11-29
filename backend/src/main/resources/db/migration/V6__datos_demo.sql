-- Datos de demostración (los mismos del frontend). Dos freelancers para mostrar el aislamiento de datos.
--   demo@creatiflow.pe / Clave2026   (clientes, proyectos y entregables)
--   otro@creatiflow.pe / Clave2026   (segundo freelancer)
-- La contraseña se guarda como hash BCrypt de "Clave2026", nunca en texto legible.
-- Los ids los asigna la base de datos; por eso las filas relacionadas se buscan por correo o nombre.

INSERT INTO usuarios (nombre, correo, password_hash, created_at, updated_at) VALUES
    ('Ana Torres', 'demo@creatiflow.pe', '$2a$10$gxwX4EzQ.LM.14HoR9sh4.WSMn9apZ35ukBqwFUTjTnx08.xNiz7y', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Luis Ramos', 'otro@creatiflow.pe', '$2a$10$gxwX4EzQ.LM.14HoR9sh4.WSMn9apZ35ukBqwFUTjTnx08.xNiz7y', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO clientes (usuario_id, nombre, empresa, correo, telefono, notas, created_at, updated_at)
SELECT u.id, c.nombre, c.empresa, c.correo, c.telefono, c.notas, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM usuarios u
JOIN (VALUES
    (1, 'demo@creatiflow.pe', 'Estudio Luna', 'Estudio Luna SAC', 'contacto@estudioluna.pe', '987 654 321', 'Preferencia de contacto por correo'),
    (2, 'demo@creatiflow.pe', 'Café Andino', 'Café Andino', 'hola@cafe.pe', '986 123 456', NULL),
    (3, 'demo@creatiflow.pe', 'Taller Quipu', 'Quipu Textiles EIRL', NULL, '945 111 222', NULL),
    (4, 'otro@creatiflow.pe', 'Panadería Sol', 'Sol del Norte SAC', 'ventas@sol.pe', NULL, NULL)
) AS c (n, dueno, nombre, empresa, correo, telefono, notas) ON u.correo = c.dueno
ORDER BY c.n;

INSERT INTO proyectos (usuario_id, cliente_id, nombre, descripcion, fecha_inicio, fecha_fin, estado, created_at, updated_at)
SELECT cl.usuario_id, cl.id, p.nombre, p.descripcion, CAST(p.inicio AS DATE), CAST(p.fin AS DATE), p.estado, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM clientes cl
JOIN (VALUES
    (1, 'Estudio Luna', 'Identidad visual', 'Logotipo, paleta y manual de marca', '2026-10-12', '2026-10-30', 'EN_CURSO'),
    (2, 'Café Andino', 'Campaña digital', 'Piezas para redes sociales', '2026-11-01', '2026-11-15', 'PENDIENTE'),
    (3, 'Taller Quipu', 'Sesión fotográfica de producto', 'Fotos para catálogo', '2026-10-20', '2026-11-10', 'EN_CURSO'),
    (4, 'Café Andino', 'Brochure institucional', 'Listo para finalizar: su único entregable ya se entregó', '2026-09-01', '2026-09-30', 'EN_CURSO'),
    (5, 'Panadería Sol', 'Rediseño de empaque', NULL, '2026-10-01', '2026-12-01', 'PENDIENTE')
) AS p (n, cliente, nombre, descripcion, inicio, fin, estado) ON cl.nombre = p.cliente
ORDER BY p.n;

INSERT INTO entregables (proyecto_id, titulo, fecha_entrega, estado, fecha_marcado, created_at, updated_at)
SELECT pr.id, e.titulo, CAST(e.fecha AS DATE), e.estado, CAST(e.marcado AS DATE), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM proyectos pr
JOIN (VALUES
    (1, 'Identidad visual', 'Propuesta de logotipo', '2026-10-20', 'PENDIENTE', NULL),
    (2, 'Identidad visual', 'Bocetos aprobados', '2026-10-15', 'PENDIENTE', NULL),
    (3, 'Identidad visual', 'Paleta y tipografías', '2026-10-14', 'ENTREGADO', '2026-10-14'),
    (4, 'Sesión fotográfica de producto', 'Fotos editadas (20)', '2026-11-05', 'PENDIENTE', NULL),
    (5, 'Campaña digital', 'Piezas para redes', '2026-11-15', 'PENDIENTE', NULL),
    (6, 'Brochure institucional', 'Brochure impreso', '2026-09-25', 'ENTREGADO', '2026-09-25'),
    (7, 'Rediseño de empaque', 'Mockup de empaque', '2026-10-25', 'PENDIENTE', NULL)
) AS e (n, proyecto, titulo, fecha, estado, marcado) ON pr.nombre = e.proyecto
ORDER BY e.n;
