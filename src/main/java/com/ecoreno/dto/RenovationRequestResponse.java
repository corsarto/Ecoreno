package com.ecoreno.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;

import io.swagger.v3.oas.annotations.media.Schema;

public record RenovationRequestResponse(
        @Schema(description = "Identifiant de la demande", example = "uuid") UUID id,
        @Schema(description = "Référence générée, au format REQ-AAAA-MM-NNN") String reference,
        @Schema(description = "Nom du client") String client,
        @Schema(description = "Type de travaux") RenovationType renovationType,
        @Schema(description = "Statut actuel") Status status,
        @Schema(description = "Nom de l'employé responsable") String employee,
        @Schema(description = "Description des travaux") String description,
        @Schema(description = "Montant estimé en euros, null tant qu'il n'est pas renseigné", example = "decimal") BigDecimal estimatedAmount) {
    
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
