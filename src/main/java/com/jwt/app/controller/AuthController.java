package com.jwt.app.controller;

import com.jwt.app.model.AuthDTO;
import com.jwt.app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new user (ADMIN or EMPLOYEE)
     *
     * Body: { "username": "john", "password": "pass123", "role": "ADMIN" }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthDTO.RegisterRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthDTO.MessageResponse(e.getMessage()));
        }
    }

    /**
     * POST /api/auth/login
     * Login and receive JWT token
     *
     * Body: { "username": "john", "password": "pass123" }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDTO.LoginRequest request) {
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthDTO.MessageResponse(e.getMessage()));
        }
    }
}
