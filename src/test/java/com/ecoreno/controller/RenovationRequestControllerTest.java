package com.ecoreno.controller;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.ecoreno.exception.RenovationRequestNotFoundException;
import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.ClientService;
import com.ecoreno.service.EmployeeService;
import com.ecoreno.service.RenovationRequestService;

@WebMvcTest(RenovationRequestController.class)
public class RenovationRequestControllerTest {

    @Autowired 
    MockMvc mockMvc;

    @MockitoBean 
    private RenovationRequestService renovationRequestService;
    @MockitoBean 
    private ClientService clientService;
    @MockitoBean
    private EmployeeService employeeService;

    private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012", "14 rue des Mimosas, 66000 Perpignan");
    private  Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234", "32 avenue Jean Jaurès, 34000 Montpellier");
    private Employee employeeOne = new Employee("Nicolas Bernard", "nicolas.bernard@ecoreno.test", "goodPassword", Role.EMPLOYE);
    private Employee employeeTwo = new Employee("Julie Moreau", "julie.moreau@ecoreno.test", "goodPassword", Role.ADMIN);
    private RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008", "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.", RenovationType.ISOLATION, clientOne, employeeTwo);
    private RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009", "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.", RenovationType.CHAUFFAGE, clientTwo, employeeOne);

    @Test 
    @WithMockUser 
    void returnsAllListOfRenovationsRequest() throws Exception{
        when(renovationRequestService.filterListByStatusAndOrType(null, null)).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/"))
               .andExpect(MockMvcResultMatchers.status().isOk())
               .andExpect(MockMvcResultMatchers.view().name("renovationRequests"))
               .andExpect(MockMvcResultMatchers.model().attribute("renovationRequests", List.of(renovationRequestOne, renovationRequestTwo)));
    }

    @Test 
    @WithMockUser 
    void returnsFilteredRenovationRequestsWhenStatusAndTypeAreGiven() throws Exception{
        when(renovationRequestService.filterListByStatusAndOrType(Status.RECUE, RenovationType.CHAUFFAGE)).thenReturn(List.of(renovationRequestTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/").param("status", "RECUE").param("renovationType", "CHAUFFAGE"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("renovationRequests"))
                .andExpect(MockMvcResultMatchers.model().attribute("renovationRequests", List.of(renovationRequestTwo)));

    }

    @Test 
    @WithMockUser 
    void showNewRenovationRequest() throws Exception{
        when(clientService.findAllClients()).thenReturn(List.of(clientOne, clientTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/demandes/nouvelle"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("newRenovationRequest"))
                .andExpect(MockMvcResultMatchers.model().attribute("listAllClient", List.of(clientOne, clientTwo)))
                .andExpect(MockMvcResultMatchers.model().attribute("listAllType", RenovationType.values()));
    }

    @Test
    @WithMockUser(username = "julie.moreau@ecoreno.test")
    void redirectsToListWhenFormIsSubmitted() throws Exception{
        UUID clientId = UUID.randomUUID();
        mockMvc.perform(MockMvcRequestBuilders.post("/demandes/nouvelle").param("client", clientId.toString()).param("renovationType", "CHAUFFAGE").param("description", "Description test").with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/"));

        Mockito.verify(renovationRequestService).createRenovationRequest("Description test", RenovationType.CHAUFFAGE, clientId, "julie.moreau@ecoreno.test");
    }

    @Test 
    @WithMockUser(username = "nicolas.bernard@ecoreno.test")
    void showRenovationRequestWithId() throws Exception{
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestService.findRenovationRequestById(renovationRequestId)).thenReturn(renovationRequestOne);
        when(employeeService.getEmployee("nicolas.bernard@ecoreno.test")).thenReturn(employeeOne);

        mockMvc.perform(MockMvcRequestBuilders.get("/demandes/{id}", renovationRequestId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("renovationRequestById"))
                .andExpect(MockMvcResultMatchers.model().attribute("renovationRequestById", renovationRequestOne));
    }

    @Test 
    @WithMockUser 
    void returnsNotFoundWhenRenovationRequestIsUnknown() throws Exception{
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestService.findRenovationRequestById(renovationRequestId)).thenThrow(RenovationRequestNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/demandes/{id}", renovationRequestId))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    @WithMockUser(username = "nicolas.bernard@ecoreno.test")
    void redirectsToDetailWhenUpdateFormIsSubmitted() throws Exception{
        UUID renovationId = UUID.randomUUID();
        mockMvc.perform(MockMvcRequestBuilders.post("/demandes/{id}", renovationId).param("status", "EN_QUALIFICATION").param("description", "Description modifier").param("estimatedAmount", "287.00").with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/demandes/" + renovationId));

        Mockito.verify(renovationRequestService).updateRenovationRequest(renovationId, Status.EN_QUALIFICATION, "Description modifier", new BigDecimal("287.00"), "nicolas.bernard@ecoreno.test", null);
    }
}
