package dev.ghlima.jugbank.domain.exception;

import java.util.UUID;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(final UUID accountId) {
        super(String.format(DomainErrorMessages.ACCOUNT_NOT_FOUND_TEMPLATE, accountId));
    }
}

