-- Editor de inicio: textos, fondos, carruseles editables y varias plantas por día de oferta.
CREATE TABLE home_categorias (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    nombre   VARCHAR(150) NOT NULL,
    orden    INT          NOT NULL DEFAULT 0,
    activa   TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uq_home_categorias_nombre (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE home_categoria_plantas (
    categoria_id BIGINT NOT NULL,
    planta_id    BIGINT NOT NULL,
    orden        INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (categoria_id, planta_id),
    KEY idx_home_categoria_plantas_planta (planta_id),
    CONSTRAINT fk_home_cat_planta_categoria FOREIGN KEY (categoria_id) REFERENCES home_categorias (id) ON DELETE CASCADE,
    CONSTRAINT fk_home_cat_planta_planta FOREIGN KEY (planta_id) REFERENCES plantas (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO site_config (clave, valor, created_by, created_at) VALUES
('HOME_TAGLINE', 'Donde las plantas elijen a sus dueños', 'seed', NOW()),
('HOME_TAGLINE_SUB', 'Somos una tienda online especializada en plantas para darle vida y personalidad a cada espacio.', 'seed', NOW()),
('HOME_TAG_ROW_1', 'Las plantas aportan vida, color y frescura a cualquier espacio. Hay una planta ideal para cada rincón de tu hogar: encontrá¡ la que mejor decore tu casa y llenalo de vida.', 'seed', NOW()),
('HOME_TAG_ROW_2', 'La maceta no es un simple contenedor: determina el crecimiento, la salud y la estética de tu planta. Elige la que combine estilo y funcionalidad para que luzca perfecta.', 'seed', NOW()),
('HOME_TAG_ROW_3', 'Un buen soporte realza tu planta y convierte tu rincón favorito en un punto focal elegante. La estética de cada soporte completa la decoración de tu hogar.', 'seed', NOW()),
('HOME_SECTION_RESULTADO', 'Resultado', 'seed', NOW()),
('HOME_SECTION_OFERTAS', 'Ofertas del día', 'seed', NOW()),
('HOME_SECTION_COMBOS', 'Combos', 'seed', NOW()),
('HOME_SECTION_PROMOCIONES', 'Promociones activas', 'seed', NOW()),
('HOME_CONTADOR_TEXTO', 'La oferta se renueva en', 'seed', NOW()),
('HOME_CONTADOR_COLOR', '#ffffff', 'seed', NOW()),
('HOME_BACKGROUND', '/images/backgrounds/background.jpg', 'seed', NOW())
ON DUPLICATE KEY UPDATE clave = clave;

INSERT INTO home_categorias (id, nombre, orden, activa) VALUES
(1, 'Plantas de interior', 1, 1),
(2, 'Plantas de exterior', 2, 1),
(3, 'Cactus', 3, 1),
(4, 'Suculentas', 4, 1),
(5, 'Helechos', 5, 1),
(6, 'Flores', 6, 1),
(7, 'Árboles', 7, 1),
(8, 'Enredaderas', 8, 1),
(9, 'Palmeras', 9, 1),
(10, 'Orquídeas', 10, 1),
(11, 'Aromáticas y hierbas', 11, 1),
(12, 'Tréboles', 12, 1),
(13, 'Arbustos', 13, 1),
(14, 'Tropicales', 14, 1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), orden = VALUES(orden), activa = 1;

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_ambiente pa ON pa.planta_id = p.id AND pa.valor = 'INTERIOR'
WHERE c.nombre = 'Plantas de interior';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_ambiente pa ON pa.planta_id = p.id AND pa.valor = 'EXTERIOR'
WHERE c.nombre = 'Plantas de exterior';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'CACTUS'
WHERE c.nombre = 'Cactus';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'SUCULENTA'
WHERE c.nombre = 'Suculentas';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'HELECHO'
WHERE c.nombre = 'Helechos';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'FLOR'
WHERE c.nombre = 'Flores';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'ARBOL'
WHERE c.nombre = 'Árboles';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'ENREDADERA'
WHERE c.nombre = 'Enredaderas';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'PALMERA'
WHERE c.nombre = 'Palmeras';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'ORQUIDEA'
WHERE c.nombre = 'Orquídeas';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'AROMATICA'
WHERE c.nombre = 'Aromáticas y hierbas';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'TREBOL'
WHERE c.nombre = 'Tréboles';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'ARBUSTO'
WHERE c.nombre = 'Arbustos';

INSERT IGNORE INTO home_categoria_plantas (categoria_id, planta_id, orden)
SELECT c.id, p.id, ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY p.id)
FROM home_categorias c
JOIN plantas p ON p.activo = 1 AND p.es_combo = 0
JOIN plantas_tipo_planta pt ON pt.planta_id = p.id AND pt.valor = 'TROPICAL'
WHERE c.nombre = 'Tropicales';

ALTER TABLE home_categorias AUTO_INCREMENT = 15;

ALTER TABLE ofertas_dia DROP INDEX uq_ofertas_dia_semana;
ALTER TABLE ofertas_dia ADD UNIQUE KEY uq_ofertas_dia_planta (dia_semana, planta_id);
