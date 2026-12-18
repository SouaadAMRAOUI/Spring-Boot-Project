package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.enums.Priority;
import jakarta.validation.constraints.NotNull;

public record PrioriteRequest(@NotNull Priority priorite) {}
