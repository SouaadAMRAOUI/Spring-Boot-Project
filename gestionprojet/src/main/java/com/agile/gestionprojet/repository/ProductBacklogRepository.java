package com.agile.gestionprojet.repository;

import com.agile.gestionprojet.model.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
    boolean existsByProjetId(Long projetId);
}
