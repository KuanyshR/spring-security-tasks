package com.example.secureapp.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Brute-force protection: 3 consecutive failed logins block the e-mail for 5 minutes.
 * State is kept in memory (fine for one instance; use Redis/DB if you run several).
 */
@Service
public class LoginAttemptService {

    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final Duration BLOCK_DURATION = Duration.ofMinutes(5);

    public record BlockedUser(String email, Instant blockedUntil, long secondsRemaining) {
    }

    private record State(int failures, Instant blockedUntil) {
        boolean blockedAt(Instant now) {
            return blockedUntil != null && blockedUntil.isAfter(now);
        }

        boolean expiredAt(Instant now) {
            return blockedUntil != null && !blockedUntil.isAfter(now);
        }
    }

    private final Map<String, State> states = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public void loginFailed(String email) {
        Instant now = clock.instant();
        states.compute(normalize(email), (key, old) -> {
            State current = (old == null || old.expiredAt(now)) ? new State(0, null) : old;
            if (current.blockedAt(now)) {
                return current;
            }
            int failures = current.failures() + 1;
            return failures >= MAX_FAILED_ATTEMPTS
                    ? new State(failures, now.plus(BLOCK_DURATION))
                    : new State(failures, null);
        });
    }

    public void loginSucceeded(String email) {
        Instant now = clock.instant();
        states.compute(normalize(email), (key, old) -> (old != null && old.blockedAt(now)) ? old : null);
    }

    public boolean isBlocked(String email) {
        State state = states.get(normalize(email));
        return state != null && state.blockedAt(clock.instant());
    }

    public List<BlockedUser> blockedUsers() {
        Instant now = clock.instant();
        states.entrySet().removeIf(e -> e.getValue().expiredAt(now));
        return states.entrySet().stream()
                .filter(e -> e.getValue().blockedAt(now))
                .map(e -> new BlockedUser(
                        e.getKey(),
                        e.getValue().blockedUntil(),
                        Duration.between(now, e.getValue().blockedUntil()).getSeconds()))
                .sorted(Comparator.comparing(BlockedUser::email))
                .toList();
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
