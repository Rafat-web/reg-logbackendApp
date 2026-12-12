
package com.nm.nm_dry_fruits_masala_merchant.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.nm.nm_dry_fruits_masala_merchant.entity.EmailChangeOtp;
import com.nm.nm_dry_fruits_masala_merchant.entity.User;
import com.nm.nm_dry_fruits_masala_merchant.repository.EmailChangeOtpRepository;
import com.nm.nm_dry_fruits_masala_merchant.repository.UserRepository;

@Service
public class EmailChangeService {

    private final UserRepository userRepository;
    private final EmailChangeOtpRepository otpRepository;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmailChangeService(
            UserRepository userRepository,
            EmailChangeOtpRepository otpRepository,
            JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.mailSender = mailSender;
    }

    public void sendEmailChangeOtp(String accountEmail, String newEmail) {

        String currentEmail = accountEmail.trim().toLowerCase();
        String requestedEmail = newEmail.trim().toLowerCase();

        User user = userRepository.findByEmail(currentEmail)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Account not found"));

        if (currentEmail.equals(requestedEmail)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "New email must be different from current email");
        }

        if (userRepository.existsByEmail(requestedEmail)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This email is already registered");
        }

        otpRepository.deleteByAccountEmail(currentEmail);

        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        EmailChangeOtp record = new EmailChangeOtp();
        record.setAccountEmail(currentEmail);
        record.setNewEmail(requestedEmail);
        record.setOtpHash(hashOtp(otp));
        record.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        record.setUsed(false);

        otpRepository.save(record);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(requestedEmail);
        message.setSubject("NM Dry Fruits - Verify Your New Email");
        message.setText(
            "Hello " + user.getName() + ",\n\n" +
            "Your email verification OTP is: " + otp + "\n\n" +
            "This OTP expires in 10 minutes.\n" +
            "If you did not request this change, please ignore this email.\n\n" +
            "NM DRY FRUITS & MASALA MERCHANT"
        );

        try {
            mailSender.send(message);
        } catch (Exception exception) {
            otpRepository.delete(record);
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to send verification email. Please try again.");
        }
    }

    @Transactional
    public void verifyEmailChange(
            String accountEmail,
            String newEmail,
            String otp) {

        String currentEmail = accountEmail.trim().toLowerCase();
        String requestedEmail = newEmail.trim().toLowerCase();

        EmailChangeOtp record = otpRepository
            .findTopByAccountEmailAndNewEmailAndUsedFalseOrderByCreatedAtDesc(
                currentEmail, requestedEmail)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired OTP"));

        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpRepository.delete(record);
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "OTP has expired");
        }

        if (!MessageDigest.isEqual(
                hashOtp(otp).getBytes(StandardCharsets.UTF_8),
                record.getOtpHash().getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Incorrect OTP");
        }

        User user = userRepository.findByEmail(currentEmail)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Account not found"));

        if (userRepository.existsByEmail(requestedEmail)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "This email is already registered");
        }

        user.setEmail(requestedEmail);
        userRepository.save(user);

        record.setUsed(true);
        otpRepository.save(record);
    }

    private String hashOtp(String otp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                otp.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to secure OTP", exception);
        }
    }
}
