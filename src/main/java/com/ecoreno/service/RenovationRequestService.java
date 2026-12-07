package com.ecoreno.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.repository.RenovationRequestRepository;

@Service
public class RenovationRequestService {

    private final RenovationRequestRepository renovationRequestRepository;

    public RenovationRequestService(RenovationRequestRepository renovationRequestRepository) {
        this.renovationRequestRepository = renovationRequestRepository;
    }

    public List<RenovationRequest> filterListByStatusAndOrType(Status status, RenovationType renovationType) {

        if (status != null && renovationType != null) {
            return renovationRequestRepository.findByStatusAndRenovationType(status, renovationType);
        } else if (status != null) {
            return renovationRequestRepository.findByStatus(status);
        } else if (renovationType != null) {
            return renovationRequestRepository.findByRenovationType(renovationType);
        }
        return renovationRequestRepository.findAll();
    }

    public String generateReference() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-"));
        String prefix = "REQ-" + date;
        long monthlyCount = renovationRequestRepository.countByReferenceStartingWith(prefix);
        long nextNumber = monthlyCount + 1;
        return prefix + String.format("%03d", nextNumber);
    }
}
