package dev.ghlima.jugbank.domain.exception;

public class TransferToSameAccountException extends DomainException {

    public TransferToSameAccountException() {
        super(DomainErrorMessages.TRANSFER_TO_SAME_ACCOUNT);
    }
}

