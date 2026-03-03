package com.jwt.app.config;

import com.jwt.app.model.User;
import com.jwt.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataInitializer — seeds default ADMIN and EMPLOYEE users on startup.
 * This runs automatically when the application starts.
 *
 * Default credentials:
 *   ADMIN    → username: admin    | password: admin123
 *   EMPLOYEE → username: employee | password: emp123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create ADMIN user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✅ Default ADMIN user created → username: admin | password: admin123");
        }

        // Create EMPLOYEE user if not exists
        if (!userRepository.existsByUsername("employee")) {
            User emp = new User();
            emp.setUsername("employee");
            emp.setPassword(passwordEncoder.encode("emp123"));
            emp.setRole(User.Role.EMPLOYEE);
            userRepository.save(emp);
            System.out.println("✅ Default EMPLOYEE user created → username: employee | password: emp123");
        }
    }
}
