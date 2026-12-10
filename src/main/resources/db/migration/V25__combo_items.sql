CREATE TABLE combo_items (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    combo_id  BIGINT NOT NULL,
    planta_id BIGINT NOT NULL,
    orden     INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uq_combo_items (combo_id, planta_id),
    KEY idx_combo_items_combo (combo_id),
    KEY idx_combo_items_planta (planta_id),
    CONSTRAINT fk_combo_items_combo FOREIGN KEY (combo_id) REFERENCES plantas (id) ON DELETE CASCADE,
    CONSTRAINT fk_combo_items_planta FOREIGN KEY (planta_id) REFERENCES plantas (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO combo_items (combo_id, planta_id, orden)
SELECT 119, p.id, t.orden
FROM (
    SELECT 117 AS id, 0 AS orden
    UNION ALL SELECT 90, 1
    UNION ALL SELECT 92, 2
    UNION ALL SELECT 4, 3
) t
JOIN plantas p ON p.id = t.id
WHERE EXISTS (SELECT 1 FROM plantas c WHERE c.id = 119 AND c.es_combo = 1);
