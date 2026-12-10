package com.mendoplant.app.dto;

import com.mendoplant.app.model.Plant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaCarruselDTO {
    private Long id;
    private String nombre;
    private Integer orden;
    private boolean activa;
    private List<Plant> plantas;
}
