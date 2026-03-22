package com.cobra.server.config;

import com.cobra.server.entity.User;
import com.cobra.server.entity.UserPreferences;
import com.cobra.server.repository.UserPreferencesRepository;
import com.cobra.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserPreferencesRepository userPreferencesRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${cobra.admin.username:admin}")
    private String adminUsername;

    @Value("${cobra.admin.password:admin123}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(adminUsername)) {
            log.info("Admin user '{}' already exists — skipping creation", adminUsername);
            return;
        }

        User admin = User.builder()
                .username(adminUsername)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .email(adminUsername + "@cobra.local")
                .fullName("Administrator")
                .admin(true)
                .active(true)
                .build();
        admin = userRepository.save(admin);

        UserPreferences prefs = UserPreferences.builder().user(admin).build();
        userPreferencesRepository.save(prefs);

        log.info("✓ Admin user created — username: '{}' password: '{}'", adminUsername, adminPassword);
    }
}
