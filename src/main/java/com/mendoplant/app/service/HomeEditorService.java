package com.mendoplant.app.service;

import com.mendoplant.app.dto.CategoriaCarruselDTO;
import com.mendoplant.app.model.HomeCategoria;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface HomeEditorService {

    List<String> CLAVES_TEXTO = List.of(
            "HOME_TAGLINE",
            "HOME_TAGLINE_FONT_SIZE",
            "HOME_TAGLINE_SUB",
            "HOME_TAGLINE_SUB_FONT_SIZE",
            "HOME_TAG_ROW_1",
            "HOME_TAG_ROW_2",
            "HOME_TAG_ROW_3",
            "HOME_SECTION_RESULTADO",
            "HOME_SECTION_OFERTAS",
            "HOME_SECTION_COMBOS",
            "HOME_SECTION_PROMOCIONES",
            "HOME_PROMO_ETIQUETA",
            "HOME_CONTADOR_TEXTO",
            "HOME_CONTADOR_COLOR",
            "HOME_BACKGROUND"
    );

    Map<String, String> textos();

    void guardarTextos(Map<String, String> valores);

    String fondoActual();

    List<String> fondosDisponibles();

    String guardarFondo(MultipartFile archivo);

    List<CategoriaCarruselDTO> categoriasCarrusel();

    HomeCategoria guardarCategoria(Long id, String nombre, Integer orden, List<Long> plantaIds);

    void eliminarCategoria(Long id);
}
