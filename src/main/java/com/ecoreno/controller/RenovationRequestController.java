package com.ecoreno.controller;

import com.ecoreno.service.ClientService;
import com.ecoreno.service.EmployeeService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

import org.springframework.ui.Model;

@Controller
public class RenovationRequestController {

    private final ClientService clientService;
    private final RenovationRequestService renovationRequestService;
    private final EmployeeService employeeService;

    public RenovationRequestController(RenovationRequestService renovationRequestService, ClientService clientService, EmployeeService employeeService) {
        this.renovationRequestService = renovationRequestService;
        this.clientService = clientService;
        this.employeeService = employeeService;
    }

    @GetMapping("/")
    public String listOfAllRenovationRequest(@RequestParam(required = false) Status status,
            @RequestParam(required = false) RenovationType renovationType, Model model) {
        model.addAttribute("renovationRequests",
                renovationRequestService.filterListByStatusAndOrType(status, renovationType));
        model.addAttribute("listAllStatus", Status.values());
        model.addAttribute("listAllType", RenovationType.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", renovationType);
        return "renovationRequests";
    }

    @GetMapping("/demandes/nouvelle")
    public String showRenovationRequestForm(Model model) {
        model.addAttribute("listAllClient", clientService.findAllClients());
        model.addAttribute("listAllType", RenovationType.values());
        return "newRenovationRequest";
    }

    @PostMapping("/demandes/nouvelle")
    public String createRenovationRequest(@RequestParam UUID client, @RequestParam RenovationType renovationType,
            @RequestParam String description, Authentication authentication) {
        renovationRequestService.createRenovationRequest(description, renovationType, client, authentication.getName());
        return "redirect:/";
    }

    @GetMapping("/demandes/{id}")
    public String showRenovationRequestWithId(@PathVariable UUID id, Model model, Authentication authentication) {
        RenovationRequest renovationRequestById = renovationRequestService.findRenovationRequestById(id);
        List<Status> statusList = Arrays.stream(Status.values())
                .filter(status -> renovationRequestById.getStatus().validTransitionStatus(status)).toList();
        List<Employee> employees = employeeService.findAllEmployees();
        String employeeEmail = authentication.getName();
        Employee connectedEmployee = employeeService.getEmployee(employeeEmail);
        boolean canUpdate = renovationRequestService.adminOrResponsibleEmployee(connectedEmployee, renovationRequestById);
        boolean canReassign = connectedEmployee.getRole() == Role.ADMIN;
        model.addAttribute("renovationRequestById", renovationRequestById);
        model.addAttribute("statusList", statusList);
        model.addAttribute("employees", employees);
        model.addAttribute("canUpdate", canUpdate);
        model.addAttribute("canReassign", canReassign);
        return "renovationRequestById";
    }

    @PostMapping("/demandes/{id}")
    public String updateRenovationRequest(@PathVariable UUID id, @RequestParam(required = false) Status status,
            @RequestParam String description,
            @RequestParam(required = false) BigDecimal estimatedAmount,
            Authentication authentication,
            @RequestParam(required = false) String newResponsibleEmail) {
        renovationRequestService.updateRenovationRequest(id, status, description, estimatedAmount,
                authentication.getName(), newResponsibleEmail);
        return "redirect:/demandes/" + id;
    }
}
