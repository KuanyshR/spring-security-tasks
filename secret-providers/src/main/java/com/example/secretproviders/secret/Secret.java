package com.example.secretproviders.secret;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "secrets")
public class Secret {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** SHA-256 of the link token - the token itself is never stored. */
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false, length = 10000)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected Secret() {
    }

    public Secret(String tokenHash, String content, Instant createdAt, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.content = content;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public String getContent() { return content; }
    public Instant getExpiresAt() { return expiresAt; }
}
