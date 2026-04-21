package dev.ghlima.jugbank.domain.exception;

public class RequiredFieldException extends DomainException {

    public RequiredFieldException(final String fieldName) {
        super(String.format(DomainErrorMessages.REQUIRED_FIELD_TEMPLATE, fieldName));
    }
}

