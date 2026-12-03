package com.ecoreno.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.repository.RenovationRequestRepository;

@Service
public class RenovationRequestService {

    private final RenovationRequestRepository renovationRequestRepository;

    public RenovationRequestService(RenovationRequestRepository renovationRequestRepository) {
        this.renovationRequestRepository = renovationRequestRepository;
    }

    public List<RenovationRequest> findAllRenovationRequest() {
        return renovationRequestRepository.findAll();
    }
}
