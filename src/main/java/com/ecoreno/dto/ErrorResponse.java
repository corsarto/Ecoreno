package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(
        @Schema(description = "Code HTTP de l'erreur", example = "400") int code,
        @Schema(description = "Explication de l'erreur", example = "Client introuvable") String message) { }
