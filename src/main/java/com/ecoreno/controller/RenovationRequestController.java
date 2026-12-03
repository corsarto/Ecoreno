package com.ecoreno.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecoreno.service.RenovationRequestService;

import org.springframework.ui.Model;

@Controller 
public class RenovationRequestController {

    private final RenovationRequestService renovationRequestService;

    public RenovationRequestController(RenovationRequestService renovationRequestService) {
        this.renovationRequestService = renovationRequestService;
    } 

    @GetMapping("/")
    public String listOfAllRenovationRequest(Model model) {
        model.addAttribute("renovationRequests", renovationRequestService.filterListByStatusAndOrType(null, null));
        return "renovationRequests";
    }
}
