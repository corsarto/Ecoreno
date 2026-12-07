package com.ecoreno.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.repository.RenovationRequestRepository;

@ExtendWith(MockitoExtension.class)
public class RenovationRequestServiceTest {

    @Mock 
    private RenovationRequestRepository renovationRequestRepository;

    private RenovationRequestService renovationRequestService;
    private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012", "14 rue des Mimosas, 66000 Perpignan");
    private  Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234", "32 avenue Jean Jaurès, 34000 Montpellier");
    private Employee employeeOne = new Employee("Nicolas Bernard", "nicolas.bernard@ecoreno.test", "goodPassword", Role.EMPLOYE);
    private Employee employeeTwo = new Employee("Julie Moreau", "julie.moreau@ecoreno.test", "goodPassword", Role.ADMIN);
    private RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008", "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.", RenovationType.ISOLATION, clientOne, employeeTwo);
    private RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009", "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.", RenovationType.CHAUFFAGE, clientTwo, employeeOne);
    

    @BeforeEach 
    void setUp() {
        renovationRequestService = new RenovationRequestService(renovationRequestRepository);
    }

    @Test 
    void returnsAllRenovationRequest() {   
        when(renovationRequestRepository.findAll()).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(null, null);

        assertThat(result).containsExactly(renovationRequestOne, renovationRequestTwo);
    }

    @Test 
    void returnsRenovationsRequestFilteredByStatus() {
        when(renovationRequestRepository.findByStatus(Status.RECUE)).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(Status.RECUE, null);

        assertThat(result).containsExactly(renovationRequestOne, renovationRequestTwo);
    }

    @Test 
    void returnsRenovationRequestFilteredByType() {
        when(renovationRequestRepository.findByRenovationType(RenovationType.CHAUFFAGE)).thenReturn(List.of(renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(null, RenovationType.CHAUFFAGE);

        assertThat(result).containsExactly(renovationRequestTwo);
    }

    @Test 
    void returnsRenovationsRequestFilteredByStatusAndType() {
        when(renovationRequestRepository.findByStatusAndRenovationType(Status.RECUE, RenovationType.CHAUFFAGE)).thenReturn(List.of(renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(Status.RECUE, RenovationType.CHAUFFAGE);

        assertThat(result).containsExactly(renovationRequestTwo);
    }

    @Test 
    void returnsGeneratedReference() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-"));
        String prefixTest = "REQ-" + date;
        when(renovationRequestRepository.countByReferenceStartingWith(prefixTest)).thenReturn(3L);

        String result = renovationRequestService.generateReference();

        assertThat(result).isEqualTo(prefixTest + "004");
    }
}
