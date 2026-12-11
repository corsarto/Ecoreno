package com.ecoreno.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecoreno.model.client.Client;
import com.ecoreno.repository.ClientRepository;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public List<Client> findAllClients() {
        return repository.findAll();
    }

    public Client createClient(String clientName, String clientEmail, String phoneNumber, String housingAddress) {
      Client newClient = new Client(clientName, clientEmail, phoneNumber, housingAddress);
      return repository.save(newClient);  
    }
}
