package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(description = "Token JWT à envoyer dans les autres requêtes, valable 1 heure") String token) { }
