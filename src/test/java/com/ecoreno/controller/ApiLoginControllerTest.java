package com.ecoreno.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.ecoreno.configuration.SecurityConfig;
import com.ecoreno.service.JWTService;

@WebMvcTest(ApiLoginController.class)
@Import(SecurityConfig.class)
public class ApiLoginControllerTest {

    @Autowired 
    private MockMvc mockMvc;

    @MockitoBean 
    private JWTService jwtService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @Test 
    void shouldReturnOkWhenEmailAndPasswordAreValid() throws Exception{
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken("john@ecoreno.test", "goodPassword");
        when(authenticationManager.authenticate(any())).thenReturn(usernamePasswordAuthenticationToken);
        when(jwtService.generateToken(usernamePasswordAuthenticationToken)).thenReturn("fake-token");

        mockMvc.perform(MockMvcRequestBuilders
                    .post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                        "email": "john@ecoreno.test",
                        "password": "goodPassword"
                        }
                    """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.token").value("fake-token"));
    }

    @Test 
    void shouldReturnUnauthorizedWhenEmailAndPasswordAreInvalid() throws Exception{
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Unauthorized exception"));
        
        mockMvc.perform(MockMvcRequestBuilders
                    .post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                        "email": "john@ecoreno.test",
                        "password": "badPassword"
                        }
                    """))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());

    }
}
