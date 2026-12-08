package com.example.secretproviders.config;

import com.example.secretproviders.user.AppUser;
import com.example.secretproviders.user.Permission;
import com.example.secretproviders.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

/** Demo users: two with STANDARD, one without (gets 403 everywhere). */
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
        seed("sender@example.com", "Sender#2026", EnumSet.of(Permission.STANDARD));
        seed("recipient@example.com", "Recipient#2026", EnumSet.of(Permission.STANDARD));
        seed("guest@example.com", "Guest#2026", EnumSet.noneOf(Permission.class));
    }

    private void seed(String email, String rawPassword, Set<Permission> permissions) {
        if (!users.existsByEmailIgnoreCase(email)) {
            users.save(new AppUser(email, encoder.encode(rawPassword), permissions));
        }
    }
}
