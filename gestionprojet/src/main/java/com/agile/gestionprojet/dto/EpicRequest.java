package com.agile.gestionprojet.dto;

import jakarta.validation.constraints.NotBlank;

public record EpicRequest(@NotBlank String titre, String description) {}
