package dev.ghlima.jugbank.domain.exception;

public class AccountAlreadyActiveException extends DomainException {

    public AccountAlreadyActiveException() {
        super(DomainErrorMessages.ACCOUNT_ALREADY_ACTIVE);
    }
}

