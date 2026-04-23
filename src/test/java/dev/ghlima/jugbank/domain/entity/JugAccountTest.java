package dev.ghlima.jugbank.domain.entity;

import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JugAccountTest {

    @Test
    void shouldStartWithZeroBalanceWhenAccountIsCreated() {
        final Instant now = Instant.now();

        final JugAccount account = new JugAccount(
                UUID.randomUUID(),
                "12345",
                "0001",
                UUID.randomUUID(),
                JugAccountStatus.ACTIVE,
                now,
                now,
                null
        );

        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    void shouldKeepPersistedBalanceWhenAccountIsRehydrated() {
        final Instant now = Instant.now();
        final BigDecimal persistedBalance = new BigDecimal("185.90");

        final JugAccount account = new JugAccount(
                UUID.randomUUID(),
                "12345",
                "0001",
                UUID.randomUUID(),
                persistedBalance,
                JugAccountStatus.ACTIVE,
                now,
                now,
                2L
        );

        assertEquals(persistedBalance, account.getBalance());
    }
}

