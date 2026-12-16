package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(
        @Schema(description = "Nom complet du client") @NotBlank String clientName,
        @Schema(description = "Email du client", example = "string") @NotBlank @Email String clientEmail,
        @Schema(description = "Téléphone, facultatif") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover") @NotBlank String housingAddress) {
}
