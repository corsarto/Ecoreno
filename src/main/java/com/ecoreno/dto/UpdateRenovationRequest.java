package com.ecoreno.dto;

import java.math.BigDecimal;

import com.ecoreno.model.renovationrequest.Status;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateRenovationRequest(
        @Schema(description = "Nouveau statut, selon les changements autorisés") Status status,
        @Schema(description = "Nouvelle description") String description,
        @Schema(description = "Montant estimé en euros", example = "decimal") BigDecimal estimatedAmount,
        @Schema(description = "Email du nouvel employé responsable, réservé aux administrateurs") String newResponsibleEmail) { }
