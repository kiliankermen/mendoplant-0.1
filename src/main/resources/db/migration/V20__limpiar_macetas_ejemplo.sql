-- Deja el catálogo de Macetas vacío para poder cargar macetas propias desde
-- el dashboard. Las macetas de ejemplo vienen de V2 y V7; también se dan de
-- baja las publicaciones de prueba creadas desde la dashboard.
--
-- Se usa baja lógica (activo = 0) en lugar de DELETE porque existe una orden
-- completada que referencia a una de estas macetas y el proyecto preserva
-- así el historial de ventas. El catálogo filtra por activo = true.

UPDATE plantas p
JOIN categorias c ON c.id = p.categoria_id
SET p.activo = 0
WHERE c.nombre = 'Macetas';
