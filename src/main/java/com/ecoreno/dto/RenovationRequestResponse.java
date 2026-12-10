package com.ecoreno.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;

public record RenovationRequestResponse(UUID id, String reference, String client, RenovationType renovationType, Status status, String employee, String description, BigDecimal estimatedAmount) {
    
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
