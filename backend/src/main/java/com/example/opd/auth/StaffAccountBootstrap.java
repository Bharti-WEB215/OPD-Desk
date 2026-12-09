package com.example.opd.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("!demo")
public class StaffAccountBootstrap implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(StaffAccountBootstrap.class);

    private final StaffAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public StaffAccountBootstrap(
            StaffAccountRepository accounts,
            PasswordEncoder passwordEncoder,
            Environment environment) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        String username = environment.getProperty("OPD_ADMIN_USERNAME");
        String password = environment.getProperty("OPD_ADMIN_PASSWORD");
        if ((username == null || username.isBlank()) && (password == null || password.isBlank())) {
            LOGGER.warn("No bootstrap staff account configured; set OPD_ADMIN_USERNAME and OPD_ADMIN_PASSWORD.");
            return;
        }
        if (username == null || username.isBlank() || password == null || password.length() < 12) {
            throw new IllegalStateException(
                    "Configure both OPD_ADMIN_USERNAME and OPD_ADMIN_PASSWORD (at least 12 characters).");
        }
        if (accounts.findByUsernameIgnoreCase(username).isEmpty()) {
            accounts.save(new StaffAccount(username, passwordEncoder.encode(password), "ADMIN"));
            LOGGER.info("Created the configured OPD administrator account.");
        }
    }
}
