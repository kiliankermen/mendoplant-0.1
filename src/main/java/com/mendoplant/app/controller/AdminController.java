package com.mendoplant.app.controller;

import com.mendoplant.app.dto.BlogPostDTO;
import com.mendoplant.app.exception.BusinessException;
import com.mendoplant.app.model.*;
import com.mendoplant.app.repository.OrderItemRepository;
import com.mendoplant.app.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Panel de administración: categorías, tipos de sustrato/maceta (vía enums, ver nota abajo),
 * gestión de usuarios (roles / activación), blog y contenido del sitio (Home, Términos).
 *
 * Nota: TipoMaceta y TipoSustrato se modelan como Enum (según lo solicitado como alternativa
 * en la consigna) por simplicidad y consistencia de datos; por eso no llevan CRUD propio como
 * Category, que sí es una entidad administrable en base de datos.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CategoryService categoryService;
    private final UserService userService;
    private final BlogService blogService;
    private final SiteConfigService siteConfigService;
    private final PlantService plantService;
    private final OrderService orderService;
    private final EnvioService envioService;
    private final FacturaService facturaService;
    private final PagoService pagoService;
    private final PromocionService promocionService;
    private final OrderItemRepository orderItemRepository;

    private static final String[] MESES = {
            "ene", "feb", "mar", "abr", "may", "jun",
            "jul", "ago", "sep", "oct", "nov", "dic"
    };

    private static final List<String[]> RANGOS_DISPONIBLES = List.of(
            new String[]{"1m", "Último mes"},
            new String[]{"3m", "Últimos 3 meses"},
            new String[]{"6m", "Últimos 6 meses"},
            new String[]{"12m", "Últimos 12 meses"},
            new String[]{"2026", "Periodo 2026"}
    );

    private record RangoVentas(String clave, List<String> etiquetas,
                               List<BigDecimal> valores, List<Integer> cantidades) {
    }

    @GetMapping
    public String dashboard(@RequestParam(name = "rango", defaultValue = "6m") String rango,
                            Model model) {
        model.addAttribute("totalUsuarios", userService.listarTodos().size());
        model.addAttribute("totalCategorias", categoryService.listarTodas().size());
        model.addAttribute("totalPosts", blogService.listarTodos().size());
        model.addAttribute("totalPedidos", orderService.listarTodas().size());
        model.addAttribute("pedidosPendientes", orderService.contarPorEstado(EstadoOrden.PENDIENTE));
        model.addAttribute("pedidosCompletados", orderService.contarPorEstado(EstadoOrden.COMPLETADO));
        model.addAttribute("totalFacturas", facturaService.listarTodas().size());
        model.addAttribute("totalPromos", promocionService.contarPromocionesActivas());
        cargarResumenVentasAdmin(rango, model);
        return "admin/dashboard";
    }

    private void cargarResumenVentasAdmin(String rango, Model model) {
        Long filtroVentas = -1L;
        List<Plant> base = plantService.buscarConFiltros(null);

        Map<Long, Object[]> filas = new LinkedHashMap<>();
        for (Object[] fila : orderItemRepository.ventasPorProducto(filtroVentas)) {
            filas.put(((Number) fila[0]).longValue(), fila);
        }

        List<Map<String, Object>> productos = new ArrayList<>();
        for (Plant p : base) {
            Object[] fila = filas.get(p.getId());
            BigDecimal monto;
            int cantidad;
            if (fila != null) {
                monto = aBigDecimal(fila[3]);
                cantidad = ((Number) fila[4]).intValue();
            } else {
                cantidad = p.getVentas() == null ? 0 : p.getVentas();
                monto = (p.getPrecio() == null ? BigDecimal.ZERO : p.getPrecio())
                        .multiply(BigDecimal.valueOf(cantidad));
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("nombre", p.getNombreComun());
            item.put("imagenUrl", p.getImagenUrl());
            item.put("monto", monto);
            item.put("cantidad", cantidad);
            productos.add(item);
        }

        model.addAttribute("masGenero", productos.stream()
                .max(Comparator.comparing(p -> (BigDecimal) p.get("monto")))
                .orElse(null));
        model.addAttribute("masVendido", productos.stream()
                .max(Comparator.comparingInt(p -> (Integer) p.get("cantidad")))
                .orElse(null));
        model.addAttribute("menosVendido", productos.stream()
                .min(Comparator.comparingInt(p -> (Integer) p.get("cantidad")))
                .orElse(null));

        RangoVentas rv = resolverRango(rango, filtroVentas);
        model.addAttribute("chartLabels", rv.etiquetas());
        model.addAttribute("chartValues", rv.valores());
        model.addAttribute("chartCantidades", rv.cantidades());
        model.addAttribute("rangoSeleccionado", rv.clave());
        model.addAttribute("rangos", RANGOS_DISPONIBLES);
        model.addAttribute("totalProductosVentas", base.size());
    }

    // ---------------------------------------------------------------
    // Usuarios
    // ---------------------------------------------------------------
    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", userService.listarTodos());
        model.addAttribute("roles", Role.values());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable Long id, @RequestParam Role rol) {
        userService.cambiarRol(id, rol);
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo) {
        userService.cambiarEstado(id, activo);
        return "redirect:/admin/usuarios";
    }

    // ---------------------------------------------------------------
    // Blog
    // ---------------------------------------------------------------
    @GetMapping("/blog")
    public String blog(Model model) {
        model.addAttribute("posts", blogService.listarTodos());
        return "admin/blog";
    }

    @GetMapping("/blog/nueva")
    public String nuevoPostForm(Model model) {
        model.addAttribute("postDto", new BlogPostDTO());
        model.addAttribute("modoEdicion", false);
        return "admin/blog-form";
    }

    @PostMapping("/blog/nueva")
    public String crearPost(@Valid @ModelAttribute("postDto") BlogPostDTO dto, BindingResult result,
                             Principal principal, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", false);
            return "admin/blog-form";
        }
        Long autorId = userService.buscarPorEmail(principal.getName()).getId();
        blogService.crear(dto, autorId);
        return "redirect:/admin/blog";
    }

    @GetMapping("/blog/editar/{id}")
    public String editarPostForm(@PathVariable Long id, Model model) {
        BlogPost post = blogService.buscarPorId(id);
        BlogPostDTO dto = new BlogPostDTO(post.getId(), post.getTitulo(), post.getContenido(), post.getCategoria());
        model.addAttribute("postDto", dto);
        model.addAttribute("modoEdicion", true);
        return "admin/blog-form";
    }

    @PostMapping("/blog/editar/{id}")
    public String actualizarPost(@PathVariable Long id, @Valid @ModelAttribute("postDto") BlogPostDTO dto,
                                  BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", true);
            return "admin/blog-form";
        }
        blogService.actualizar(id, dto);
        return "redirect:/admin/blog";
    }

    @PostMapping("/blog/eliminar/{id}")
    public String eliminarPost(@PathVariable Long id) {
        blogService.eliminar(id);
        return "redirect:/admin/blog";
    }

    // ---------------------------------------------------------------
    // Guías de cuidado
    // ---------------------------------------------------------------
    @GetMapping("/guias")
    public String guias(Model model) {
        model.addAttribute("guias", blogService.listarGuias());
        model.addAttribute("guia", new CareGuide());
        model.addAttribute("plantas", plantService.destacadas());
        return "admin/guias";
    }

    @PostMapping("/guias")
    public String guardarGuia(@ModelAttribute CareGuide guia, @RequestParam(required = false) Long plantId) {
        if (plantId != null) {
            guia.setPlant(plantService.buscarPorId(plantId));
        } else {
            guia.setPlant(null);
        }
        blogService.guardarGuia(guia);
        return "redirect:/admin/guias";
    }

    @PostMapping("/guias/eliminar/{id}")
    public String eliminarGuia(@PathVariable Long id) {
        blogService.eliminarGuia(id);
        return "redirect:/admin/guias";
    }

    // ---------------------------------------------------------------
    // Términos y condiciones
    // ---------------------------------------------------------------
    @GetMapping("/terminos")
    public String terminos(Model model) {
        model.addAttribute("terminos", siteConfigService.obtener("TERMS_CONDITIONS", ""));
        return "admin/terminos";
    }

    @PostMapping("/terminos")
    public String guardarTerminos(@RequestParam(required = false, defaultValue = "") String terminos) {
        siteConfigService.guardar("TERMS_CONDITIONS", terminos);
        return "redirect:/admin/terminos";
    }

    /** Ruta antigua conservada como redirección. */
    @GetMapping("/contenido")
    public String contenidoRedirect() {
        return "redirect:/admin/terminos";
    }

    // ---------------------------------------------------------------
    // Pedidos (órdenes de compra)
    // ---------------------------------------------------------------
    @GetMapping("/ordenes")
    public String ordenes(Model model) {
        model.addAttribute("ordenes", orderService.listarTodas());
        model.addAttribute("estados", EstadoOrden.values());
        return "admin/ordenes";
    }

    @GetMapping("/ordenes/{id}")
    public String detalleOrden(@PathVariable Long id, Model model) {
        model.addAttribute("orden", orderService.buscarPorId(id));
        model.addAttribute("envio", envioService.buscarPorOrden(id));
        model.addAttribute("factura", facturaService.buscarPorOrden(id));
        model.addAttribute("estados", EstadoOrden.values());
        model.addAttribute("estadosEnvio", EstadoEnvio.values());
        return "admin/orden-detalle";
    }

    /** Cambia el estado de la orden (solo PENDIENTE -> CANCELADO desde el admin). */
    @PostMapping("/ordenes/{id}/estado")
    public String cambiarEstadoOrden(@PathVariable Long id, @RequestParam EstadoOrden estado) {
        orderService.cambiarEstado(id, estado);
        return "redirect:/admin/ordenes/" + id;
    }

    /** Actualiza el envío de la orden: estado de despacho, transportista y tracking. */
    @PostMapping("/ordenes/{id}/envio")
    public String actualizarEnvio(@PathVariable Long id, @RequestParam EstadoEnvio estado,
                                  @RequestParam(required = false) String transportista,
                                  @RequestParam(required = false) String tracking) {
        Envio envio = envioService.buscarPorOrden(id);
        if (envio != null) {
            envioService.actualizarEstado(envio.getId(), estado, transportista, tracking);
        }
        return "redirect:/admin/ordenes/" + id;
    }

    /** Re-consulta el estado del pago en Mercado Pago y actualiza la orden local. */
    @PostMapping("/ordenes/{id}/verificar-pago")
    public String verificarPago(@PathVariable Long id) {
        pagoService.verificarYActualizar(id);
        return "redirect:/admin/ordenes/" + id;
    }

    /** Reintenta emitir la factura de una orden pagada (si no se generó automáticamente). */
    @PostMapping("/ordenes/{id}/facturar")
    public String facturar(@PathVariable Long id) {
        facturaService.emitirPara(id);
        return "redirect:/admin/ordenes/" + id;
    }

    @PostMapping("/facturas/{id}/anular")
    public String anularFactura(@PathVariable Long id) {
        Factura factura = facturaService.buscarPorId(id);
        facturaService.anular(id);
        return "redirect:/admin/ordenes/" + factura.getOrden().getId();
    }

    // ---------------------------------------------------------------
    // Promociones por etiqueta (descuentos por porcentaje)
    // ---------------------------------------------------------------
    @GetMapping("/promociones-por-etiqueta")
    public String promociones(Model model) {
        model.addAttribute("promos", promocionService.listarPromociones());
        model.addAttribute("promo", new Promocion());
        cargarCombosPromo(model);
        return "admin/promociones";
    }

    /** Ruta antigua conservada como redirección. */
    @GetMapping("/promociones")
    public String promocionesRedirect() {
        return "redirect:/admin/promociones-por-etiqueta";
    }

    @GetMapping("/promociones-por-etiqueta/editar/{id}")
    public String editarPromocion(@PathVariable Long id, Model model) {
        model.addAttribute("promos", promocionService.listarPromociones());
        model.addAttribute("promo", promocionService.buscarPorId(id));
        cargarCombosPromo(model);
        return "admin/promociones";
    }

    @PostMapping("/promociones-por-etiqueta")
    public String guardarPromocion(@Valid @ModelAttribute("promo") Promocion promo, BindingResult result,
                                   @RequestParam(required = false) Long categoriaId,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("promos", promocionService.listarPromociones());
            cargarCombosPromo(model);
            return "admin/promociones";
        }

        TipoAplicacion tipo = promo.getTipoAplicacion();
        boolean porEtiqueta = tipo != null && tipo.esPorEtiqueta();
        String etiquetaValor = normalizarEtiquetaValor(promo.getEtiquetaValor());
        promo.setEtiquetaValor(etiquetaValor);
        boolean tieneEtiqueta = promo.getEtiquetaCategoria() != null && etiquetaValor != null;

        // En una promoción nueva con alcance por etiqueta es obligatorio elegir la etiqueta.
        // En promociones antiguas (lista explícita de plantas) se conserva lo ya guardado.
        if (porEtiqueta && !tieneEtiqueta && promo.getId() == null) {
            model.addAttribute("error", "Elegí la categoría de etiqueta y la etiqueta específica para el alcance seleccionado.");
            model.addAttribute("promos", promocionService.listarPromociones());
            cargarCombosPromo(model);
            return "admin/promociones";
        }

        try {
            if (promo.getId() != null) {
                Promocion existente = promocionService.buscarPorId(promo.getId());
                existente.setNombre(promo.getNombre());
                existente.setPorcentaje(promo.getPorcentaje());
                existente.setDiasSemana(promo.getDiasSemana());
                existente.setFechaInicio(promo.getFechaInicio());
                existente.setFechaFin(promo.getFechaFin());
                existente.setTipoAplicacion(tipo);
                existente.setClima(porEtiqueta ? null : promo.getClima());
                existente.setEtiquetaCategoria(tieneEtiqueta ? promo.getEtiquetaCategoria() : null);
                existente.setEtiquetaValor(tieneEtiqueta ? etiquetaValor : null);
                existente.setActiva(promo.isActiva());
                existente.setColorBanner(colorPromoValido(promo.getColorBanner()));
                existente.setCategoria(tipo == TipoAplicacion.CATEGORIA && categoriaId != null
                        ? categoryService.buscarPorId(categoriaId) : null);
                if (tieneEtiqueta || !porEtiqueta) {
                    existente.setPlantas(new HashSet<>());
                }
                promocionService.guardarPromocion(existente);
            } else {
                promo.setClima(porEtiqueta ? null : promo.getClima());
                promo.setEtiquetaCategoria(tieneEtiqueta ? promo.getEtiquetaCategoria() : null);
                promo.setEtiquetaValor(tieneEtiqueta ? etiquetaValor : null);
                promo.setColorBanner(colorPromoValido(promo.getColorBanner()));
                promo.setCategoria(tipo == TipoAplicacion.CATEGORIA && categoriaId != null
                        ? categoryService.buscarPorId(categoriaId) : null);
                promo.setPlantas(new HashSet<>());
                promocionService.guardarPromocion(promo);
            }
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("promos", promocionService.listarPromociones());
            cargarCombosPromo(model);
            return "admin/promociones";
        }
        return "redirect:/admin/promociones-por-etiqueta";
    }

    @PostMapping("/promociones-por-etiqueta/eliminar/{id}")
    public String eliminarPromocion(@PathVariable Long id) {
        promocionService.eliminarPromocion(id);
        return "redirect:/admin/promociones-por-etiqueta";
    }

    // ---------------------------------------------------------------
    // Oferta del día (planta destacada por día de la semana)
    // ---------------------------------------------------------------
    @GetMapping("/ofertas-dia")
    public String ofertasDia(Model model) {
        model.addAttribute("ofertas", promocionService.listarOfertasDia());
        model.addAttribute("diasSemana", diasSemana());
        model.addAttribute("plantas", plantService.buscarConFiltros(null));
        model.addAttribute("oferta", new OfertaDia());
        return "admin/ofertas-dia";
    }

    @PostMapping("/ofertas-dia")
    public String guardarOfertaDia(@RequestParam Integer diaSemana,
                                   @RequestParam Long plantaId,
                                   @RequestParam java.math.BigDecimal porcentaje,
                                   @RequestParam(defaultValue = "true") boolean activa) {
        promocionService.guardarOfertaDia(diaSemana, plantaId, porcentaje, activa);
        return "redirect:/admin/ofertas-dia";
    }

    private void cargarCombosPromo(Model model) {
        model.addAttribute("categorias", categoryService.listarActivas());
        model.addAttribute("plantas", plantService.buscarConFiltros(null));
        List<TipoAplicacion> alcances = new ArrayList<>(List.of(
                TipoAplicacion.PLANTAS, TipoAplicacion.MACETAS,
                TipoAplicacion.SOPORTES, TipoAplicacion.SUSTRATOS));
        Object promoActual = model.getAttribute("promo");
        if (promoActual instanceof Promocion promo && promo.getTipoAplicacion() != null
                && !alcances.contains(promo.getTipoAplicacion())) {
            alcances.add(promo.getTipoAplicacion());
        }
        model.addAttribute("tiposAplicacion", alcances);
        model.addAttribute("tiposClima", TipoClima.values());
        model.addAttribute("categoriasEtiqueta", CategoriaEtiqueta.values());
        model.addAttribute("ambientes", Ambiente.values());
        model.addAttribute("nivelesCuidado", NivelCuidado.values());
        model.addAttribute("tamanos", Tamano.values());
        model.addAttribute("luces", TipoLuz.values());
        model.addAttribute("climas", TipoClima.values());
        model.addAttribute("tiposPlanta", TipoPlanta.values());
        model.addAttribute("tiposMaceta", TipoMaceta.values());
        model.addAttribute("tiposSustrato", TipoSustrato.values());
        model.addAttribute("tiposAccesorio", TipoAccesorio.values());
    }

    private String colorPromoValido(String color) {
        return color != null && color.matches("#[0-9a-fA-F]{6}") ? color.toLowerCase() : null;
    }

    private String normalizarEtiquetaValor(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private RangoVentas resolverRango(String rango, Long filtroVentas) {
        String clave = RANGOS_DISPONIBLES.stream().anyMatch(r -> r[0].equals(rango)) ? rango : "6m";
        return construirRango(clave, filtroVentas);
    }

    private RangoVentas construirRango(String rango, Long filtroVentas) {
        List<String> etiquetas = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();
        List<Integer> cantidades = new ArrayList<>();

        if ("1m".equals(rango)) {
            LocalDate hoy = LocalDate.now();
            LocalDate desde = hoy.minusDays(29);
            Map<String, Object[]> porDia = new LinkedHashMap<>();
            for (Object[] fila : orderItemRepository.ventasPorDia(filtroVentas,
                    desde.atStartOfDay(), hoy.plusDays(1).atStartOfDay())) {
                porDia.put(String.valueOf(fila[0]), fila);
            }
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
            for (LocalDate d = desde; !d.isAfter(hoy); d = d.plusDays(1)) {
                etiquetas.add(d.format(fmt));
                Object[] fila = porDia.get(d.toString());
                valores.add(fila == null ? BigDecimal.ZERO : aBigDecimal(fila[1]));
                cantidades.add(fila == null ? 0 : ((Number) fila[2]).intValue());
            }
            return new RangoVentas(rango, etiquetas, valores, cantidades);
        }

        int meses;
        LocalDateTime desde;
        LocalDateTime hasta;
        if ("2026".equals(rango)) {
            meses = 12;
            desde = LocalDate.of(2026, 1, 1).atStartOfDay();
            hasta = LocalDate.of(2027, 1, 1).atStartOfDay();
        } else {
            meses = switch (rango) {
                case "3m" -> 3;
                case "12m" -> 12;
                default -> 6;
            };
            YearMonth hoy = YearMonth.now();
            desde = hoy.minusMonths(meses - 1).atDay(1).atStartOfDay();
            hasta = hoy.plusMonths(1).atDay(1).atStartOfDay();
        }

        Map<String, Object[]> porMes = new LinkedHashMap<>();
        for (Object[] fila : orderItemRepository.ventasPorMesRango(filtroVentas, desde, hasta)) {
            porMes.put(String.valueOf(fila[0]), fila);
        }

        for (int i = 0; i < meses; i++) {
            YearMonth mes = YearMonth.from(desde).plusMonths(i);
            etiquetas.add(MESES[mes.getMonthValue() - 1] + " " + String.valueOf(mes.getYear()).substring(2));
            Object[] fila = porMes.get(mes.toString());
            valores.add(fila == null ? BigDecimal.ZERO : aBigDecimal(fila[1]));
            cantidades.add(fila == null ? 0 : ((Number) fila[2]).intValue());
        }
        return new RangoVentas(rango, etiquetas, valores, cantidades);
    }

    private BigDecimal aBigDecimal(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal bd) {
            return bd;
        }
        try {
            return new BigDecimal(valor.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /** Etiquetas de los días de la semana ISO (1=lunes..7=domingo). */
    private java.util.Map<Integer, String> diasSemana() {
        java.util.Map<Integer, String> dias = new java.util.LinkedHashMap<>();
        String[] nombres = new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        for (int i = 0; i < nombres.length; i++) {
            dias.put(i + 1, nombres[i]);
        }
        return dias;
    }
}
