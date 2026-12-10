package com.mendoplant.app.model;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Categoría de etiqueta seleccionable en una promoción por etiqueta
 * (por ejemplo "Ambiente", "Cuidado" o "Tipo de maceta").
 * <p>
 * Cada categoría sabe a qué alcances aplica, para que en el formulario solo
 * se ofrezcan las etiquetas coherentes con el tipo de producto elegido.
 */
public enum CategoriaEtiqueta {

    AMBIENTE("Ambiente", TipoAplicacion.PLANTAS),
    CUIDADO("Cuidado", TipoAplicacion.PLANTAS),
    TAMANO("Tamaño", TipoAplicacion.PLANTAS, TipoAplicacion.MACETAS, TipoAplicacion.SOPORTES),
    LUZ("Luz", TipoAplicacion.PLANTAS),
    CLIMA("Clima", TipoAplicacion.PLANTAS),
    TIPO_PLANTA("Tipo de planta", TipoAplicacion.PLANTAS),
    TIPO_MACETA("Tipo de maceta", TipoAplicacion.MACETAS),
    TIPO_SUSTRATO("Tipo de sustrato", TipoAplicacion.SUSTRATOS),
    TIPO_ACCESORIO("Tipo de accesorio", TipoAplicacion.SOPORTES);

    private final String etiqueta;
    private final Set<TipoAplicacion> alcances;

    CategoriaEtiqueta(String etiqueta, TipoAplicacion... alcances) {
        this.etiqueta = etiqueta;
        this.alcances = EnumSet.copyOf(Arrays.asList(alcances));
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean aplicaA(TipoAplicacion alcance) {
        return alcance != null && alcances.contains(alcance);
    }

    /** Alcances separados por coma, usados por el formulario para filtrar opciones. */
    public String getAlcancesCsv() {
        return alcances.stream().map(Enum::name).collect(Collectors.joining(","));
    }
}
