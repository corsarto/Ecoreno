package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.client.Client;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientResponse(
        @Schema(description = "Identifiant du client", example = "22222222-2222-2222-2222-000000000001") UUID id,
        @Schema(description = "Nom complet du client", example = "Jean Dupont") String clientName,
        @Schema(description = "Email du client", example = "jean.dupont@example.com") String clientEmail,
        @Schema(description = "Téléphone, facultatif", example = "0639980001") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover", example = "12 rue des Lilas, 66000 Perpignan") String housingAddress) {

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
