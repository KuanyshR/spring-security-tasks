package com.example.secureapp.config;

import com.example.secureapp.user.AppUser;
import com.example.secureapp.user.Permission;
import com.example.secureapp.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

/** Seeds 3 demo users with different permission combinations (demo only!). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        seed("alice@example.com", "Alice#2026", EnumSet.of(Permission.VIEW_INFO, Permission.VIEW_ADMIN));
        seed("bob@example.com", "Bob#2026", EnumSet.of(Permission.VIEW_INFO));
        seed("carol@example.com", "Carol#2026", EnumSet.of(Permission.VIEW_ADMIN));
    }

    private void seed(String email, String rawPassword, Set<Permission> permissions) {
        if (!users.existsByEmailIgnoreCase(email)) {
            users.save(new AppUser(email, encoder.encode(rawPassword), permissions));
        }
    }
}
