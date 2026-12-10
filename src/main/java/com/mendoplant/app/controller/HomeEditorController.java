package com.mendoplant.app.controller;

import com.mendoplant.app.dto.PlantFilterDTO;
import com.mendoplant.app.model.OfertaDia;
import com.mendoplant.app.model.Plant;
import com.mendoplant.app.service.HomeEditorService;
import com.mendoplant.app.service.PlantService;
import com.mendoplant.app.service.PromocionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeEditorController {

    private final HomeController homeController;
    private final HomeEditorService homeEditorService;
    private final PromocionService promocionService;
    private final PlantService plantService;

    @GetMapping("/editar/inicio")
    public String editar(@ModelAttribute("filtro") PlantFilterDTO filtro,
                         @RequestParam(value = "seccion", required = false) String seccion,
                         @RequestParam(value = "promo", required = false) String promo,
                         Model model) {
        homeController.home(filtro, seccion, promo, model);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("fondos", homeEditorService.fondosDisponibles());
        model.addAttribute("plantasEditor", plantService.buscarConFiltros(null));
        model.addAttribute("diasSemana", diasSemana());
        model.addAttribute("ofertasPorDia", ofertasPorDia());
        model.addAttribute("ofertasPorcentaje", porcentajesPorDia());
        return "home";
    }

    @PostMapping("/editar/inicio/guardar")
    public String guardar(@RequestParam MultiValueMap<String, String> params,
                          @RequestParam(value = "archivoFondo", required = false) MultipartFile archivoFondo,
                          RedirectAttributes redirect) {
        Map<String, String> textos = new HashMap<>();
        for (String clave : HomeEditorService.CLAVES_TEXTO) {
            if (params.containsKey(clave)) {
                textos.put(clave, params.getFirst(clave));
            }
        }
        if (archivoFondo != null && !archivoFondo.isEmpty()) {
            textos.put("HOME_BACKGROUND", homeEditorService.guardarFondo(archivoFondo));
        }
        homeEditorService.guardarTextos(textos);

        for (Long id : ids(params.get("categoriaEliminar"))) {
            homeEditorService.eliminarCategoria(id);
        }

        List<String> idsCategoria = params.getOrDefault("categoriaId", List.of());
        List<String> nombresCategoria = params.getOrDefault("categoriaNombre", List.of());
        int cantidad = Math.min(idsCategoria.size(), nombresCategoria.size());
        for (int i = 0; i < cantidad; i++) {
            Long id = idONull(idsCategoria.get(i));
            String clavePlantas = id == null ? "categoriaPlantas_nueva_" + i : "categoriaPlantas_" + id;
            homeEditorService.guardarCategoria(id, nombresCategoria.get(i), i,
                    ids(params.getOrDefault(clavePlantas, List.of())));
        }

        String nombreNueva = params.getFirst("categoriaNuevaNombre");
        if (nombreNueva != null && !nombreNueva.isBlank()) {
            homeEditorService.guardarCategoria(null, nombreNueva, cantidad,
                    ids(params.getOrDefault("categoriaNuevaPlantas", List.of())));
        }

        for (int dia = 1; dia <= 7; dia++) {
            List<Long> plantas = ids(params.getOrDefault("ofertaPlantas_" + dia, List.of()));
            String porcentaje = params.getFirst("ofertaPorcentaje_" + dia);
            BigDecimal pct = new BigDecimal(porcentaje == null || porcentaje.isBlank() ? "0" : porcentaje);
            promocionService.guardarOfertasDia(dia, plantas, pct, true);
        }

        redirect.addFlashAttribute("ok", true);
        return "redirect:/editar/inicio";
    }

    private Map<Integer, String> diasSemana() {
        Map<Integer, String> dias = new LinkedHashMap<>();
        String[] nombres = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        for (int i = 0; i < nombres.length; i++) {
            dias.put(i + 1, nombres[i]);
        }
        return dias;
    }

    private Map<Integer, List<Plant>> ofertasPorDia() {
        Map<Integer, List<Plant>> seleccionadas = new LinkedHashMap<>();
        for (int dia = 1; dia <= 7; dia++) {
            seleccionadas.put(dia, new ArrayList<>());
        }
        for (OfertaDia oferta : promocionService.listarOfertasDia()) {
            if (oferta.getPlanta() != null && oferta.getPlanta().getId() != null) {
                seleccionadas.get(oferta.getDiaSemana()).add(oferta.getPlanta());
            }
        }
        return seleccionadas;
    }

    private Map<Integer, BigDecimal> porcentajesPorDia() {
        Map<Integer, BigDecimal> porcentajes = new LinkedHashMap<>();
        for (int dia = 1; dia <= 7; dia++) {
            porcentajes.put(dia, BigDecimal.ZERO);
        }
        for (OfertaDia oferta : promocionService.listarOfertasDia()) {
            if (oferta.getPorcentaje() != null) {
                porcentajes.put(oferta.getDiaSemana(), oferta.getPorcentaje());
            }
        }
        return porcentajes;
    }

    private List<Long> ids(List<String> valores) {
        List<Long> resultado = new ArrayList<>();
        if (valores == null) {
            return resultado;
        }
        for (String valor : valores) {
            if (valor == null) continue;
            for (String parte : valor.split(",")) {
                Long id = idONull(parte);
                if (id != null) {
                    resultado.add(id);
                }
            }
        }
        return resultado;
    }

    private Long idONull(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
