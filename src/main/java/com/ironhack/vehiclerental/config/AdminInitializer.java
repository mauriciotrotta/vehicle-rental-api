package com.ironhack.vehiclerental.config;

import com.ironhack.vehiclerental.model.AppUser;
import com.ironhack.vehiclerental.model.Role;
import com.ironhack.vehiclerental.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first ADMIN account on startup. Admins cannot self-register, so this is the only
 * way to get one. The password comes from configuration and is never stored in the repository.
 * If app.admin.password is empty, no admin is created.
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(AppUserRepository appUserRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email:admin@vehiclerental.local}") String adminEmail,
                            @Value("${app.admin.password:}") String adminPassword) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminPassword.isBlank()) {
            log.warn("app.admin.password is not set: no admin account was created");
            return;
        }
        if (appUserRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        appUserRepository.save(new AppUser(adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
        log.info("Admin account created for {}", adminEmail);
    }
}
