package com.ecoreno.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecoreno.dto.CreateRenovationRequest;
import com.ecoreno.dto.RenovationRequestResponse;
import com.ecoreno.dto.UpdateRenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/demandes")
public class ApiRenovationRequestController {

    private final RenovationRequestService renovationRequestService;

    public ApiRenovationRequestController(RenovationRequestService renovationRequestService) {
        this.renovationRequestService = renovationRequestService;
    }

    @GetMapping
    public List<RenovationRequestResponse> listRenovationRequests(@RequestParam(required = false) Status status, @RequestParam(required = false) RenovationType renovationType) {
        List<RenovationRequest> renovationRequestList = renovationRequestService.filterListByStatusAndOrType(status, renovationType);
        List<RenovationRequestResponse> renovationResponseList = renovationRequestList.stream().map(renovationRequest -> RenovationRequestResponse.from(renovationRequest)).toList();
        return renovationResponseList;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RenovationRequestResponse createRenovationRequest(@RequestBody @Valid CreateRenovationRequest createRenovationRequest, Authentication authentication) {
        RenovationRequest createdRenovation = renovationRequestService.createRenovationRequest(createRenovationRequest.description(), createRenovationRequest.renovationType(), createRenovationRequest.clientId(), authentication.getName());
        RenovationRequestResponse createdRenovationResponse = RenovationRequestResponse.from(createdRenovation);
        return createdRenovationResponse;
    }

    @GetMapping("/{id}")
    public RenovationRequestResponse getRenovationRequest(@PathVariable UUID id) {
        RenovationRequest renovationRequestById = renovationRequestService.findRenovationRequestById(id);
        RenovationRequestResponse renovationRequestByIdResponse = RenovationRequestResponse.from(renovationRequestById);
        return renovationRequestByIdResponse;
    }

    @PutMapping("/{id}")
    public RenovationRequestResponse updateRenovationRequest(@PathVariable UUID id, @RequestBody UpdateRenovationRequest updateRenovationRequest, Authentication authentication) {
        RenovationRequest updatedRenovation = renovationRequestService.updateRenovationRequest(id, updateRenovationRequest.status(), updateRenovationRequest.description(), updateRenovationRequest.estimatedAmount(), authentication.getName(), updateRenovationRequest.newResponsibleEmail());
        RenovationRequestResponse updatedRenovationResponse = RenovationRequestResponse.from(updatedRenovation);
        return updatedRenovationResponse;
    }
}
