package com.ecoreno.dto;

import java.util.UUID;

import com.ecoreno.model.renovationrequest.RenovationType;

public record CreateRenovationRequest(UUID clientId, String description, RenovationType renovationType) { }
