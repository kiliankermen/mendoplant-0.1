package com.mendoplant.app.controller;

import com.mendoplant.app.dto.PlantFilterDTO;
import com.mendoplant.app.dto.SeccionCatalogoDTO;
import com.mendoplant.app.model.*;
import com.mendoplant.app.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Portada / tienda principal: buscador con filtros, categorías, promociones,
 * ofertas del día, carruseles por sección y combos.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PlantService plantService;
    private final CategoryService categoryService;
    private final PromocionService promocionService;
    private final SiteConfigService siteConfigService;
    private final HomeEditorService homeEditorService;
    private final FiltrosResumenUtil filtrosResumenUtil;
    private final GruposMultiplesBuilder gruposMultiplesBuilder;

    /** Slugs de promoción estáticos soportados como filtro (la "primavera" ahora es una promo de BD). */
    private static final Map<String, String> PROMOS_SOPORTADAS = Map.of(
            "combos", "Combos que arman jardín",
            "oferta-dia", "Oferta del día"
    );

    private boolean esPromoValida(String promo) {
        if (promo == null) {
            return false;
        }
        return PROMOS_SOPORTADAS.containsKey(promo) || promo.startsWith("promocion-");
    }

    @GetMapping("/")
    public String home(@ModelAttribute("filtro") PlantFilterDTO filtro,
                       @RequestParam(value = "seccion", required = false) String seccion,
                       @RequestParam(value = "promo", required = false) String promo,
                       Model model) {

        aplicarSeccion(seccion, filtro);

        boolean buscadorActivo = tieneFiltrosBuscador(filtro);
        boolean promoActivo = esPromoValida(promo);
        if (promoActivo && "combos".equals(promo)) {
            filtro.setIncluirCombos(true);
        }

        // La portada muestra por defecto la categoría "Plantas" SOLO cuando no hay
        // ninguna búsqueda/filtro ni promo activa. Si el usuario busca por texto
        // (p. ej. "Palmera"), no se restringe a una categoría: se ve todo, incluidas
        // las plantas de otras categorías (Interior, etc.).
        if (filtro.getCategoriaId() == null && !buscadorActivo && !promoActivo) {
            categoryService.listarActivas().stream()
                    .filter(c -> c.getNombre().equalsIgnoreCase("Plantas"))
                    .findFirst()
                    .ifPresent(c -> filtro.setCategoriaId(c.getId()));
        }

        List<Plant> plantas = plantService.buscarCatalogoOrdenado(filtro, filtro.getOrden());
        if (promoActivo) {
            plantas = filtradasPorPromo(plantas, promo);
        }

        boolean filtroActivo = buscadorActivo || promoActivo;

        model.addAttribute("plantas", plantas);
        model.addAttribute("totalProductos", plantas.size());
        model.addAttribute("seccionActiva", seccion != null ? seccion : "plantas");
        model.addAttribute("filtro", filtro);
        model.addAttribute("orden", filtro.getOrden());
        model.addAttribute("filtroActivo", filtroActivo);
        model.addAttribute("promoActivo", promoActivo);
        model.addAttribute("promoParam", promo);
        if (filtroActivo) {
            model.addAttribute("filtrosResumen", construirResumen(filtro, promo, promoActivo));
        }

        // Combos de los filtros
        model.addAttribute("categorias", categoryService.listarActivas());
        model.addAttribute("gruposFiltro", gruposMultiplesBuilder.gruposFiltro(filtro));

        // Carrusel de promociones
        model.addAttribute("promos", promocionService.promocionesActivas());

        // Ofertas del día
        List<Plant> ofertasDia = promocionService.ofertasDelDia();
        model.addAttribute("ofertasDia", ofertasDia);
        model.addAttribute("ofertaRebaja", ofertasDia.isEmpty() ? null : ofertasDia.get(0));
        List<Plant> combos = plantService.buscarCombos();
        model.addAttribute("ofertaCombo", combos.isEmpty() ? null : combos.get(0));
        model.addAttribute("combos", combos);

        // Secciones de la portada
        model.addAttribute("secciones", armarSecciones());
        model.addAttribute("homeTextos", homeEditorService.textos());
        model.addAttribute("backgroundUrl", homeEditorService.fondoActual());
        model.addAttribute("modoEdicion", false);

        return "home";
    }

    @GetMapping("/terminos")
    public String terminos(Model model) {
        String texto = siteConfigService.obtener("TERMS_CONDITIONS", "");
        model.addAttribute("terminos", texto == null ? "" : texto);
        model.addAttribute("bloques", parsearTerminos(texto));
        return "terminos";
    }

    @GetMapping("/privacidad")
    public String privacidad() {
        return "privacidad";
    }

    @GetMapping("/datos-empresa")
    public String datosEmpresa() {
        return "datos-empresa";
    }

    private List<TerminosBloque> parsearTerminos(String texto) {
        List<TerminosBloque> bloques = new ArrayList<>();
        List<String> items = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return bloques;
        }
        for (String linea : texto.replace("\r\n", "\n").replace("\r", "\n").split("\n")) {
            String limpia = linea.trim();
            if (limpia.isEmpty()) {
                continue;
            }
            if (limpia.startsWith("- ")) {
                items.add(formatearInline(limpia.substring(2).trim()));
                continue;
            }
            volcarLista(bloques, items);
            if (limpia.startsWith("### ")) {
                bloques.add(new TerminosBloque("subtitulo", formatearInline(limpia.substring(4).trim())));
            } else if (limpia.startsWith("## ")) {
                bloques.add(new TerminosBloque("titulo", formatearInline(limpia.substring(3).trim())));
            } else {
                bloques.add(new TerminosBloque("parrafo", formatearInline(limpia)));
            }
        }
        volcarLista(bloques, items);
        return bloques;
    }

    private void volcarLista(List<TerminosBloque> bloques, List<String> items) {
        if (items.isEmpty()) {
            return;
        }
        String html = items.stream().map(item -> "<li>" + item + "</li>").reduce("", String::concat);
        bloques.add(new TerminosBloque("lista", html));
        items.clear();
    }

    private String formatearInline(String texto) {
        String seguro = HtmlUtils.htmlEscape(texto)
                .replace("http://localhost:8080/", "https://plantfinder/")
                .replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>")
                .replaceAll("\\[([^\\]]+)\\]\\((https?://[^\\s)]+)\\)",
                        "<a href=\"$2\" target=\"_blank\" rel=\"noopener noreferrer\">$1</a>");
        return seguro;
    }

    public record TerminosBloque(String tipo, String texto) {
    }

    private void aplicarSeccion(String seccion, PlantFilterDTO filtro) {
        if (seccion == null || "plantas".equals(seccion)) {
            return;
        }
        for (Category cat : categoryService.listarActivas()) {
            if (cat.getNombre().equalsIgnoreCase(seccion)) {
                filtro.setCategoriaId(cat.getId());
                return;
            }
        }
    }

    private List<SeccionCatalogoDTO> armarSecciones() {
        return homeEditorService.categoriasCarrusel().stream()
                .map(categoria -> SeccionCatalogoDTO.builder()
                        .id(categoria.getId())
                        .titulo(categoria.getNombre())
                        .plantas(categoria.getPlantas())
                        .build())
                .toList();
    }

    private boolean tieneFiltrosBuscador(PlantFilterDTO filtro) {
        return filtro != null && (
                tieneValores(filtro.getAmbientes())
                || tieneValores(filtro.getClimas())
                || tieneValores(filtro.getNivelesCuidado())
                || tieneValores(filtro.getTiposPlanta())
                || tieneValores(filtro.getLuces())
                || tieneValores(filtro.getTamanos())
                || tieneValores(filtro.getTiposSustrato())
                || tieneValores(filtro.getTiposMaceta())
                || tieneValores(filtro.getTiposAccesorio())
                || filtro.getPrecioMin() != null
                || filtro.getPrecioMax() != null
                || (filtro.getTexto() != null && !filtro.getTexto().isBlank()));
    }

    private boolean tieneValores(Set<?> valores) {
        return valores != null && !valores.isEmpty();
    }

    private List<Plant> filtradasPorPromo(List<Plant> plantas, String slug) {
        return promocionService.filtrarPorPromo(slug, plantas);
    }

    private String construirResumen(PlantFilterDTO filtro, String promo, boolean promoActivo) {
        List<String> partes = new ArrayList<>();
        if (promoActivo && promo != null) {
            partes.add(promocionService.tituloPromo(promo));
        }
        String detalle = filtrosResumenUtil.resumen(filtro);
        if (!"filtros aplicados".equals(detalle)) {
            partes.add(detalle);
        }
        return partes.isEmpty() ? "filtros aplicados" : String.join(", ", partes);
    }

}