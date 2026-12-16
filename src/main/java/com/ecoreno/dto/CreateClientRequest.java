package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(
        @Schema(description = "Nom complet du client", example = "Jean Dupont") @NotBlank String clientName,
        @Schema(description = "Email du client", example = "jean.dupont@example.com") @NotBlank @Email String clientEmail,
        @Schema(description = "Téléphone, facultatif", example = "0639980001") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover", example = "12 rue des Lilas, 66000 Perpignan") @NotBlank String housingAddress) {
}
