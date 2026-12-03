package com.ecoreno.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.repository.RenovationRequestRepository;

@ExtendWith(MockitoExtension.class)
public class RenovationRequestServiceTest {

    @Mock 
    private RenovationRequestRepository renovationRequestRepository;

    private RenovationRequestService renovationRequestService;

    @BeforeEach 
    void setUp() {
        renovationRequestService = new RenovationRequestService(renovationRequestRepository);
    }

    @Test 
    void returnsAllRenovationRequest() {
        Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012", "14 rue des Mimosas, 66000 Perpignan");
        Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234", "32 avenue Jean Jaurès, 34000 Montpellier");
        Employee employeeOne = new Employee("Nicolas Bernard", "nicolas.bernard@ecoreno.test", "goodPassword", Role.EMPLOYE);
        Employee employeeTwo = new Employee("Julie Moreau", "julie.moreau@ecoreno.test", "goodPassword", Role.ADMIN);
        RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008", "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.", RenovationType.ISOLATION, clientOne, employeeTwo);
        RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009", "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.", RenovationType.CHAUFFAGE, clientTwo, employeeOne);
        when(renovationRequestRepository.findAll()).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.findAllRenovationRequest();

        assertThat(result).containsExactly(renovationRequestOne, renovationRequestTwo);
    }
}
