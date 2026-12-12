
package com.nm.nm_dry_fruits_masala_merchant.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nm.nm_dry_fruits_masala_merchant.dto.ChangeEmailRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.ChangePasswordRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.ForgotPasswordRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.LoginRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.LoginResponse;
import com.nm.nm_dry_fruits_masala_merchant.dto.RegisterRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.ResetPasswordRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.VerifyEmailChangeRequest;
import com.nm.nm_dry_fruits_masala_merchant.service.AuthService;
import com.nm.nm_dry_fruits_masala_merchant.service.EmailChangeService;
import com.nm.nm_dry_fruits_masala_merchant.service.PasswordResetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final EmailChangeService emailChangeService;

    public AuthController(
            AuthService authService,
            PasswordResetService passwordResetService,
          EmailChangeService emailChangeService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
        this.emailChangeService = emailChangeService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {
        String response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(
            "If the email is registered, a password reset link has been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(
            request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(
            "Password reset successful. You can now log in.");
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        String response = authService.changePassword(
            email,
            request.getCurrentPassword(),
            request.getNewPassword()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-email/request-otp")
public ResponseEntity<String> requestEmailChangeOtp(
        @Valid @RequestBody ChangeEmailRequest request,
        Authentication authentication) {

    emailChangeService.sendEmailChangeOtp(
        authentication.getName(),
        request.getNewEmail()
    );

    return ResponseEntity.ok(
        "Verification OTP sent to your new email address.");
}

            @PostMapping("/change-email/verify-otp")
            public ResponseEntity<String> verifyEmailChangeOtp(
                    @Valid @RequestBody VerifyEmailChangeRequest request,
                    Authentication authentication) {

                emailChangeService.verifyEmailChange(
                    authentication.getName(),
                    request.getNewEmail(),
                    request.getOtp()
                );

                return ResponseEntity.ok(
                    "Email address updated successfully. Please log in again.");
                }
}
