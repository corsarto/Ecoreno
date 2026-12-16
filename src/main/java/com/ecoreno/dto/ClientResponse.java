package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.client.Client;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientResponse(
        @Schema(description = "Identifiant du client", example = "00000000-0000-0000-0000-000000000000") UUID id,
        @Schema(description = "Nom complet du client", example = "Prénom Nom") String clientName,
        @Schema(description = "Email du client", example = "prenom.nom@example.com") String clientEmail,
        @Schema(description = "Téléphone, facultatif", example = "06XXXXXXXX") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover", example = "Numéro et rue, code postal ville") String housingAddress) {

    public static ClientResponse from(Client client) {
       return new ClientResponse(
          client.getId(),
          client.getName(),
          client.getEmail(),
          client.getPhoneNumber(),
          client.getHousingAddress()  
        ); 
    }
}
