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
import com.ecoreno.dto.ErrorResponse;
import com.ecoreno.model.client.Client;
import com.ecoreno.service.ClientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Clients", description = "Consultation et création des clients")
@ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré (réponse sans contenu)", content = @Content)
@RestController
@RequestMapping("/api/clients")
public class ApiClientController {

    private final ClientService clientService;

    public ApiClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @Operation(summary = "Lister les clients",
            description = "Renvoie tous les clients. L'id d'un client sert ensuite à créer une demande de rénovation.")
    @ApiResponse(responseCode = "200", description = "Liste des clients, vide s'il n'y en a aucun", useReturnTypeSchema = true)
    @GetMapping
    public List<ClientResponse> allClient() {
        List<Client> clientList = clientService.findAllClients();
        List<ClientResponse> clientListResponse = clientList.stream().map(client -> ClientResponse.from(client)).toList();
        return clientListResponse;
    }

    @Operation(summary = "Créer un client",
            description = "Le nom, l'email et l'adresse du logement sont obligatoires, le téléphone est facultatif.")
    @ApiResponse(responseCode = "201", description = "Client créé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Champ obligatoire absent ou vide, ou email mal formé. Un JSON illisible renvoie aussi 400, mais sans ce format.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 400, \"message\": \"clientName : ne doit pas être vide\"}")))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse createClient(@RequestBody @Valid CreateClientRequest createClientRequest) {
        Client createdClient = clientService.createClient(createClientRequest.clientName(), createClientRequest.clientEmail(), createClientRequest.phoneNumber(), createClientRequest.housingAddress());
        ClientResponse createdClientResponse = ClientResponse.from(createdClient);
        return createdClientResponse;
    }
}
