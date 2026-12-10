-- Corrige el orden de las relaciones del carrusel: @OrderColumn espera índices desde 0.
UPDATE home_categoria_plantas SET orden = orden - 1 WHERE orden > 0;
