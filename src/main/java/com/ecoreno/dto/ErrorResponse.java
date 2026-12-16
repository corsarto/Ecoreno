package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(
        @Schema(description = "Code HTTP de l'erreur") int code,
        @Schema(description = "Explication de l'erreur") String message) { }
