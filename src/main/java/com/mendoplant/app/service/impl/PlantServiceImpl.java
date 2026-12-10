package com.mendoplant.app.service.impl;

import com.mendoplant.app.dto.PlantDTO;
import com.mendoplant.app.dto.PlantFilterDTO;
import com.mendoplant.app.exception.BusinessException;
import com.mendoplant.app.exception.ResourceNotFoundException;
import com.mendoplant.app.model.Ambiente;
import com.mendoplant.app.model.Category;
import com.mendoplant.app.model.ComboItem;
import com.mendoplant.app.model.Plant;
import com.mendoplant.app.model.TipoPlanta;
import com.mendoplant.app.model.User;
import com.mendoplant.app.repository.CategoryRepository;
import com.mendoplant.app.repository.ComboItemRepository;
import com.mendoplant.app.repository.PlantRepository;
import com.mendoplant.app.repository.UserRepository;
import com.mendoplant.app.service.PlantService;
import com.mendoplant.app.service.PromocionService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service("plantService")
@RequiredArgsConstructor
public class PlantServiceImpl implements PlantService {

    private final PlantRepository plantRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ComboItemRepository comboItemRepository;
    private final PromocionService promocionService;

    @Override
    public List<Plant> buscarConFiltros(PlantFilterDTO filtro) {
        return plantRepository.findAll(construirSpec(filtro));
    }

    @Override
    public List<Plant> buscarCatalogoOrdenado(PlantFilterDTO filtro, String orden) {
        return plantRepository.findAll(construirSpec(filtro), sortPor(orden));
    }

    /** Traduce el parámetro de orden recibido por URL a un Sort de JPA. */
    private Sort sortPor(String orden) {
        if (orden == null || orden.isBlank()) {
            return Sort.by("ventas").descending();
        }
        return switch (orden) {
            case "precio-asc" -> Sort.by("precio").ascending();
            case "precio-desc" -> Sort.by("precio").descending();
            case "ventas-asc" -> Sort.by("ventas").ascending();
            case "nombre-asc" -> Sort.by("nombreComun").ascending();
            case "nombre-desc" -> Sort.by("nombreComun").descending();
            default -> Sort.by("ventas").descending();
        };
    }

