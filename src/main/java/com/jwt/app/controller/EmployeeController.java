package com.jwt.app.controller;

import com.jwt.app.model.Employee;
import com.jwt.app.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/employee")
@CrossOrigin(origins = "*")
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * GET /employee/profile
     * Get logged-in user's profile info — EMPLOYEE only
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        String role = auth.getAuthorities().iterator().next().getAuthority();

        Map<String, String> profile = new HashMap<>();
        profile.put("username", username);
        profile.put("role", role.replace("ROLE_", ""));
        profile.put("message", "Welcome, " + username + "! You are logged in as EMPLOYEE.");

        return ResponseEntity.ok(profile);
    }

    /**
     * GET /employee/all
     * View all employees (read-only) — EMPLOYEE only
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<Employee>> viewAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }

    /**
     * GET /employee/view/{id}
     * View a specific employee by ID — EMPLOYEE only
     */
    @GetMapping("/view/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> viewEmployee(@PathVariable Long id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            return ResponseEntity.ok(employee.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee not found with ID: " + id);
    }
}
