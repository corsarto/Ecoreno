package com.ecoreno.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecoreno.dto.RenovationRequestResponse;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

@RestController
public class ApiRenovationRequestController {

    private final RenovationRequestService renovationRequestService;

    public ApiRenovationRequestController(RenovationRequestService renovationRequestService) {
        this.renovationRequestService = renovationRequestService;
    }

    @GetMapping("/api/demandes")
    public List<RenovationRequestResponse> listRenovationRequests(@RequestParam(required = false) Status status, @RequestParam(required = false) RenovationType renovationType) {
        List<RenovationRequest> renovationRequestList = renovationRequestService.filterListByStatusAndOrType(status, renovationType);
        List<RenovationRequestResponse> renovationResponseList = renovationRequestList.stream().map(renovationRequest -> RenovationRequestResponse.from(renovationRequest)).toList();
        return renovationResponseList;
    }
}
