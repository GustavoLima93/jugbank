package dev.ghlima.jugbank.application.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateJugAccountRequest(
        @NotBlank String accountNumber,
        @NotBlank String agency,
        @NotNull UUID ownerId,
        @NotNull @DecimalMin(value = "0.00") BigDecimal initialBalance
) {
}

