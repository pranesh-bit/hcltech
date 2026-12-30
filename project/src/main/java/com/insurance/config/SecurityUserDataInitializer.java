package com.insurance.config;

import com.insurance.jpa.entity.UserAccountEntity;
import com.insurance.jpa.repository.UserAccountJpaRepository;
import com.insurance.model.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds test-only RBAC user accounts on startup when the user_accounts table is empty.
 */
@Component
public class SecurityUserDataInitializer implements CommandLineRunner {

    private final UserAccountJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityUserDataInitializer(UserAccountJpaRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        List<UserAccountEntity> testAccounts = List.of(
                new UserAccountEntity("admin", "admin@insurance.local",
                        passwordEncoder.encode("admin123"), UserRole.ADMIN),
                new UserAccountEntity("officer", "officer@insurance.local",
                        passwordEncoder.encode("officer123"), UserRole.CLAIMS_OFFICER),
                new UserAccountEntity("customer", "customer@insurance.local",
                        passwordEncoder.encode("customer123"), UserRole.POLICYHOLDER)
        );
        userRepository.saveAll(testAccounts);
    }
}
