INSERT INTO site_config (clave, valor, created_by, created_at)
VALUES ('HOME_TAGLINE_FONT_SIZE', '40', 'seed', NOW()),
       ('HOME_TAGLINE_SUB_FONT_SIZE', '22', 'seed', NOW())
ON DUPLICATE KEY UPDATE clave = clave;
