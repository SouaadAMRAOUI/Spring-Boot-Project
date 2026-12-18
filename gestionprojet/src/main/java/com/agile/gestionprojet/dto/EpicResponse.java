package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.model.Epic;

public record EpicResponse(Long id, String titre, String description,
                           Long productBacklogId, int nbUserStories) {
    public static EpicResponse from(Epic e) {
        return new EpicResponse(e.getId(), e.getTitre(), e.getDescription(),
                e.getProductBacklog().getId(), e.getUserStories().size());
    }
}
