package com.example.secretproviders.secret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class SecretService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretRepository repository;
    private final Clock clock;
    private final Duration ttl;

    public SecretService(SecretRepository repository, Clock clock, @Value("${secrets.ttl:PT24H}") Duration ttl) {
        this.repository = repository;
        this.clock = clock;
        this.ttl = ttl;
    }

    /** Stores the secret and returns the unguessable token for the one-time link. */
    @Transactional
    public String create(String text) {
        byte[] bytes = new byte[32];               // 256 bits of randomness
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = clock.instant();
        repository.save(new Secret(hash(token), text, now, now.plus(ttl)));
        return token;
    }

    /** Does NOT consume the secret - used for the "are you ready to reveal?" page. */
    @Transactional(readOnly = true)
    public boolean exists(String token) {
        return repository.findByTokenHash(hash(token))
                .filter(s -> s.getExpiresAt().isAfter(clock.instant()))
                .isPresent();
    }

    /** Returns the secret exactly once and deletes it in the same transaction. */
    @Transactional
    public Optional<String> consume(String token) {
        Optional<Secret> found = repository.findForUpdate(hash(token));
        found.ifPresent(repository::delete);
        return found.filter(s -> s.getExpiresAt().isAfter(clock.instant())).map(Secret::getContent);
    }

    @Scheduled(fixedRate = 3_600_000)
    @Transactional
    public void purgeExpired() {
        repository.deleteByExpiresAtBefore(clock.instant());
    }

    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
