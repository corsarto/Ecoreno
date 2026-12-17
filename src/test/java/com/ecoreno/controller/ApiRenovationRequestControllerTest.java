package com.ecoreno.controller;

import static org.mockito.Mockito.when;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.ecoreno.configuration.SecurityConfig;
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
import com.ecoreno.service.RenovationRequestService;

@WebMvcTest(ApiRenovationRequestController.class)
@Import(SecurityConfig.class)
public class ApiRenovationRequestControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private RenovationRequestService renovationRequestService;

        private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012",
                        "14 rue des Mimosas, 66000 Perpignan");
        private Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234",
                        "32 avenue Jean Jaurès, 34000 Montpellier");
        private Employee employeeOne = new Employee("Nicolas", "nicolas.bernard@ecoreno.test", "goodPassword",
                        Role.EMPLOYE);
        private Employee employeeTwo = new Employee("Julie", "julie.moreau@ecoreno.test", "goodPassword", Role.ADMIN);
        private RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008",
                        "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
                        RenovationType.ISOLATION, clientOne, employeeTwo);
        private RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009",
                        "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.",
                        RenovationType.CHAUFFAGE, clientTwo, employeeOne);

        @Test
        void shouldReturnUnauthorizedWhenNoTokenIsGiven() throws Exception {
                mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes"))
                                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        }

        @Test
        void shouldReturnAllRenovationRequestsWhenNoFilterIsGiven() throws Exception {
                when(renovationRequestService.filterListByStatusAndOrType(null, null))
                                .thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes")
                                .with(SecurityMockMvcRequestPostProcessors.jwt()))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].reference").value("REQ-2026-11-008"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$[1].client").value("Emma Laurent"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].employee").value("Julie"));
        }

        @Test
        void shouldReturnFilteredRenovationRequestsWhenStatusAndTypeAreGiven() throws Exception {
                when(renovationRequestService.filterListByStatusAndOrType(Status.RECUE, RenovationType.CHAUFFAGE))
                                .thenReturn(List.of(renovationRequestTwo));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes").param("status", "RECUE")
                                .param("renovationType", "CHAUFFAGE").with(SecurityMockMvcRequestPostProcessors.jwt()))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].client").value("Emma Laurent"));

        }

        @Test
        void shouldReturnCreatedWhenRequestIsValid() throws Exception {
                UUID clientId = UUID.randomUUID();
                when(renovationRequestService.createRenovationRequest(
                                "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
                                RenovationType.ISOLATION, clientId, "user")).thenReturn(renovationRequestOne);

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/demandes")
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                """
                                                                {
                                                                    "clientId": "%s",
                                                                    "description": "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
                                                                    "renovationType": "ISOLATION"
                                                                }
                                                                """
                                                                .formatted(clientId)))
                                .andExpect(MockMvcResultMatchers.status().isCreated())
                                .andExpect(MockMvcResultMatchers.jsonPath("reference").value("REQ-2026-11-008"))
                                .andExpect(MockMvcResultMatchers.jsonPath("status").value("RECUE"))
                                .andExpect(MockMvcResultMatchers.jsonPath("client").value("Lucas Petit"));

        }

        @Test
        void shouldReturnBadRequestWhenClientIsUnknown() throws Exception {
                UUID clientId = UUID.randomUUID();
                when(renovationRequestService.createRenovationRequest(
                                "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
                                RenovationType.ISOLATION, clientId, "user"))
                                .thenThrow(new IllegalArgumentException("Client introuvable"));

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/demandes")
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                """
                                                                {
                                                                    "clientId": "%s",
                                                                    "description": "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
                                                                    "renovationType": "ISOLATION"
                                                                }
                                                                """
                                                                .formatted(clientId)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                                .andExpect(MockMvcResultMatchers.jsonPath("code").value(400))
                                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Client introuvable"));
        }

        @Test
        void shouldReturnOkWhenRequestExists() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.findRenovationRequestById(renovationRequestId))
                                .thenReturn(renovationRequestOne);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt()))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("reference").value("REQ-2026-11-008"));
        }

        @Test
        void shouldReturnNotFoundWhenIdUnknown() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.findRenovationRequestById(renovationRequestId))
                                .thenThrow(new RenovationRequestNotFoundException("Demande introuvable"));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt()))
                                .andExpect(MockMvcResultMatchers.status().isNotFound())
                                .andExpect(MockMvcResultMatchers.jsonPath("code").value(404))
                                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Demande introuvable"));
        }

        @Test
        void shouldReturnOkWhenRenovationRequestUpdated() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.updateRenovationRequest(renovationRequestId, Status.EN_QUALIFICATION,
                                "Description modifier test", new BigDecimal("240.00"), "user", null))
                                .thenReturn(renovationRequestTwo);

                mockMvc.perform(MockMvcRequestBuilders
                                .put("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                """
                                                                {
                                                                "status": "EN_QUALIFICATION",
                                                                "description": "Description modifier test",
                                                                "estimatedAmount": 240.00
                                                                }
                                                                """))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        void shouldReturnForbiddenWhenEmployeeIsNotResponsible() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.updateRenovationRequest(renovationRequestId, Status.EN_QUALIFICATION,
                                "Description modifier test", new BigDecimal("240.00"), "user", null))
                                .thenThrow(new RenovationRequestForbiddenException("Modification impossible"));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                """
                                                                {
                                                                "status": "EN_QUALIFICATION",
                                                                "description": "Description modifier test",
                                                                "estimatedAmount": 240.00
                                                                }
                                                                """))
                                .andExpect(MockMvcResultMatchers.status().isForbidden())
                                .andExpect(MockMvcResultMatchers.jsonPath("code").value(403))
                                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Modification impossible"));
        }

        @Test
        void shouldReturnBadRequestWhenTransitionIsNotAllowed() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.updateRenovationRequest(renovationRequestId, Status.PLANIFIEE,
                                "Description modifier test", new BigDecimal("240.00"), "user", null))
                                .thenThrow(new RenovationRequestStatusTransitionBadRequestException(
                                                "Modification du statut impossible"));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                """
                                                                {
                                                                "status": "PLANIFIEE",
                                                                "description": "Description modifier test",
                                                                "estimatedAmount": 240.00
                                                                }
                                                                """))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                                .andExpect(MockMvcResultMatchers.jsonPath("code").value(400))
                                .andExpect(MockMvcResultMatchers.jsonPath("message")
                                                .value("Modification du statut impossible"));
        }

        @Test
        void shouldReturnBadRequestWhenEmployeeUnknown() throws Exception {
                UUID renovationRequestId = UUID.randomUUID();
                when(renovationRequestService.updateRenovationRequest(renovationRequestId, null, null, null, "user",
                                "unknown@ecoreno.test"))
                                .thenThrow(new EmployeeUnknownBadRequestException("L'employé n'est pas connu"));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/demandes/{id}", renovationRequestId)
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                        {
                                                                "newResponsibleEmail": "unknown@ecoreno.test"
                                                        }
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                                .andExpect(MockMvcResultMatchers.jsonPath("code").value(400))
                                .andExpect(MockMvcResultMatchers.jsonPath("message")
                                                .value("L'employé n'est pas connu"));
        }

        @Test
        void shouldReturnBadRequestWhenDescriptionIsMissing() throws Exception {
                mockMvc.perform(MockMvcRequestBuilders.post("/api/demandes")
                                .with(SecurityMockMvcRequestPostProcessors.jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    {
                                                        "clientId": "22222222-2222-2222-2222-000000000001",
                                                        "renovationType": "ISOLATION"
                                                    }
                                                """))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(400));
        }
}