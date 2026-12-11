package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.client.Client;

public record ClientResponse(UUID id, String clientName, String clientEmail, String phoneNumber, String housingAddress) {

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
