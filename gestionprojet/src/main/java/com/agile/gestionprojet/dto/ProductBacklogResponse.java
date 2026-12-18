package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.model.ProductBacklog;
import java.time.LocalDate;

public record ProductBacklogResponse(Long id, String nom, LocalDate dateCreation,
                                     Long projetId, int nbEpics, int nbUserStories) {
    public static ProductBacklogResponse from(ProductBacklog pb) {
        return new ProductBacklogResponse(pb.getId(), pb.getNom(), pb.getDateCreation(),
                pb.getProjet().getId(), pb.getEpics().size(), pb.getUserStories().size());
    }
}
