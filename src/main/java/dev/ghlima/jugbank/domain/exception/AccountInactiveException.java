package dev.ghlima.jugbank.domain.exception;

public class AccountInactiveException extends DomainException {

    public AccountInactiveException() {
        super(DomainErrorMessages.ACCOUNT_INACTIVE);
    }
}

