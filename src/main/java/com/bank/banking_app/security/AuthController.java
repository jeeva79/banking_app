package com.bank.banking_app.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // =============================================
    // 1. REGISTER
    // POST /api/auth/register
    // =============================================
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestBody UserRequest request) {

        Map<String, Object> response =
                authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =============================================
    // 2. LOGIN
    // POST /api/auth/login
    // =============================================
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody UserRequest request) {

        Map<String, Object> response =
                authService.login(request);
        return ResponseEntity.ok(response);
    }

    // =============================================
    // 3. CHANGE PASSWORD
    // PUT /api/auth/change-password
    // =============================================
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestParam String username,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {

        String message = authService.changePassword(
                username, oldPassword, newPassword
        );
        return ResponseEntity.ok(message);
    }

    // =============================================
    // 4. DEACTIVATE USER (Admin only)
    // PUT /api/auth/deactivate/{userId}
    // =============================================
    @PutMapping("/deactivate/{userId}")
    public ResponseEntity<String> deactivateUser(
            @PathVariable Long userId) {

        String message = authService.deactivateUser(userId);
        return ResponseEntity.ok(message);
    }
}