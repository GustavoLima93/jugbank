package dev.ghlima.jugbank.domain.exception;

public class BalanceRequiredException extends DomainException {

    public BalanceRequiredException() {
        super(String.format(DomainErrorMessages.REQUIRED_FIELD_TEMPLATE, DomainErrorMessages.FIELD_BALANCE));
    }
}

