-- Promociones por etiqueta: categoría de etiqueta + valor concreto.
-- Se usan para los alcances PLANTAS, MACETAS, SOPORTES y SUSTRATOS.
ALTER TABLE promociones
    ADD COLUMN etiqueta_categoria VARCHAR(30) NULL AFTER clima,
    ADD COLUMN etiqueta_valor VARCHAR(40) NULL AFTER etiqueta_categoria;
