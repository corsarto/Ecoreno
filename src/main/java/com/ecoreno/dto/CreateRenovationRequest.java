package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRenovationRequest(@NotNull UUID clientId, @NotBlank String description, @NotNull RenovationType renovationType) { }
