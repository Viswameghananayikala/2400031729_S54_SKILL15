package com.jwt.app.service;

import com.jwt.app.model.AuthDTO;
import com.jwt.app.model.User;
import com.jwt.app.repository.UserRepository;
import com.jwt.app.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * Register a new user with a role
     */
    public AuthDTO.MessageResponse register(AuthDTO.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Parse role from string
        try {
            user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role. Use ADMIN or EMPLOYEE.");
        }

        userRepository.save(user);
        return new AuthDTO.MessageResponse("User registered successfully with role: " + user.getRole());
    }

    /**
     * Login and return JWT token
     */
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest request) {
        try {
            // Authenticate using Spring Security
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );
        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid username or password.");
        }

        // Load user to get role
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found."));

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthDTO.LoginResponse(
                token,
                user.getUsername(),
                user.getRole().name(),
                "Login successful!"
        );
    }
}
