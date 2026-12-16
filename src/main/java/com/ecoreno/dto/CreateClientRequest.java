package com.ecoreno.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(
        @NotBlank String clientName,
        @Schema(example = "string") @NotBlank @Email String clientEmail,
        String phoneNumber,
        @NotBlank String housingAddress) {
}
