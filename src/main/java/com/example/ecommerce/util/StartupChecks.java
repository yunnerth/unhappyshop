package com.example.ecommerce.util;

import com.example.ecommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class StartupChecks implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StartupChecks(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findByUsername("admin").ifPresent(user -> {
            System.out.println("🔧 StartupCheck: admin stored hash=" + user.getPassword());
            System.out.println(
                    "🔧 StartupCheck: matches 123456? " + passwordEncoder.matches("123456", user.getPassword()));
            System.out.println("🔧 StartupCheck: bcrypt(123456)=" + passwordEncoder.encode("123456"));
        });
    }
}
