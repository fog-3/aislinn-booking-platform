package com.aislinnrentals.api.service;

import com.aislinnrentals.api.dto.request.ForgotPasswordRequest;
import com.aislinnrentals.api.dto.request.LoginRequest;
import com.aislinnrentals.api.dto.request.ResetPasswordRequest;
import com.aislinnrentals.api.model.AdminUser;
import com.aislinnrentals.api.model.PasswordResetToken;
import com.aislinnrentals.api.repository.AdminUserRepository;
import com.aislinnrentals.api.repository.PasswordResetTokenRepository;
import com.aislinnrentals.api.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Autowired
    public AuthService(AdminUserRepository adminUserRepository, PasswordResetTokenRepository tokenRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.adminUserRepository = adminUserRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public String authenticate(LoginRequest req) {
        Optional<AdminUser> maybe = adminUserRepository.findByEmail(req.getEmail());
        if (maybe.isEmpty()) return null;
        AdminUser admin = maybe.get();
        if (!passwordEncoder.matches(req.getPassword(), admin.getPasswordHash())) return null;
        return tokenProvider.generateToken(admin.getEmail());
    }

    public void forgotPassword(ForgotPasswordRequest req) {
        adminUserRepository.findByEmail(req.getEmail()).ifPresent(admin -> {
            String otp = String.format("%06d", new Random().nextInt(1_000_000));
            PasswordResetToken token = PasswordResetToken.builder()
                    .adminUser(admin)
                    .otpCode(otp)
                    .expiresAt(LocalDateTime.now().plusMinutes(8))
                    .build();
            tokenRepository.save(token);
            // TODO: Send email - for now just log
            System.out.println("[OTP for " + admin.getEmail() + "]: " + otp);
        });
    }

    public boolean resetPassword(ResetPasswordRequest req) {
        Optional<AdminUser> maybe = adminUserRepository.findByEmail(req.getEmail());
        if (maybe.isEmpty()) return false;
        AdminUser admin = maybe.get();
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByAdminUserIdAndOtpCode(admin.getId(), req.getOtpCode());
        if (tokenOpt.isEmpty()) return false;
        PasswordResetToken token = tokenOpt.get();
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(token);
            return false;
        }
        admin.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        adminUserRepository.save(admin);
        tokenRepository.delete(token);
        return true;
    }
}
