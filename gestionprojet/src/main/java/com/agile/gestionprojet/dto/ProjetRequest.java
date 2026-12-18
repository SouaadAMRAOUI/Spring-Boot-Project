package com.agile.gestionprojet.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ProjetRequest(@NotBlank String titre, String description,
                            LocalDate dateDebut, LocalDate dateFin) {}