    private Specification<Plant> construirSpec(PlantFilterDTO filtro) {
        return (root, query, cb) -> {
            List<Predicate> base = new ArrayList<>();
            List<Predicate> categorias = new ArrayList<>();
            base.add(cb.isTrue(root.get("activo")));
            boolean conJoin = false;

            if (filtro != null) {
                if (!filtro.isIncluirCombos()) {
                    base.add(cb.isFalse(root.get("esCombo")));
                }
                Set<Long> categoriaIds = filtro.getCategoriaIds();
                if (categoriaIds != null && !categoriaIds.isEmpty()) {
                    base.add(root.get("categoria").get("id").in(categoriaIds));
                } else if (filtro.getCategoriaId() != null) {
                    base.add(cb.equal(root.get("categoria").get("id"), filtro.getCategoriaId()));
                }
                String modo = filtro.getModoFiltro();
                boolean excluyente = modo != null && "EXCLUYENTE".equalsIgnoreCase(modo);
                // Con OR entre campos los joins deben ser LEFT: una planta que no tenga
                // una de las categorías todavía puede cumplir otra. Con AND se mantienen
                // los INNER JOIN de siempre.
                JoinType joinType = filtro.isCategoriasAcumulables() ? JoinType.LEFT : JoinType.INNER;
                // Dentro de una misma categoría los valores se acumulan (OR) por defecto (incluyente).
                // En modo excluyente, para los valores seleccionados de un atributo deben cumplirse TODOS (AND).
                conJoin |= agregarGrupo(root, cb, categorias, "ambientes", filtro.getAmbientes(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "climas", filtro.getClimas(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "nivelesCuidado", filtro.getNivelesCuidado(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "tiposPlanta", filtro.getTiposPlanta(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "luces", filtro.getLuces(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "tamanos", filtro.getTamanos(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "tiposSustrato", filtro.getTiposSustrato(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "tiposMaceta", filtro.getTiposMaceta(), excluyente, joinType);
                conJoin |= agregarGrupo(root, cb, categorias, "tiposAccesorio", filtro.getTiposAccesorio(), excluyente, joinType);
                if (filtro.getPrecioMin() != null) {
                    base.add(cb.greaterThanOrEqualTo(root.get("precio"), filtro.getPrecioMin()));
                }
                if (filtro.getPrecioMax() != null) {
                    base.add(cb.lessThanOrEqualTo(root.get("precio"), filtro.getPrecioMax()));
                }
                if (filtro.getTexto() != null && !filtro.getTexto().isBlank()) {
                    String texto = filtro.getTexto().trim().toLowerCase();
                    String like = "%" + texto + "%";
                    base.add(cb.or(
                            cb.like(cb.lower(root.get("nombreComun")), like),
                            cb.like(cb.lower(root.get("nombreCientifico")), like)
                    ));
                }
            }
            if (conJoin && query != null) {
                // Los joins pueden duplicar filas: se deduplican con DISTINCT.
                query.distinct(true);
            }
            Predicate resultado = cb.and(base.toArray(new Predicate[0]));
            if (!categorias.isEmpty()) {
                Predicate combinacion = filtro != null && filtro.isCategoriasAcumulables()
                        ? cb.or(categorias.toArray(new Predicate[0]))
                        : cb.and(categorias.toArray(new Predicate[0]));
                resultado = cb.and(resultado, combinacion);
            }
            return resultado;
        };
    }

    /** Agrupa en un único predicado todos los valores elegidos para un mismo atributo. */
    private <E extends Enum<E>> boolean agregarGrupo(Root<Plant> root, CriteriaBuilder cb,
                                                     List<Predicate> grupos, String atributo,
                                                     Set<E> valores, boolean todosRequeridos,
                                                     JoinType joinType) {
        List<Predicate> delCampo = new ArrayList<>();
        boolean aplico = agregarFiltro(root, cb, delCampo, atributo, valores, todosRequeridos, joinType);
        if (aplico) {
            grupos.add(cb.and(delCampo.toArray(new Predicate[0])));
        }
        return aplico;
    }

    /** Agrega el filtro de un atributo multivalor (join + IN). Devuelve true si aplicó. */
    private <E extends Enum<E>> boolean agregarFiltro(Root<Plant> root, CriteriaBuilder cb,
                                                      List<Predicate> predicates, String atributo,
                                                      Set<E> valores, boolean todosRequeridos,
                                                      JoinType joinType) {
        Set<E> limpios = limpiar(valores);
        if (limpios.isEmpty()) {
            return false;
        }
        if (!todosRequeridos) {
            Join<Plant, E> join = root.join(atributo, joinType);
            predicates.add(join.in(limpios));
            return true;
        }
        // Modo excluyente (AND): la planta debe tener TODOS los valores seleccionados para ese atributo.
        for (E valor : limpios) {
            Join<Plant, E> join = root.join(atributo, joinType);
            predicates.add(cb.equal(join, valor));
        }
        return true;
    }

    /** Copia un conjunto de valores descartando los nulos (por ejemplo, un parámetro vacío). */
    public static <E> Set<E> limpiar(Set<E> valores) {
        Set<E> salida = new LinkedHashSet<>();
        if (valores != null) {
            for (E valor : valores) {
                if (valor != null) {
                    salida.add(valor);
                }
            }
        }
        return salida;
    }

    @Override
    public List<Plant> destacadas() {
        return plantRepository.findTop8ByActivoTrueOrderByFechaPublicacionDesc();
    }

    @Override
    public List<Plant> buscarPorAmbiente(Ambiente ambiente) {
        return plantRepository.buscarPorAmbiente(ambiente, PageRequest.of(0, 10));
    }

    @Override
    public List<Plant> buscarPorTipoPlanta(TipoPlanta tipoPlanta) {
        return plantRepository.buscarPorTipoPlanta(tipoPlanta, PageRequest.of(0, 10));
    }

    @Override
    public List<Plant> buscarRelacionados(Long plantId, int limit) {
        if (plantId == null || limit <= 0) {
            return List.of();
        }
        return plantRepository.buscarRelacionados(plantId, PageRequest.of(0, limit));
    }

    @Override
    public List<Plant> buscarCombos() {
        return plantRepository.findByActivoTrueAndEsComboTrueOrderByFechaPublicacionDesc();
    }

    @Override
    public Plant buscarPorId(Long id) {
        return plantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Planta no encontrada"));
    }

    @Override
    public String slugEdicion(Plant planta) {
        if (planta == null) {
            return "planta";
        }
        if (planta.isEsCombo()) {
            return "combo";
        }
        String categoria = planta.getCategoria() == null || planta.getCategoria().getNombre() == null
                ? ""
                : planta.getCategoria().getNombre().toLowerCase(Locale.ROOT).trim();
        return switch (categoria) {
            case "macetas" -> "maceta";
            case "soportes" -> "soporte";
            case "sustratos" -> "sustrato";
            case "accesorios" -> "accesorio";
            default -> "planta";
        };
    }

    @Override
    public boolean tieneDescuentoCombo(Plant planta) {
        if (planta == null || !planta.isEsCombo() || planta.getPrecio() == null) {
            return false;
        }
        BigDecimal total = comboItemRepository.findByComboIdOrderByOrdenAsc(planta.getId()).stream()
                .map(ComboItem::getPlantaId)
                .map(plantRepository::findById)
                .flatMap(Optional::stream)
                .map(Plant::getPrecio)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.signum() > 0 && planta.getPrecio().compareTo(total) < 0;
    }

    @Override
    public boolean comboTieneProductosConDescuento(Plant combo) {
        if (combo == null || !combo.isEsCombo()) {
            return false;
        }
        return buscarItemsDelCombo(combo.getId()).stream()
                .anyMatch(item -> promocionService.porcentajeDescuentoVisible(item) > 0);
    }

    @Override
    public Plant buscarPorNombreCientifico(String nombreCientifico) {
        if (nombreCientifico == null || nombreCientifico.isBlank()) {
            return null;
        }
        return plantRepository.findFirstByActivoTrueAndNombreCientificoIgnoreCase(nombreCientifico).orElse(null);
    }

    @Override
    public Plant buscarPorNombreCientificoSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return plantRepository.findFirstByNombreCientificoSlug(slug).orElse(null);
    }

    @Override
    public List<Plant> buscarPorVendedor(Long vendedorId) {
        return plantRepository.findByVendedorIdOrderByFechaPublicacionDesc(vendedorId);
    }

    @Override
    @Transactional
    public Plant publicar(PlantDTO dto, Long vendedorId) {
        User vendedor = userRepository.findById(vendedorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + vendedorId));

        Plant plant = Plant.builder()
                .nombreComun(dto.getNombreComun())
                .nombreCientifico(dto.getNombreCientifico())
                .descripcion(dto.getDescripcion())
                .precio(dto.getPrecio())
                .stock(dto.getStock())
                .imagenUrl(dto.getImagenUrl())
                .imagenes(dto.getImagenes() == null ? new ArrayList<>() : new ArrayList<>(dto.getImagenes()))
                .categoria(resolverCategoria(dto.getCategoriaId()))
                .tamanos(limpiar(dto.getTamanos()))
                .luces(limpiar(dto.getLuces()))
                .tiposMaceta(limpiar(dto.getTiposMaceta()))
                .tiposSustrato(limpiar(dto.getTiposSustrato()))
                .tiposAccesorio(limpiar(dto.getTiposAccesorio()))
                .ambientes(limpiar(dto.getAmbientes()))
                .climas(limpiar(dto.getClimas()))
                .nivelesCuidado(limpiar(dto.getNivelesCuidado()))
                .tiposPlanta(limpiar(dto.getTiposPlanta()))
                .esCombo(dto.isEsCombo())
                .vendedor(vendedor)
                .activo(true)
                .build();
        return plantRepository.save(plant);
    }

    @Override
    @Transactional
    public Plant publicarCombo(PlantDTO dto, Long vendedorId, List<Long> itemIds) {
        Plant combo = publicar(dto, vendedorId);
        List<ComboItem> items = new ArrayList<>();
        int orden = 0;
        if (itemIds != null) {
            for (Long itemId : itemIds) {
                if (itemId == null || itemId.equals(combo.getId())) {
                    continue;
                }
                items.add(ComboItem.builder()
                        .comboId(combo.getId())
                        .plantaId(itemId)
                        .orden(orden++)
                        .build());
            }
        }
        comboItemRepository.saveAll(items);
        return combo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plant> buscarItemsDelCombo(Long comboId) {
        if (comboId == null) {
            return List.of();
        }
        return comboItemRepository.findByComboIdOrderByOrdenAsc(comboId).stream()
                .map(item -> plantRepository.findById(item.getPlantaId()))
                .flatMap(Optional::stream)
                .filter(Plant::isActivo)
                .toList();
    }

    @Override
    @Transactional
    public Plant actualizar(Long id, PlantDTO dto, Long vendedorId) {
        Plant plant = buscarPorId(id);
        verificarPropietario(plant, vendedorId);

        plant.setNombreComun(dto.getNombreComun());
        plant.setNombreCientifico(dto.getNombreCientifico());
        plant.setDescripcion(dto.getDescripcion());
        plant.setPrecio(dto.getPrecio());
        plant.setStock(dto.getStock());
        plant.setImagenUrl(dto.getImagenUrl());
        if (dto.getImagenes() != null && !dto.getImagenes().isEmpty()) {
            plant.setImagenes(new ArrayList<>(dto.getImagenes()));
        }
        // El vendedor no elige categoría: si el DTO no trae una (null), se conserva la actual.
        if (dto.getCategoriaId() != null) {
            plant.setCategoria(resolverCategoria(dto.getCategoriaId()));
        }
        // El formulario de combos no edita atributos: se conservan los que ya tenga.
        if (!plant.isEsCombo()) {
            plant.setTamanos(limpiar(dto.getTamanos()));
            plant.setLuces(limpiar(dto.getLuces()));
            plant.setTiposMaceta(limpiar(dto.getTiposMaceta()));
            plant.setTiposSustrato(limpiar(dto.getTiposSustrato()));
            plant.setTiposAccesorio(limpiar(dto.getTiposAccesorio()));
            plant.setAmbientes(limpiar(dto.getAmbientes()));
            plant.setClimas(limpiar(dto.getClimas()));
            plant.setNivelesCuidado(limpiar(dto.getNivelesCuidado()));
            plant.setTiposPlanta(limpiar(dto.getTiposPlanta()));
        }
        plant.setEsCombo(dto.isEsCombo());
        Plant guardada = plantRepository.save(plant);
        if (guardada.isEsCombo() && dto.getComboItemIds() != null) {
            sincronizarItemsCombo(guardada, dto.getComboItemIds(), vendedorId);
        }
        return guardada;
    }

    /** Reemplaza los productos del combo por la selección enviada desde el formulario. */
    private void sincronizarItemsCombo(Plant combo, List<Long> itemIds, Long vendedorId) {
        if (!combo.isEsCombo()) {
            throw new BusinessException("La publicación no es un combo.");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        if (itemIds != null) {
            for (Long id : itemIds) {
                if (id != null && !id.equals(combo.getId())) {
                    ids.add(id);
                }
            }
        }
        if (ids.size() < 2) {
            throw new BusinessException("Un combo debe tener al menos 2 productos.");
        }

        User actor = userRepository.findById(vendedorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + vendedorId));
        boolean esAdmin = actor.getRole().name().equals("ROLE_ADMIN");
        for (Long id : ids) {
            Plant item = plantRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
            if (!item.isActivo() || item.isEsCombo()) {
                throw new BusinessException("El producto \"" + item.getNombreComun() + "\" no se puede agregar al combo.");
            }
            Long vendedorItem = item.getVendedor() == null ? null : item.getVendedor().getId();
            if (!esAdmin && !java.util.Objects.equals(vendedorItem, vendedorId)) {
                throw new BusinessException("El producto \"" + item.getNombreComun() + "\" no te pertenece.");
            }
        }

        comboItemRepository.deleteByComboId(combo.getId());
        List<ComboItem> items = new ArrayList<>();
        int orden = 0;
        for (Long id : ids) {
            items.add(ComboItem.builder()
                    .comboId(combo.getId())
                    .plantaId(id)
                    .orden(orden++)
                    .build());
        }
        comboItemRepository.saveAll(items);
    }

    /** Devuelve la categoría o null si no se seleccionó (las plantas sin categoría no van a la portada). */
    private Category resolverCategoria(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categoryRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + categoriaId));
    }

    @Override
    @Transactional
    public void eliminar(Long id, Long vendedorId) {
        Plant plant = buscarPorId(id);
        verificarPropietario(plant, vendedorId);
        plant.setActivo(false);
        plantRepository.save(plant);
    }

    @Override
    @Transactional
    public void descontarStock(Long plantId, int cantidad) {
        int afectadas = plantRepository.descontarStockAtomico(plantId, cantidad);
        if (afectadas == 0) {
            Plant plant = buscarPorId(plantId);
            throw new BusinessException("Stock insuficiente para \"" + plant.getNombreComun()
                    + "\". Disponible: " + plant.getStock());
        }
    }

    @Override
    @Transactional
    public void reponerStock(Long plantId, int cantidad) {
        plantRepository.reponerStockAtomico(plantId, cantidad);
    }

    @Override
    @Transactional
    public void sumarVentas(Long plantId, int cantidad) {
        plantRepository.incrementarVentasAtomico(plantId, cantidad);
    }

    /** Un usuario común solo puede editar/eliminar sus propias publicaciones; un admin puede sobre cualquiera. */
    private void verificarPropietario(Plant plant, Long vendedorId) {
        User actor = userRepository.findById(vendedorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + vendedorId));
        boolean esAdmin = actor.getRole().name().equals("ROLE_ADMIN");
        boolean esDueño = plant.getVendedor() != null && plant.getVendedor().getId().equals(vendedorId);
        if (!esAdmin && !esDueño) {
            throw new BusinessException("No tenés permiso para modificar esta publicación");
        }
    }
}
