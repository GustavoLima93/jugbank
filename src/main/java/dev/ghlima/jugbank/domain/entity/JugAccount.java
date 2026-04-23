package dev.ghlima.jugbank.domain.entity;

import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import dev.ghlima.jugbank.domain.exception.AccountAlreadyActiveException;
import dev.ghlima.jugbank.domain.exception.AccountAlreadyBlockedException;
import dev.ghlima.jugbank.domain.exception.AccountInactiveException;
import dev.ghlima.jugbank.domain.exception.BalanceRequiredException;
import dev.ghlima.jugbank.domain.exception.DomainErrorMessages;
import dev.ghlima.jugbank.domain.exception.InvalidOperationAmountException;
import dev.ghlima.jugbank.domain.exception.InsufficientFundsException;
import dev.ghlima.jugbank.domain.exception.NegativeBalanceException;
import dev.ghlima.jugbank.domain.exception.OperationAmountRequiredException;
import dev.ghlima.jugbank.domain.exception.RequiredFieldException;
import dev.ghlima.jugbank.domain.exception.TransferToSameAccountException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class JugAccount {

    private final UUID id;
    private final String accountNumber;
    private final String agency;
    private final UUID ownerId;
    private BigDecimal balance;
    private JugAccountStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private final Long version;

    public JugAccount(
            UUID id,
            String accountNumber,
            String agency,
            UUID ownerId,
            JugAccountStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version
    ) {
        this(
                id,
                accountNumber,
                agency,
                ownerId,
                BigDecimal.ZERO,
                status,
                createdAt,
                updatedAt,
                version
        );
    }

    public JugAccount(
            UUID id,
            String accountNumber,
            String agency,
            UUID ownerId,
            BigDecimal balance,
            JugAccountStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version
    ) {
        this.id = validateRequired(id, DomainErrorMessages.FIELD_ACCOUNT_ID);
        this.accountNumber = validateText(accountNumber, DomainErrorMessages.FIELD_ACCOUNT_NUMBER);
        this.agency = validateText(agency, DomainErrorMessages.FIELD_AGENCY);
        this.ownerId = validateRequired(ownerId, DomainErrorMessages.FIELD_OWNER_ID);
        this.balance = validateBalance(balance);
        this.status = validateRequired(status, DomainErrorMessages.FIELD_ACCOUNT_STATUS);
        this.createdAt = validateRequired(createdAt, DomainErrorMessages.FIELD_CREATED_AT);
        this.updatedAt = validateRequired(updatedAt, DomainErrorMessages.FIELD_UPDATED_AT);
        this.version = version;
    }

    public void deposit(final BigDecimal value) {
        validateOperationAmount(value);
        ensureAccountCanOperate();

        this.balance = this.balance.add(value);
        touch();
    }

    public void withdraw(final BigDecimal value) {
        validateOperationAmount(value);
        ensureAccountCanOperate();
        ensureSufficientFunds(value);

        this.balance = this.balance.subtract(value);
        touch();
    }

    public void transfer(final BigDecimal value, final JugAccount destinationAccount) {
        validateRequired(destinationAccount, DomainErrorMessages.FIELD_DESTINATION_ACCOUNT);

        if (this.sameAccount(destinationAccount)) {
            throw new TransferToSameAccountException();
        }

        this.ensureAccountCanOperate();
        destinationAccount.ensureAccountCanOperate();

        this.withdraw(value);
        destinationAccount.deposit(value);
    }



    public void block() {
        if (this.status == JugAccountStatus.BLOCKED) {
            throw new AccountAlreadyBlockedException();
        }

        this.status = JugAccountStatus.BLOCKED;
        touch();
    }

    public void activate() {
        if (this.status == JugAccountStatus.ACTIVE) {
            throw new AccountAlreadyActiveException();
        }

        this.status = JugAccountStatus.ACTIVE;
        touch();
    }

    public boolean belongsToOwner(final UUID ownerId) {
        return this.ownerId.equals(ownerId);
    }

    private boolean isActive() {
        return this.status == JugAccountStatus.ACTIVE;
    }

    private void ensureAccountCanOperate() {
        if (!isActive()) {
            throw new AccountInactiveException();
        }
    }

     private void ensureSufficientFunds(final BigDecimal value) {
        if(this.balance.compareTo(value) < 0) {
            throw new InsufficientFundsException(this.balance, value);
        }
    }

    private boolean sameAccount(final JugAccount other) {
        return this.id.equals(other.id);
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    private static void validateOperationAmount(final BigDecimal value) {
        if(value == null) {
            throw new OperationAmountRequiredException();
        }

        if(value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOperationAmountException();
        }
    }

    private static BigDecimal validateBalance(final BigDecimal balance) {
       if(balance == null) {
           throw new BalanceRequiredException();
       }

       if(balance.compareTo(BigDecimal.ZERO) < 0) {
           throw new NegativeBalanceException();
       }

       return balance;
    }

    private static String validateText(final String value, final String fieldName) {
        if (value == null || value.isBlank()) {
            throw new RequiredFieldException(fieldName);
        }
        return value.trim();
    }

    private static <T> T validateRequired(final T value, final String fieldName) {
        if (value == null) {
            throw new RequiredFieldException(fieldName);
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAgency() {
        return agency;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public JugAccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JugAccount that = (JugAccount) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
