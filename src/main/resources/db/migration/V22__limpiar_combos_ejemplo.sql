-- Deja el catálogo de combos vacío para poder crear combos propios desde
-- /dashboard/promociones/crear-combos. Incluye los combos de ejemplo de V2 y
-- los creados desde el dashboard.
--
-- Se usa baja lógica (activo = 0) en lugar de DELETE porque existen órdenes,
-- favoritos y carritos que referencian combos; el proyecto preserva así el
-- historial. La home y el formulario de creación filtran por activo = true.

UPDATE plantas
SET activo = 0
WHERE es_combo = 1;
