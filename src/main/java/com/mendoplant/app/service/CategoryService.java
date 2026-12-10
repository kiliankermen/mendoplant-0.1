package com.mendoplant.app.service;

import com.mendoplant.app.model.Category;

import java.util.List;

public interface CategoryService {
    List<Category> listarTodas();
    List<Category> listarActivas();

    /** Ids de las categorías que debe abarcar una subruta de la tienda. */
    List<Long> idsFamilia(String nombreCategoria);

    Category buscarPorId(Long id);
    Category guardar(Category category);
    void eliminar(Long id);
}
