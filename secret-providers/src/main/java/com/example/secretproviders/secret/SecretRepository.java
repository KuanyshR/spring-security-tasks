package com.example.secretproviders.secret;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface SecretRepository extends JpaRepository<Secret, Long> {

    Optional<Secret> findByTokenHash(String tokenHash);

    /** SELECT ... FOR UPDATE: two simultaneous reveals cannot both get the secret. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Secret s where s.tokenHash = :hash")
    Optional<Secret> findForUpdate(@Param("hash") String hash);

    long deleteByExpiresAtBefore(Instant cutoff);
}
