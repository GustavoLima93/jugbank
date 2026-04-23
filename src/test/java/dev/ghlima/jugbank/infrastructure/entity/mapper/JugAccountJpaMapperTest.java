package dev.ghlima.jugbank.infrastructure.entity.mapper;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import dev.ghlima.jugbank.infrastructure.entity.JugAccountJpaEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JugAccountJpaMapperTest {

    @Test
    void shouldMapPersistedBalanceFromEntityToDomain() {
        final Instant now = Instant.now();
        final BigDecimal persistedBalance = new BigDecimal("410.25");

        final JugAccountJpaEntity entity = new JugAccountJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setAccountNumber("67890");
        entity.setAgency("0002");
        entity.setOwnerId(UUID.randomUUID());
        entity.setBalance(persistedBalance);
        entity.setStatus(JugAccountStatus.ACTIVE);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setVersion(3L);

        final JugAccount domain = JugAccountJpaMapper.fromEntity(entity).toDomain();

        assertEquals(persistedBalance, domain.getBalance());
    }
}

