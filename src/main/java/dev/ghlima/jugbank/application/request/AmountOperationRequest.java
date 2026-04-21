package dev.ghlima.jugbank.application.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AmountOperationRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal value
) {
}

