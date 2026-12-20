package com.cse.sms.config;

import com.cse.sms.entity.Role;
import com.cse.sms.entity.User;
import com.cse.sms.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Creates the first Admin account on a completely fresh database.
 *
 * <p>Set BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD in the environment.
 * The runner does nothing when any account already exists, so it is safe to use
 * alongside development seed data. Use this OR seed_data.sql, not both for the
 * same fresh database.</p>
 */
@Slf4j
@Component
public class BootstrapAdminRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${bootstrap.admin.email:}")
    private String email;

    @Value("${bootstrap.admin.password:}")
    private String password;

    public BootstrapAdminRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.isEmpty() || password == null || password.isBlank()) {
            log.info("Bootstrap admin skipped: BOOTSTRAP_ADMIN_EMAIL/PASSWORD are not set.");
            return;
        }

        if (password.length() < 8 || password.length() > 72) {
            log.warn("Bootstrap admin skipped: password must be 8-72 characters.");
            return;
        }

        if (userRepository.count() > 0) {
            log.info("Bootstrap admin skipped: accounts already exist.");
            return;
        }

        User admin = new User();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);

        log.info("Bootstrap admin created for {}", normalizedEmail);
    }
}
