package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.client.Client;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientResponse(
        @Schema(description = "Identifiant du client", example = "uuid") UUID id,
        @Schema(description = "Nom complet du client") String clientName,
        @Schema(description = "Email du client") String clientEmail,
        @Schema(description = "Téléphone, facultatif") String phoneNumber,
        @Schema(description = "Adresse du logement à rénover") String housingAddress) {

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
