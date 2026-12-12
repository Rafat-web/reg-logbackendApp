
package com.nm.nm_dry_fruits_masala_merchant.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nm.nm_dry_fruits_masala_merchant.entity.EmailChangeOtp;

public interface EmailChangeOtpRepository
        extends JpaRepository<EmailChangeOtp, Long> {

    Optional<EmailChangeOtp> findTopByAccountEmailAndNewEmailAndUsedFalseOrderByCreatedAtDesc(
            String accountEmail,
            String newEmail
    );

    void deleteByAccountEmail(String accountEmail);

    boolean existsByNewEmailAndUsedFalse(String newEmail);
}
