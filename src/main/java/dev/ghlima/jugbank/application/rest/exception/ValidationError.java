package dev.ghlima.jugbank.application.rest.exception;

public record ValidationError(
        String field,
        String message
) {
}

