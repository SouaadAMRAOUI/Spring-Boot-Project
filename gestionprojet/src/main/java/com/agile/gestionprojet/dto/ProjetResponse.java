package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.model.Projet;
import java.time.LocalDate;

public record ProjetResponse(Long id, String titre, String description,
                             LocalDate dateDebut, LocalDate dateFin) {
    public static ProjetResponse from(Projet p) {
        return new ProjetResponse(p.getId(), p.getTitre(), p.getDescription(),
                                  p.getDateDebut(), p.getDateFin());
    }
}
