package com.ecoreno.controller;

import static org.mockito.Mockito.when;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.ecoreno.configuration.SecurityConfig;
import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

@WebMvcTest(ApiRenovationRequestController.class)
@Import(SecurityConfig.class)
public class ApiRenovationRequestControllerTest {

    @Autowired 
    private MockMvc mockMvc;

    @MockitoBean 
    private RenovationRequestService renovationRequestService;

    private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012", "14 rue des Mimosas, 66000 Perpignan");
    private  Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234", "32 avenue Jean Jaurès, 34000 Montpellier");
    private Employee employeeOne = new Employee("Nicolas", "nicolas.bernard@ecoreno.test", "goodPassword", Role.EMPLOYE);
    private Employee employeeTwo = new Employee("Julie", "julie.moreau@ecoreno.test", "goodPassword", Role.ADMIN);
    private RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008", "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.", RenovationType.ISOLATION, clientOne, employeeTwo);
    private RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009", "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.", RenovationType.CHAUFFAGE, clientTwo, employeeOne);

    @Test 
    void shouldReturnUnauthorizedWhenNoTokenIsGiven() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes"))
            .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test 
    void shouldReturnAllRenovationRequestsWhenNoFilterIsGiven() throws Exception {
        when(renovationRequestService.filterListByStatusAndOrType(null, null)).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes").with(SecurityMockMvcRequestPostProcessors.jwt()))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].reference").value("REQ-2026-11-008"))
            .andExpect(MockMvcResultMatchers.jsonPath("$[1].client").value("Emma Laurent"))
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].employee").value("Julie"));
    }

    @Test 
    void shouldReturnFilteredRenovationRequestsWhenStatusAndTypeAreGiven() throws Exception{
        when(renovationRequestService.filterListByStatusAndOrType(Status.RECUE, RenovationType.CHAUFFAGE)).thenReturn(List.of(renovationRequestTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes").param("status", "RECUE").param("renovationType", "CHAUFFAGE").with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].client").value("Emma Laurent"));

    }
}