package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(
        @Schema(description = "Nom complet du client", example = "Prénom Nom") @NotBlank String clientName,
        @Schema(description = "Email du client", example = "prenom.nom@example.com") @NotBlank @Email String clientEmail,
        @Schema(description = "Téléphone, facultatif", example = "06XXXXXXXX") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover", example = "Numéro et rue, code postal ville") @NotBlank String housingAddress) {
}
