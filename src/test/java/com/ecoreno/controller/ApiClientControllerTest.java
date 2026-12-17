package com.ecoreno.controller;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.ecoreno.configuration.SecurityConfig;
import com.ecoreno.model.client.Client;
import com.ecoreno.service.ClientService;

@WebMvcTest(ApiClientController.class)
@Import(SecurityConfig.class)
public class ApiClientControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;

    private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012",
            "14 rue des Mimosas, 66000 Perpignan");
    private Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234",
            "32 avenue Jean Jaurès, 34000 Montpellier");

    @Test
    void shouldReturnAllClients() throws Exception {
        when(clientService.findAllClients()).thenReturn(List.of(clientOne, clientTwo));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/clients").with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[1].clientName").value("Emma Laurent"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[1].clientEmail").value("emma.laurent@example.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].clientName").value("Lucas Petit"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].clientEmail").value("lucas.petit@example.com"));
    }

    @Test
    void shouldReturnCreatedWhenClientIsCreated() throws Exception {
        when(clientService.createClient("Lucas Petit", "lucas.petit@example.com", "0656789012",
                "14 rue des Mimosas, 66000 Perpignan")).thenReturn(clientOne);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/clients")
                .with(SecurityMockMvcRequestPostProcessors.jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "clientName": "Lucas Petit",
                                "clientEmail": "lucas.petit@example.com",
                                "phoneNumber": "0656789012",
                                "housingAddress": "14 rue des Mimosas, 66000 Perpignan"
                            }
                        """))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.clientName").value("Lucas Petit"));

    }

    @Test
    void shouldReturnBadRequestWhenInvalidForm() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/clients")
                .with(SecurityMockMvcRequestPostProcessors.jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "clientName": "Lucas Petit",
                                "clientEmail": "mauvais-email",
                                "phoneNumber": "0656789012",
                                "housingAddress": "14 rue des Mimosas, 66000 Perpignan"
                            }
                        """))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(400));
    }
}
