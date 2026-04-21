package dev.ghlima.jugbank.domain.exception;

public class OperationAmountRequiredException extends DomainException {

    public OperationAmountRequiredException() {
        super(String.format(DomainErrorMessages.REQUIRED_FIELD_TEMPLATE, DomainErrorMessages.FIELD_OPERATION_AMOUNT));
    }
}

