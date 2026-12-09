package com.ecoreno.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ecoreno.exception.RenovationRequestNotFoundException;
import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeeRepository;
import com.ecoreno.repository.RenovationRequestRepository;

@Service
public class RenovationRequestService {

    private final RenovationRequestRepository renovationRequestRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    public RenovationRequestService(RenovationRequestRepository renovationRequestRepository, ClientRepository clientRepository, EmployeeRepository employeeRepository) {
        this.renovationRequestRepository = renovationRequestRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<RenovationRequest> filterListByStatusAndOrType(Status status, RenovationType renovationType) {

        if (status != null && renovationType != null) {
            return renovationRequestRepository.findByStatusAndRenovationType(status, renovationType);
        } else if (status != null) {
            return renovationRequestRepository.findByStatus(status);
        } else if (renovationType != null) {
            return renovationRequestRepository.findByRenovationType(renovationType);
        }
        return renovationRequestRepository.findAll();
    }

    public String generateReference() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-"));
        String prefix = "REQ-" + date;
        long monthlyCount = renovationRequestRepository.countByReferenceStartingWith(prefix);
        long nextNumber = monthlyCount + 1;
        return prefix + String.format("%03d", nextNumber);
    }

    public RenovationRequest createRenovationRequest(String description, RenovationType renovationType, UUID clientId, String employeeEmail) {
        Client client  = clientRepository.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client introuvable"));
        Employee employee = employeeRepository.findByEmail(employeeEmail).orElseThrow(() -> new IllegalStateException("Employé introuvable"));
        RenovationRequest newRenovationRequest = new RenovationRequest(generateReference(), description, renovationType, client, employee);
        return renovationRequestRepository.save(newRenovationRequest);
    }

    public RenovationRequest findRenovationRequestById(UUID id) {
        RenovationRequest renovationRequest = renovationRequestRepository.findById(id).orElseThrow(() -> new RenovationRequestNotFoundException("Demande de rénovation introuvable"));
        return renovationRequest;
    }
}
