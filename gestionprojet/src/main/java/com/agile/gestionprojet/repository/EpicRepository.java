package com.agile.gestionprojet.repository;

import com.agile.gestionprojet.model.Epic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EpicRepository extends JpaRepository<Epic, Long> {
    List<Epic> findByProductBacklogId(Long productBacklogId);
}
