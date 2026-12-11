package com.ecoreno.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(@NotBlank String clientName, @NotBlank @Email String clientEmail, String phoneNumber,
        @NotBlank String housingAddress) {
}
