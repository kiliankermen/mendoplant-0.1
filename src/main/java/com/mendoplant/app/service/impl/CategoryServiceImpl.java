package com.mendoplant.app.service.impl;

import com.mendoplant.app.exception.ResourceNotFoundException;
import com.mendoplant.app.model.Category;
import com.mendoplant.app.repository.CategoryRepository;
import com.mendoplant.app.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final Set<String> CATEGORIAS_PLANTAS =
            Set.of("plantas", "interior", "exterior", "suculentas", "orquideas");

    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> listarTodas() {
        return categoryRepository.findAll();
    }

    /** Categorías vigentes (no eliminadas lógicamente), ordenadas por nombre. */
    @Override
    public List<Category> listarActivas() {
        return categoryRepository.findByActivoTrueOrderByNombreAsc();
    }

    /**
     * "Plantas" abarca también las categorías históricas Interior, Exterior,
     * Suculentas y Orquídeas: son plantas y deben aparecer en /tienda/plantas.
     * El resto de categorías (Macetas, Soportes, Sustratos, etc.) se mantienen
     * exactas para no mezclar filtros entre tipos de producto.
     */
    @Override
    public List<Long> idsFamilia(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            return List.of();
        }
        String nombre = normalizar(nombreCategoria);
        Set<String> familia = "plantas".equals(nombre)
                ? CATEGORIAS_PLANTAS
                : Set.of(nombre);
        return listarActivas().stream()
                .filter(c -> familia.contains(normalizar(c.getNombre())))
                .map(Category::getId)
                .toList();
    }

    private String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase().trim();
    }

    @Override
    public Category buscarPorId(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
    }

    @Override
    @Transactional
    public Category guardar(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Category categoria = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
        // Eliminación lógica: las plantas y promociones asociadas conservan la FK.
        categoria.setActivo(false);
        categoryRepository.save(categoria);
    }
}
