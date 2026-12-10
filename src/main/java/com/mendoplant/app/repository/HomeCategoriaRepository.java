package com.mendoplant.app.repository;

import com.mendoplant.app.model.HomeCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomeCategoriaRepository extends JpaRepository<HomeCategoria, Long> {

    List<HomeCategoria> findAllByActivaTrueOrderByOrdenAsc();
}
