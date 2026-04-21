package dev.ghlima.jugbank.domain.exception;

public class AccountAlreadyBlockedException extends DomainException {

    public AccountAlreadyBlockedException() {
        super(DomainErrorMessages.ACCOUNT_ALREADY_BLOCKED);
    }
}

