package com.quickbite.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.quickbite.entity.OtpToken;
import com.quickbite.entity.User;
import com.quickbite.repository.OtpTokenRepository;
import com.quickbite.repository.UserRepository;

@Service
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpTokenRepository otpTokenRepository,
                      UserRepository userRepository,
                      JavaMailSender mailSender,
                      PasswordEncoder passwordEncoder) {
        this.otpTokenRepository = otpTokenRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    public void sendOtp(String email, String purpose) {
        String normalizedEmail = email.trim().toLowerCase();
        String otpCode = String.format("%06d", random.nextInt(1_000_000));

        OtpToken token = new OtpToken(
                normalizedEmail,
                otpCode,
                purpose.toUpperCase(),
                LocalDateTime.now().plusMinutes(5)
        );
        otpTokenRepository.save(token);

        String subject = "SIGNUP".equalsIgnoreCase(purpose)
                ? "QuickBite - Verify Your Account (OTP)"
                : "QuickBite - Reset Your Password (OTP)";

        String body = "Hello,\n\nYour QuickBite verification code is: " + otpCode
                + "\n\nThis code is valid for 5 minutes. Do not share it with anyone.\n\n- QuickBite Team";

        if (mailFrom == null || mailFrom.isBlank() || mailFrom.contains("your-email@gmail.com")) {
            System.out.println("========================================");
            System.out.println("DEV OTP (" + purpose + ") for " + normalizedEmail + ": " + otpCode);
            System.out.println("========================================");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(normalizedEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Email send failed: " + e.getMessage());
            System.out.println("FALLBACK OTP (" + purpose + ") for " + normalizedEmail + ": " + otpCode);
            throw new RuntimeException("Failed to send OTP email. Check your Gmail App Password.");
        }
    }

    public void verifySignupOtp(String email, String otpCode) {
        String normalizedEmail = email.trim().toLowerCase();
        OtpToken token = validateOtp(normalizedEmail, otpCode, "SIGNUP");

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Account not found for email: " + normalizedEmail));

        user.setVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        otpTokenRepository.save(token);
    }

    public void requestPasswordReset(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("No QuickBite account found with this email."));
        sendOtp(normalizedEmail, "FORGOT_PASSWORD");
    }

    public void resetPasswordWithOtp(String email, String otpCode, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException("New password must be at least 8 characters.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        OtpToken token = validateOtp(normalizedEmail, otpCode, "FORGOT_PASSWORD");

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Account not found."));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        otpTokenRepository.save(token);
    }

    private OtpToken validateOtp(String email, String otpCode, String purpose) {
        if (otpCode == null || otpCode.trim().length() != 6) {
            throw new RuntimeException("Please enter a valid 6-digit OTP.");
        }

        OtpToken token = otpTokenRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByIdDesc(email, purpose)
                .orElseThrow(() -> new RuntimeException("No active OTP found. Please request a new code."));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired. Please request a new code.");
        }

        if (!token.getOtpCode().equals(otpCode.trim())) {
            throw new RuntimeException("Invalid OTP code. Please try again.");
        }

        return token;
    }
}