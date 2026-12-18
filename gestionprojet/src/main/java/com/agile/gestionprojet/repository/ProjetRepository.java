package com.agile.gestionprojet.repository;

import com.agile.gestionprojet.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetRepository extends JpaRepository<Projet, Long> {}
