package com.mendoplant.app.repository;

import com.mendoplant.app.model.OfertaDia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfertaDiaRepository extends JpaRepository<OfertaDia, Long> {

    List<OfertaDia> findByDiaSemana(Integer diaSemana);

    /** Ofertas vigentes para un día ISO (1=lunes .. 7=domingo). */
    List<OfertaDia> findByDiaSemanaAndActivaTrue(Integer diaSemana);

    List<OfertaDia> findAllByOrderByDiaSemanaAscOrdenAsc();
}
