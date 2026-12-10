package com.mendoplant.app.model;

/**
 * Alcance de aplicación de una Promocion:
 * TODAS = todos los productos (puede combinarse con el filtro por clima),
 * CATEGORIA = productos de una categoría puntual,
 * PLANTAS = plantas que tengan la etiqueta elegida (o, por compatibilidad,
 *           las plantas listadas en promocion_plantas),
 * MACETAS / SOPORTES / SUSTRATOS = productos de ese tipo que tengan la
 *           etiqueta elegida.
 */
public enum TipoAplicacion {
    TODAS("Todas"),
    CATEGORIA("Categoría"),
    PLANTAS("Plantas"),
    MACETAS("Macetas"),
    SOPORTES("Soportes"),
    SUSTRATOS("Sustratos");

    private final String etiqueta;

    TipoAplicacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** ¿Este alcance se resuelve por categoría de etiqueta + etiqueta específica? */
    public boolean esPorEtiqueta() {
        return this == PLANTAS || this == MACETAS || this == SOPORTES || this == SUSTRATOS;
    }
}
