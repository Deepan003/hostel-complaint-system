package com.deepan.hostelcomplaints.config;

import com.deepan.hostelcomplaints.model.AppUser;
import com.deepan.hostelcomplaints.model.Role;
import com.deepan.hostelcomplaints.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once when the app starts. Students can register themselves,
 * but wardens can't, so we create one warden account here if it doesn't exist.
 * The email/password come from application.properties (override them in real use).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String wardenName;
    private final String wardenEmail;
    private final String wardenPassword;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.warden.name}") String wardenName,
                      @Value("${app.warden.email}") String wardenEmail,
                      @Value("${app.warden.password}") String wardenPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.wardenName = wardenName;
        this.wardenEmail = wardenEmail;
        this.wardenPassword = wardenPassword;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(wardenEmail)) {
            userRepository.save(new AppUser(
                    wardenName, wardenEmail, passwordEncoder.encode(wardenPassword), Role.WARDEN, null));
            log.info("Created warden account: {}", wardenEmail);
        }
    }
}
