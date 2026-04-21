package dev.ghlima.jugbank.domain.exception;

public class InvalidOperationAmountException extends DomainException {

    public InvalidOperationAmountException() {
        super(DomainErrorMessages.OPERATION_AMOUNT_GREATER_THAN_ZERO);
    }
}

