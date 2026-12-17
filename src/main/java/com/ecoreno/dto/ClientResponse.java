package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.client.Client;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientResponse(
        @Schema(example = "uuid") UUID id,
        String clientName,
        String clientEmail,
        String phoneNumber,
        String housingAddress) {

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
