package com.mendoplant.app.controller;

import com.mendoplant.app.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/faqs")
public class FaqController {

    private static final List<Articulo> ARTICULOS = List.of(
            new Articulo("ayuda-con-tu-pedido", "Ayuda con tu pedido",
                    "Cómo confirmar, seguir y gestionar tu compra en Plant Finder.",
                    List.of(
                            new Seccion("¿Cómo sé que mi pedido fue confirmado?",
                                    "Después de completar el pago vas a ver el detalle de tu compra en tu historial de órdenes. Ahí podés consultar el estado, los productos y los datos de entrega."),
                            new Seccion("¿Puedo modificar los datos de entrega?",
                                    "Si el pedido todavía está pendiente, escribinos a plantfinder@help con el número de orden y los datos correctos. Una vez preparado el envío, los cambios dependen del estado del despacho."),
                            new Seccion("¿Dónde veo el estado del envío?",
                                    "Ingresá a Mis compras desde tu cuenta y abrí la orden correspondiente. El estado del envío se actualiza a medida que avanza la preparación y la entrega.")
                    )),
            new Articulo("cuidado-mantenimiento", "Cuidado y mantenimiento de tus plantas",
                    "Recomendaciones básicas para mantener tus plantas sanas en casa.",
                    List.of(
                            new Seccion("Riego",
                                    "Regá cuando el sustrato esté seco al tacto. Evitá encharcamientos y ajustá la frecuencia según la especie, la estación y la luz del ambiente."),
                            new Seccion("Luz y ubicación",
                                    "Ubicá cada planta según sus necesidades: luz indirecta para especies de interior y luz directa para las que lo requieren. Rotá la maceta de vez en cuando para un crecimiento parejo."),
                            new Seccion("Sustrato y trasplante",
                                    "Usá un sustrato aireado y con buen drenaje. Trasplantá cuando las raíces ocupen la maceta, preferentemente al comienzo de la primavera."),
                            new Seccion("Plagas y revisión",
                                    "Revisá hojas y tallos periódicamente. Ante señales de plagas, aislá la planta y tratá con un producto adecuado siguiendo las indicaciones del fabricante.")
                    )),
            new Articulo("guia-elegir-planta", "Guía para elegir tu planta ideal",
                    "Cómo elegir una especie según tu espacio, tu rutina y tus gustos.",
                    List.of(
                            new Seccion("Pensá en la luz",
                                    "Observá cuántas horas de luz recibe cada rincón. Las plantas de luz indirecta son ideales para interiores, mientras que las suculentas y muchas herbáceas prefieren luz directa."),
                            new Seccion("Considerá el espacio",
                                    "Medí el lugar donde vas a ubicarla y tené en cuenta el tamaño adulto de la planta. Si tenés poco espacio, buscá especies compactas o de crecimiento lento."),
                            new Seccion("Ajustá el cuidado a tu rutina",
                                    "Si no querés regar con frecuencia, elegí especies resistentes a la sequía. Si disfrutás cuidarlas a diario, las plantas tropicales suelen ser una buena opción."),
                            new Seccion("Mascotas y personas sensibles",
                                    "Algunas especies son tóxicas si se ingieren. Consultá la ficha de cada planta antes de comprarla si convivís con niños o animales.")
                    )),
            new Articulo("cambios-devoluciones", "Cambios y devoluciones",
                    "Qué hacer cuando un producto no llega en las condiciones esperadas.",
                    List.of(
                            new Seccion("Producto dañado o incorrecto",
                                    "Si recibiste una planta con daños graves, podrida o distinta de la que compraste, contactanos dentro de las 48 horas posteriores a la entrega con fotografías del producto y del embalaje."),
                            new Seccion("Soluciones disponibles",
                                    "Evaluamos cada caso y podemos ofrecer la reposición del producto, el reembolso del importe o una alternativa equivalente, según corresponda."),
                            new Seccion("Derecho de arrepentimiento",
                                    "Las compras a distancia están sujetas a la normativa de defensa del consumidor. Si corresponde, podés ejercer el derecho de arrepentimiento en los plazos legales vigentes."),
                            new Seccion("Cómo solicitarlo",
                                    "Escribinos a plantfinder@help con el número de orden y una descripción del problema para iniciar la gestión.")
                    )),
            new Articulo("problemas-pedido", "Problemas con tu pedido",
                    "Soluciones para demoras, entregas fallidas y consultas de pago.",
                    List.of(
                            new Seccion("El pedido está demorado",
                                    "Los plazos son orientativos y pueden extenderse por condiciones climáticas o disponibilidad del transporte. Consultá el estado en Mis compras y escribinos si pasó el plazo informado."),
                            new Seccion("No pude recibir la entrega",
                                    "Si el reparto no se concretó por ausencia o datos incorrectos, te informamos las alternativas para una nueva entrega y los posibles costos adicionales."),
                            new Seccion("Problemas con el pago",
                                    "Si el pago fue rechazado, verificá los datos y volvé a intentarlo desde el historial de órdenes. Si el importe ya fue debitado, escribinos con el comprobante para revisarlo."),
                            new Seccion("Contacto",
                                    "Para cualquier incidencia, enviá un correo a plantfinder@help indicando el número de orden. El horario de atención estimado es de lunes a viernes, de 9:00 a 18:00, hora de Argentina.")
                    ))
    );

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("articulos", ARTICULOS);
        return "faq/list";
    }

    @GetMapping("/{slug}")
    public String detalle(@PathVariable String slug, Model model) {
        Articulo articulo = ARTICULOS.stream()
                .filter(item -> item.getSlug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Artículo de ayuda no encontrado: " + slug));
        model.addAttribute("articulo", articulo);
        return "faq/article";
    }

    @Getter
    @AllArgsConstructor
    public static class Articulo {
        private final String slug;
        private final String titulo;
        private final String resumen;
        private final List<Seccion> secciones;
    }

    @Getter
    @AllArgsConstructor
    public static class Seccion {
        private final String titulo;
        private final String texto;
    }
}
