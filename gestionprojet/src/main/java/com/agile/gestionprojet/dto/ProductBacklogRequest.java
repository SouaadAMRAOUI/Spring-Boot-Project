package com.agile.gestionprojet.dto;

import jakarta.validation.constraints.NotBlank;

public record ProductBacklogRequest(@NotBlank String nom, Long projetId) {}
