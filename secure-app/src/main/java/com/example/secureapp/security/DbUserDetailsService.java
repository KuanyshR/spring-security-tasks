package com.example.secureapp.security;

import com.example.secureapp.user.AppUser;
import com.example.secureapp.user.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DbUserDetailsService implements UserDetailsService {

    private final UserRepository users;
    private final LoginAttemptService attempts;

    public DbUserDetailsService(UserRepository users, LoginAttemptService attempts) {
        this.users = users;
        this.attempts = attempts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(user.getPermissions().stream()
                        .map(p -> new SimpleGrantedAuthority(p.name()))
                        .toList())
                // A locked account is rejected by Spring Security *before* the password is checked.
                .accountLocked(attempts.isBlocked(user.getEmail()))
                .build();
    }
}
