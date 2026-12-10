package com.mendoplant.app.dto;

import com.mendoplant.app.model.Plant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Sección de la portada con su identificador, título y plantas. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeccionCatalogoDTO {
    private Long id;
    private String titulo;
    private List<Plant> plantas;

    public SeccionCatalogoDTO(String titulo, List<Plant> plantas) {
        this.titulo = titulo;
        this.plantas = plantas;
    }
}
