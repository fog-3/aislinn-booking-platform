package com.aislinnrentals.api.repository;

import com.aislinnrentals.api.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByAdminUserIdAndOtpCode(Long adminUserId, String otpCode);
}
