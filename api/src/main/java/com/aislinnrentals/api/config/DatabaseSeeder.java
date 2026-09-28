package com.aislinnrentals.api.config;

import com.aislinnrentals.api.model.AdminUser;
import com.aislinnrentals.api.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatabaseSeeder implements CommandLineRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-admin.email:admin@example.com}")
    private String initialEmail;

    @Value("${app.initial-admin.password:admin123}")
    private String initialPassword;

    public DatabaseSeeder(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (adminUserRepository.count() == 0) {
            AdminUser admin = AdminUser.builder()
                    .email(initialEmail)
                    .passwordHash(passwordEncoder.encode(initialPassword))
                    .build();
            adminUserRepository.save(admin);
            System.out.println("Seeded initial admin: " + initialEmail);
        }
    }
}
