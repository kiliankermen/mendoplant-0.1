INSERT INTO site_config (clave, valor, created_by, created_at)
VALUES ('ENVIO_TARIFA_PLANA', '5000', 'seed', NOW())
ON DUPLICATE KEY UPDATE valor = VALUES(valor);
