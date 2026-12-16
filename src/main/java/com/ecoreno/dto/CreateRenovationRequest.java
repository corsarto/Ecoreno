package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRenovationRequest(
        @Schema(description = "Identifiant d'un client existant", example = "uuid") @NotNull UUID clientId,
        @Schema(description = "Description des travaux demandés") @NotBlank String description,
        @Schema(description = "Type de travaux") @NotNull RenovationType renovationType) { }
