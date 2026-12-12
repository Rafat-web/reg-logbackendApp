
package com.nm.nm_dry_fruits_masala_merchant.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.nm.nm_dry_fruits_masala_merchant.dto.LoginRequest;
import com.nm.nm_dry_fruits_masala_merchant.dto.LoginResponse;
import com.nm.nm_dry_fruits_masala_merchant.dto.RegisterRequest;
import com.nm.nm_dry_fruits_masala_merchant.entity.Role;
import com.nm.nm_dry_fruits_masala_merchant.entity.User;
import com.nm.nm_dry_fruits_masala_merchant.repository.UserRepository;
import com.nm.nm_dry_fruits_masala_merchant.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email is already registered"
            );
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);

        userRepository.save(user);

        return "Registration successful";
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
            "Login successful",
            token,
            user.getName(),
            user.getEmail(),
            user.getRole().name()
        );
    }
    public String changePassword(
        String email,
        String currentPassword,
        String newPassword) {

    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "User not found"
        ));

    if (!passwordEncoder.matches(
            currentPassword,
            user.getPassword())) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Current password is incorrect"
        );
    }

            if (passwordEncoder.matches(
                    newPassword,
                    user.getPassword())) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password"
                );
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            return "Password changed successfully";
        }

}
