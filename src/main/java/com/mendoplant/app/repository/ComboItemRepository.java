package com.mendoplant.app.repository;

import com.mendoplant.app.model.ComboItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComboItemRepository extends JpaRepository<ComboItem, Long> {
    List<ComboItem> findByComboIdOrderByOrdenAsc(Long comboId);

    @Modifying
    @Query("delete from ComboItem c where c.comboId = :comboId")
    void deleteByComboId(@Param("comboId") Long comboId);
}
