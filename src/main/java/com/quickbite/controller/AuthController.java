package com.quickbite.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.dto.LoginRequest;
import com.quickbite.dto.LoginResponse;
import com.quickbite.service.AuthService;
import com.quickbite.service.OtpService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
	private OtpService otpService;

    public AuthController(AuthService authService, OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        LoginResponse response =
                authService.login(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    
    @PostMapping("/verify-signup-otp")
    public ResponseEntity<?> verifySignupOtp(@RequestBody Map<String, String> payload) {
        otpService.verifySignupOtp(payload.get("email"), payload.get("otp"));
        return ResponseEntity.ok(Map.of("message", "Email verified successfully! You can now log in."));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody Map<String, String> payload) {
        String purpose = payload.getOrDefault("purpose", "SIGNUP");
        otpService.sendOtp(payload.get("email"), purpose);
        return ResponseEntity.ok(Map.of("message", "A new OTP has been sent to your email."));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
        otpService.requestPasswordReset(payload.get("email"));
        return ResponseEntity.ok(Map.of("message", "Password reset OTP sent to your email."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> payload) {
        otpService.resetPasswordWithOtp(
                payload.get("email"),
                payload.get("otp"),
                payload.get("newPassword")
        );
        return ResponseEntity.ok(Map.of("message", "Password reset successfully! Please log in."));
    }
}