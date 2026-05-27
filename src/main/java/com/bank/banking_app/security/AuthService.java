package com.bank.banking_app.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    // =============================================
    // 1. REGISTER
    // =============================================
    @Transactional
    public Map<String, Object> register(UserRequest request) {

        // Check username not taken
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException(
                    "Username already taken: " + request.getUsername()
            );
        }

        // Validate password length
        if (request.getPassword().length() < 6) {
            throw new RuntimeException(
                    "Password must be at least 6 characters"
            );
        }

        // Set role
        UserRole role = UserRole.CUSTOMER;
        if (request.getRole() != null &&
                !request.getRole().isEmpty()) {
            role = UserRole.valueOf(request.getRole());
        }

        // Create user with encrypted password
        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                role,
                request.getAccountId()
        );

        User savedUser = userRepository.save(user);

        // Generate token immediately after register
        String token = jwtUtil.generateToken(
                savedUser.getUsername(),
                savedUser.getRole().name()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("userId", savedUser.getUserId());
        response.put("username", savedUser.getUsername());
        response.put("role", savedUser.getRole());
        response.put("token", token);

        return response;
    }

    // =============================================
    // 2. LOGIN
    // =============================================
    public Map<String, Object> login(UserRequest request) {

        // Step 1 - find user first
        User user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException(
                        "Invalid username or password"
                ));

        // Step 2 - check user is active
        if (!user.isActive()) {
            throw new RuntimeException(
                    "Your account is deactivated. Contact bank"
            );
        }

        // Step 3 - manually verify password with BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new RuntimeException(
                    "Invalid username or password"
            );
        }

        // Step 4 - update last login time
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Step 5 - generate JWT token
        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        // Step 6 - return response
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("userId", user.getUserId());
        response.put("username", user.getUsername());
        response.put("role", user.getRole());
        response.put("accountId", user.getAccountId());
        response.put("token", token);
        response.put("tokenType", "Bearer");

        return response;
    }
    // =============================================
    // 3. CHANGE PASSWORD
    // =============================================
    @Transactional
    public String changePassword(String username,
                                 String oldPassword,
                                 String newPassword) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        "User not found"
                ));

        // Verify old password
        if (!passwordEncoder.matches(
                oldPassword, user.getPassword())) {
            throw new RuntimeException(
                    "Old password is incorrect"
            );
        }

        // Validate new password
        if (newPassword.length() < 6) {
            throw new RuntimeException(
                    "New password must be at least 6 characters"
            );
        }

        // Cannot use same password
        if (passwordEncoder.matches(
                newPassword, user.getPassword())) {
            throw new RuntimeException(
                    "New password cannot be same as old password"
            );
        }

        // Save new encrypted password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "Password changed successfully";
    }

    // =============================================
    // 4. DEACTIVATE USER
    // =============================================
    @Transactional
    public String deactivateUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found"
                ));

        user.setActive(false);
        userRepository.save(user);

        return "User deactivated successfully";
    }
}