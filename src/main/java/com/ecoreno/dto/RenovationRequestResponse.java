package com.ecoreno.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;

import io.swagger.v3.oas.annotations.media.Schema;

public record RenovationRequestResponse(
        @Schema(description = "Identifiant de la demande", example = "00000000-0000-0000-0000-000000000000") UUID id,
        @Schema(description = "Référence générée : année, mois et numéro dans le mois", example = "REQ-AAAA-MM-NNN") String reference,
        @Schema(description = "Nom du client", example = "Prénom Nom") String client,
        @Schema(description = "Type de travaux", example = "ISOLATION") RenovationType renovationType,
        @Schema(description = "Statut actuel", example = "EN_QUALIFICATION") Status status,
        @Schema(description = "Nom de l'employé responsable", example = "Prénom") String employee,
        @Schema(description = "Description des travaux", example = "Description des travaux") String description,
        @Schema(description = "Montant estimé en euros, null tant qu'il n'est pas renseigné", example = "1234.56") BigDecimal estimatedAmount) {
    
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
