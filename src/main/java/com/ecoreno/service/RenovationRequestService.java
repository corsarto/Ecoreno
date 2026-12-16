package com.ecoreno.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ecoreno.exception.EmployeeUnknownBadRequestException;
import com.ecoreno.exception.RenovationRequestForbiddenException;
import com.ecoreno.exception.RenovationRequestNotFoundException;
import com.ecoreno.exception.RenovationRequestStatusTransitionBadRequestException;
import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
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

    public RenovationRequestService(RenovationRequestRepository renovationRequestRepository,
            ClientRepository clientRepository, EmployeeRepository employeeRepository) {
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

    public RenovationRequest createRenovationRequest(String description, RenovationType renovationType, UUID clientId,
            String employeeEmail) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable"));
        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new IllegalStateException("Employé introuvable"));
        RenovationRequest newRenovationRequest = new RenovationRequest(generateReference(), description, renovationType,
                client, employee);
        return renovationRequestRepository.save(newRenovationRequest);
    }

    public RenovationRequest findRenovationRequestById(UUID id) {
        RenovationRequest renovationRequest = renovationRequestRepository.findById(id)
                .orElseThrow(() -> new RenovationRequestNotFoundException("Demande de rénovation introuvable"));
        return renovationRequest;
    }

    public RenovationRequest updateRenovationRequest(UUID id, Status status, String description,
            BigDecimal estimatedAmount, String employeeEmail, String newResponsibleEmail) {
        RenovationRequest renovationRequest = findRenovationRequestById(id);
        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new IllegalStateException("Employé introuvable"));
        if (!adminOrResponsibleEmployee(employee, renovationRequest)) {
            throw new RenovationRequestForbiddenException("Modification interdite");
        }
        if (status != null && !renovationRequest.getStatus().validTransitionStatus(status)) {
            throw new RenovationRequestStatusTransitionBadRequestException("Modification du statut impossible");
        }
        changeEmployee(newResponsibleEmail, renovationRequest, employee);
        if (status != null) {
            renovationRequest.setStatus(status);
        }
        if (description != null) {
            renovationRequest.setDescription(description);
        }
        if (estimatedAmount != null) {
            renovationRequest.setEstimatedAmount(estimatedAmount);
        }
        if (renovationRequest.getEstimatedAmount() == null && renovationRequest.getStatus() != Status.RECUE) {
            BigDecimal baseAmount = renovationRequest.getRenovationType().getBaseAmount();
            renovationRequest.setEstimatedAmount(baseAmount);
        }
        return renovationRequestRepository.save(renovationRequest);
    }

    public boolean adminOrResponsibleEmployee(Employee employee, RenovationRequest renovationRequest) {
        return renovationRequest.getEmployee().getEmail().equals(employee.getEmail())
                || employee.getRole() == Role.ADMIN;
    }

    private void changeEmployee(String newResponsibleEmail, RenovationRequest renovationRequest, Employee employee) {
        if (newResponsibleEmail == null || newResponsibleEmail.isBlank()) {
            return;
        }
        if (employee.getRole().equals(Role.EMPLOYE)) {
            throw new RenovationRequestForbiddenException("Seul un administrateur peut réassigner une demande");
        }
        Employee newEmployee = employeeRepository.findByEmail(newResponsibleEmail)
                .orElseThrow(() -> new EmployeeUnknownBadRequestException("L'employé n'est pas reconnu."));
        renovationRequest.setEmployee(newEmployee);
    }
}
