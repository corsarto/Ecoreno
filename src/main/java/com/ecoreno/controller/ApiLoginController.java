package com.ecoreno.controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ecoreno.dto.ErrorResponse;
import com.ecoreno.dto.LoginRequest;
import com.ecoreno.dto.LoginResponse;
import com.ecoreno.service.JWTService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Authentification", description = "Connexion à l'API et obtention du token")
@RestController
public class ApiLoginController {

    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;

    public ApiLoginController(JWTService jwtService, AuthenticationManager authenticationManager) {
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Operation(summary = "Se connecter",
            description = "Seul endpoint accessible sans token. Copier le token reçu dans « Authorize » pour appeler les autres endpoints. Il est valable 1 heure.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Connexion réussie, le token est renvoyé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "JSON illisible", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect (réponse sans contenu)", content = @Content)
    @PostMapping("/api/auth/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password());
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        String token = jwtService.generateToken(authentication);
        return new LoginResponse(token);
    }
}
