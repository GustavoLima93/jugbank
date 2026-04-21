package dev.ghlima.jugbank.application.response;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JugAccountResponse(
        @NotNull UUID id,
        @NotBlank String accountNumber,
        @NotBlank String agency,
        @NotNull UUID ownerId,
        @NotNull @DecimalMin(value = "0.00") BigDecimal balance,
        @NotNull JugAccountStatus status,
        @NotNull Instant createdAt,
        @NotNull Instant updatedAt
) {

    public static JugAccountResponse fromDomain(final JugAccount account) {
        return new JugAccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAgency(),
                account.getOwnerId(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}

