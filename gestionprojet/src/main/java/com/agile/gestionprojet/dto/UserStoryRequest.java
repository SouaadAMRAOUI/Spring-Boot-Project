package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UserStoryRequest(
        @NotBlank String titre,
        String enTantQue,
        String jeVeux,
        String afinDe,
        String description,
        @NotNull Priority priorite,
        @PositiveOrZero int storyPoints,
        Status status,     // optionnel (TODO par défaut)
        Long epicId        // optionnel
) {}
