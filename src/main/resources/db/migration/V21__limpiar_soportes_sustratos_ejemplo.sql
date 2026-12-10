-- Deja los catálogos de Soportes y Sustratos vacíos para poder cargar
-- productos propios desde el dashboard. Los ejemplos vienen de V2.
--
-- Se usa baja lógica (activo = 0) en lugar de DELETE porque existen órdenes
-- completadas que referencian a estos productos y el proyecto preserva así
-- el historial de ventas. El catálogo filtra por activo = true.

UPDATE plantas p
JOIN categorias c ON c.id = p.categoria_id
SET p.activo = 0
WHERE c.nombre IN ('Soportes', 'Sustratos');
