package com.ecoreno.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecoreno.model.employee.Employee;
import com.ecoreno.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> findAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployee(String employeeEmail) {
       return employeeRepository.findByEmail(employeeEmail).orElseThrow(() -> new IllegalStateException("Employé introuvable"));
    }
}
