package com.ecoreno.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;

import io.swagger.v3.oas.annotations.media.Schema;

public record RenovationRequestResponse(
        @Schema(description = "Identifiant de la demande", example = "33333333-3333-3333-3333-000000000001") UUID id,
        @Schema(description = "Référence générée, au format REQ-AAAA-MM-NNN", example = "REQ-2026-11-003") String reference,
        @Schema(description = "Nom du client", example = "Camille Moreau") String client,
        @Schema(description = "Type de travaux", example = "ISOLATION") RenovationType renovationType,
        @Schema(description = "Statut actuel", example = "EN_QUALIFICATION") Status status,
        @Schema(description = "Nom de l'employé responsable", example = "John") String employee,
        @Schema(description = "Description des travaux", example = "Isolation des combles perdus") String description,
        @Schema(description = "Montant estimé en euros, null tant qu'il n'est pas renseigné", example = "5000.00") BigDecimal estimatedAmount) {
    
    public static RenovationRequestResponse from(RenovationRequest renovationRequest) {
        return new RenovationRequestResponse(
            renovationRequest.getId(),
            renovationRequest.getReference(),
            renovationRequest.getClient().getName(),
            renovationRequest.getRenovationType(),
            renovationRequest.getStatus(),
            renovationRequest.getEmployee().getName(),
            renovationRequest.getDescription(),
            renovationRequest.getEstimatedAmount()
        );
    }
}
