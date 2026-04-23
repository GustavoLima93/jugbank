package dev.ghlima.jugbank.application.rest.exception;

import dev.ghlima.jugbank.domain.exception.AccountAlreadyActiveException;
import dev.ghlima.jugbank.domain.exception.AccountAlreadyBlockedException;
import dev.ghlima.jugbank.domain.exception.AccountInactiveException;
import dev.ghlima.jugbank.domain.exception.AccountNotFoundException;
import dev.ghlima.jugbank.domain.exception.BalanceRequiredException;
import dev.ghlima.jugbank.domain.exception.DomainException;
import dev.ghlima.jugbank.domain.exception.InsufficientFundsException;
import dev.ghlima.jugbank.domain.exception.InvalidOperationAmountException;
import dev.ghlima.jugbank.domain.exception.NegativeBalanceException;
import dev.ghlima.jugbank.domain.exception.OperationAmountRequiredException;
import dev.ghlima.jugbank.domain.exception.RequiredFieldException;
import dev.ghlima.jugbank.domain.exception.TransferToSameAccountException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalRestExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountNotFound(
            final AccountNotFoundException ex,
            final HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, ex, request, List.of());
    }

    @ExceptionHandler({
            AccountAlreadyActiveException.class,
            AccountAlreadyBlockedException.class,
            AccountInactiveException.class,
            TransferToSameAccountException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflict(
            final DomainException ex,
            final HttpServletRequest request
    ) {
        return build(HttpStatus.CONFLICT, ex, request, List.of());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleConcurrencyConflict(
            final OptimisticLockingFailureException ex,
            final HttpServletRequest request
    ) {
        return build(HttpStatus.CONFLICT, "Concurrent modification detected. Please retry.", request, List.of());
    }

    @ExceptionHandler({
            RequiredFieldException.class,
            OperationAmountRequiredException.class,
            BalanceRequiredException.class,
            InvalidOperationAmountException.class,
            NegativeBalanceException.class,
            InsufficientFundsException.class
    })
    public ResponseEntity<ApiErrorResponse> handleUnprocessable(
            final DomainException ex,
            final HttpServletRequest request
    ) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, ex, request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleBeanValidation(
            final MethodArgumentNotValidException ex,
            final HttpServletRequest request
    ) {
        final List<ValidationError> violations = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toValidationError)
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                violations
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            final ConstraintViolationException ex,
            final HttpServletRequest request
    ) {
        final List<ValidationError> violations = ex.getConstraintViolations()
                .stream()
                .map(violation -> new ValidationError(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                violations
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(
            final Exception ex,
            final HttpServletRequest request
    ) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request, List.of());
    }

    private ResponseEntity<ApiErrorResponse> build(
            final HttpStatus status,
            final Exception ex,
            final HttpServletRequest request,
            final List<ValidationError> violations
    ) {
        return build(status, ex.getMessage(), request, violations);
    }

    private ResponseEntity<ApiErrorResponse> build(
            final HttpStatus status,
            final String message,
            final HttpServletRequest request,
            final List<ValidationError> violations
    ) {
        final ApiErrorResponse body = ApiErrorResponse.of(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                violations
        );

        return ResponseEntity.status(status).body(body);
    }

    private ValidationError toValidationError(final FieldError error) {
        return new ValidationError(error.getField(), error.getDefaultMessage());
    }
}

