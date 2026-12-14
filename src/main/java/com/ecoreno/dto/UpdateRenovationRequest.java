package com.ecoreno.dto;

import java.math.BigDecimal;

import com.ecoreno.model.renovationrequest.Status;

public record UpdateRenovationRequest(Status status, String description, BigDecimal estimatedAmount, String newResponsibleEmail) { }
