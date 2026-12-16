package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(description = "Email de l'employé", example = "prenom.nom@example.com", requiredMode = Schema.RequiredMode.REQUIRED) String email,
        @Schema(description = "Mot de passe de l'employé", example = "mot-de-passe", requiredMode = Schema.RequiredMode.REQUIRED) String password) { }
