DROP TEMPORARY TABLE IF EXISTS tmp_mp_rosal_a_borrar;
CREATE TEMPORARY TABLE tmp_mp_rosal_a_borrar (id BIGINT PRIMARY KEY);

INSERT INTO tmp_mp_rosal_a_borrar (id)
SELECT id
FROM plantas
WHERE nombre_comun = 'Rosal trepador'
  AND nombre_cientifico = 'Rosa spp.';

DROP TEMPORARY TABLE IF EXISTS tmp_mp_ordenes_afectadas_rosal;
CREATE TEMPORARY TABLE tmp_mp_ordenes_afectadas_rosal (id BIGINT PRIMARY KEY);

INSERT INTO tmp_mp_ordenes_afectadas_rosal (id)
SELECT DISTINCT oi.orden_id
FROM orden_items oi
JOIN tmp_mp_rosal_a_borrar b ON b.id = oi.planta_id;

DELETE FROM carrito_item WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM wishlist WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM promocion_plantas WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM notificaciones WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM guias_cuidado WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM ofertas_dia WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);
DELETE FROM orden_items WHERE planta_id IN (SELECT id FROM tmp_mp_rosal_a_borrar);

UPDATE ordenes o
JOIN tmp_mp_ordenes_afectadas_rosal t ON t.id = o.id
LEFT JOIN envios e ON e.orden_id = o.id
SET o.total = COALESCE((SELECT SUM(oi.cantidad * oi.precio_unitario)
                        FROM orden_items oi
                        WHERE oi.orden_id = o.id), 0)
              + COALESCE(e.costo, 0);

UPDATE facturas f
JOIN tmp_mp_ordenes_afectadas_rosal t ON t.id = f.orden_id
JOIN ordenes o ON o.id = t.id
SET f.total = o.total,
    f.subtotal = CASE WHEN UPPER(f.letra) = 'A'
                      THEN ROUND(o.total / 1.21, 2) ELSE o.total END,
    f.iva = CASE WHEN UPPER(f.letra) = 'A'
                 THEN o.total - ROUND(o.total / 1.21, 2) ELSE 0 END;

DELETE FROM plantas WHERE id IN (SELECT id FROM tmp_mp_rosal_a_borrar);

DROP TEMPORARY TABLE IF EXISTS tmp_mp_ordenes_afectadas_rosal;
DROP TEMPORARY TABLE IF EXISTS tmp_mp_rosal_a_borrar;
