package dev.ghlima.jugbank.application.rest.exception;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<ValidationError> violations
) {

    public static ApiErrorResponse of(
            final int status,
            final String error,
            final String message,
            final String path,
            final List<ValidationError> violations
    ) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, violations);
    }
}

