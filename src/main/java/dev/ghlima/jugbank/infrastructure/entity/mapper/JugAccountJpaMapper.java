package dev.ghlima.jugbank.infrastructure.entity.mapper;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import dev.ghlima.jugbank.infrastructure.entity.JugAccountJpaEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JugAccountJpaMapper(
        UUID id,
        String accountNumber,
        String agency,
        UUID ownerId,
        BigDecimal balance,
        JugAccountStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {

    public static JugAccountJpaMapper fromDomain(final JugAccount domain) {
        return new JugAccountJpaMapper(
                domain.getId(),
                domain.getAccountNumber(),
                domain.getAgency(),
                domain.getOwnerId(),
                domain.getBalance(),
                domain.getStatus(),
                domain.getCreatedAt(),
                domain.getUpdatedAt(),
                domain.getVersion()
        );
    }

    public static JugAccountJpaMapper fromEntity(final JugAccountJpaEntity entity) {
        return new JugAccountJpaMapper(
                entity.getId(),
                entity.getAccountNumber(),
                entity.getAgency(),
                entity.getOwnerId(),
                entity.getBalance(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }

    public JugAccountJpaEntity toEntity() {
        final JugAccountJpaEntity entity = new JugAccountJpaEntity();
        entity.setId(id);
        entity.setAccountNumber(accountNumber);
        entity.setAgency(agency);
        entity.setOwnerId(ownerId);
        entity.setBalance(balance);
        entity.setStatus(status);
        entity.setCreatedAt(createdAt);
        entity.setUpdatedAt(updatedAt);
        entity.setVersion(version);
        return entity;
    }

    public JugAccount toDomain() {
        return new JugAccount(id, accountNumber, agency, ownerId, balance, status, createdAt, updatedAt, version);
    }
}

