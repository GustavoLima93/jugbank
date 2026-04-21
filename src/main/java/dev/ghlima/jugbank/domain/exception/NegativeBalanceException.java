package dev.ghlima.jugbank.domain.exception;

public class NegativeBalanceException extends DomainException {

    public NegativeBalanceException() {
        super(DomainErrorMessages.BALANCE_CANNOT_BE_NEGATIVE);
    }
}

