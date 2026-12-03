package com.ecoreno.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

import org.springframework.ui.Model;

@Controller 
public class RenovationRequestController {

    private final RenovationRequestService renovationRequestService;

    public RenovationRequestController(RenovationRequestService renovationRequestService) {
        this.renovationRequestService = renovationRequestService;
    } 

    @GetMapping("/")
    public String listOfAllRenovationRequest(@RequestParam(required = false) Status status, @RequestParam(required = false) RenovationType renovationType, Model model) {
        model.addAttribute("renovationRequests", renovationRequestService.filterListByStatusAndOrType(status, renovationType));
        model.addAttribute("listAllStatus", Status.values());
        model.addAttribute("listAllType", RenovationType.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", renovationType);
        return "renovationRequests";
    }
}
