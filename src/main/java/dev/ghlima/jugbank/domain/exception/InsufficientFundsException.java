package dev.ghlima.jugbank.domain.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends  DomainException {
    private final BigDecimal currentBalance;
    private final BigDecimal attemptedAmount;

    public InsufficientFundsException(BigDecimal currentBalance, BigDecimal attemptedAmount) {
        super(String.format(DomainErrorMessages.INSUFFICIENT_FUNDS_TEMPLATE, currentBalance, attemptedAmount));
        this.currentBalance = currentBalance;
        this.attemptedAmount = attemptedAmount;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public BigDecimal getAttemptedAmount() {
        return attemptedAmount;
    }
}
