package com.aislinnrentals.api.controller;

import com.aislinnrentals.api.dto.request.ForgotPasswordRequest;
import com.aislinnrentals.api.dto.request.LoginRequest;
import com.aislinnrentals.api.dto.request.ResetPasswordRequest;
import com.aislinnrentals.api.dto.response.TokenResponse;
import com.aislinnrentals.api.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        String token = authService.authenticate(req);
        if (token == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(new TokenResponse(token));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest req) {
        boolean ok = authService.resetPassword(req);
        if (!ok) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok().build();
    }
}
