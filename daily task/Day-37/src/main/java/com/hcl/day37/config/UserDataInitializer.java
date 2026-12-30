package com.hcl.day37.config;

import com.hcl.day37.entity.AppUserEntity;
import com.hcl.day37.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserDataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDataInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new AppUserEntity("reader", passwordEncoder.encode("reader123"), "USER"),
                    new AppUserEntity("librarian", passwordEncoder.encode("admin123"), "ADMIN")
            ));
        }
    }
}
