package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRenovationRequest(
        @Schema(example = "uuid") @NotNull UUID clientId,
        @NotBlank String description,
        @NotNull RenovationType renovationType) { }
