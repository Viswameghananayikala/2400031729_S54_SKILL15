package com.jwt.app.controller;

import com.jwt.app.model.Employee;
import com.jwt.app.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * GET /admin/all
     * Get all employees — ADMIN only
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }

    /**
     * POST /admin/add
     * Add a new employee — ADMIN only
     *
     * Body: { "name": "Alice", "email": "alice@corp.com", "department": "IT", "designation": "Engineer" }
     */
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addEmployee(@RequestBody Employee employee) {
        try {
            Employee saved = employeeRepository.save(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error adding employee: " + e.getMessage());
        }
    }

    /**
     * DELETE /admin/delete/{id}
     * Delete an employee by ID — ADMIN only
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        if (!employeeRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found with ID: " + id);
        }
        employeeRepository.deleteById(id);
        return ResponseEntity.ok("Employee with ID " + id + " deleted successfully.");
    }
}
