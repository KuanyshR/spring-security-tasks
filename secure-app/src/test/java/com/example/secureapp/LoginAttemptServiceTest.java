package com.example.secureapp;

import com.example.secureapp.security.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

    static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration d) { now = now.plus(d); }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    MutableClock clock;
    LoginAttemptService service;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        service = new LoginAttemptService(clock);
    }

    @Test
    void blocksOnThirdFailure() {
        service.loginFailed("a@x.com");
        service.loginFailed("a@x.com");
        assertThat(service.isBlocked("a@x.com")).isFalse();
        service.loginFailed("a@x.com");
        assertThat(service.isBlocked("a@x.com")).isTrue();
        assertThat(service.blockedUsers()).hasSize(1);
    }

    @Test
    void unblocksAfterFiveMinutes() {
        for (int i = 0; i < 3; i++) service.loginFailed("a@x.com");
        clock.advance(Duration.ofMinutes(4).plusSeconds(59));
        assertThat(service.isBlocked("a@x.com")).isTrue();
        clock.advance(Duration.ofSeconds(1));
        assertThat(service.isBlocked("a@x.com")).isFalse();
        assertThat(service.blockedUsers()).isEmpty();
    }

    @Test
    void successResetsCounter() {
        service.loginFailed("a@x.com");
        service.loginFailed("a@x.com");
        service.loginSucceeded("a@x.com");
        service.loginFailed("a@x.com");
        assertThat(service.isBlocked("a@x.com")).isFalse();
    }

    @Test
    void emailIsCaseInsensitive() {
        service.loginFailed("A@X.com");
        service.loginFailed("a@x.COM");
        service.loginFailed("a@x.com");
        assertThat(service.isBlocked(" a@x.com ")).isTrue();
    }
}
