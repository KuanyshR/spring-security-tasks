package com.example.secureapp.config;

import com.example.secureapp.security.LoginAttemptService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, LoginAttemptService attempts) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/about", "/login", "/css/**", "/error").permitAll()
                .requestMatchers("/info").hasAuthority("VIEW_INFO")
                .requestMatchers("/admin", "/admin/**").hasAuthority("VIEW_ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/", false)
                .failureHandler((request, response, exception) -> {
                    boolean locked = exception instanceof LockedException
                            || attempts.isBlocked(request.getParameter("email"));
                    response.sendRedirect(request.getContextPath() + (locked ? "/login?locked" : "/login?error"));
                })
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")               // POST /logout (CSRF protected)
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }

    /** BCrypt = adaptive hash + random per-password salt (stored inside the hash). */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
