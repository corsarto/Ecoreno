package com.ecoreno.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecoreno.dto.ClientResponse;
import com.ecoreno.dto.CreateClientRequest;
import com.ecoreno.model.client.Client;
import com.ecoreno.service.ClientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ApiClientController {

    private final ClientService clientService;

    public ApiClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<ClientResponse> allClient() {
        List<Client> clientList = clientService.findAllClients();
        List<ClientResponse> clientListResponse = clientList.stream().map(client -> ClientResponse.from(client)).toList();
        return clientListResponse;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse createClient(@RequestBody @Valid CreateClientRequest createClientRequest) {
        Client createdClient = clientService.createClient(createClientRequest.clientName(), createClientRequest.clientEmail(), createClientRequest.phoneNumber(), createClientRequest.housingAddress());
        ClientResponse createdClientResponse = ClientResponse.from(createdClient);
        return createdClientResponse;
    }
}
