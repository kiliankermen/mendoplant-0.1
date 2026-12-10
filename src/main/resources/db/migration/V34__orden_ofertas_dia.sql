ALTER TABLE ofertas_dia ADD COLUMN orden INT NOT NULL DEFAULT 0;
UPDATE ofertas_dia SET orden = id - 1;
