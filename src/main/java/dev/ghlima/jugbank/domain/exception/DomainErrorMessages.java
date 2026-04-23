package dev.ghlima.jugbank.domain.exception;

public final class DomainErrorMessages {

    public static final String FIELD_ACCOUNT_ID = "Account id";
    public static final String FIELD_ACCOUNT_NUMBER = "Account number";
    public static final String FIELD_AGENCY = "Agency";
    public static final String FIELD_OWNER_ID = "Owner id";
    public static final String FIELD_ACCOUNT_STATUS = "Account status";
    public static final String FIELD_CREATED_AT = "Created at";
    public static final String FIELD_UPDATED_AT = "Updated at";
    public static final String FIELD_DESTINATION_ACCOUNT = "Destination account";
    public static final String FIELD_OPERATION_AMOUNT = "Operation amount";
    public static final String FIELD_BALANCE = "Balance";
    public static final String FIELD_JUG_ACCOUNT = "JugAccount";
    public static final String FIELD_JUG_ACCOUNT_REPOSITORY = "JugAccountRepository";
    public static final String FIELD_JUG_UNITOFWORK = "UnitOfWork";
    public static final String REQUIRED_FIELD_TEMPLATE = "%s is required";
    public static final String ACCOUNT_ALREADY_BLOCKED = "Account is already blocked";
    public static final String ACCOUNT_ALREADY_ACTIVE = "Account is already active";
    public static final String ACCOUNT_NOT_FOUND_TEMPLATE = "Account not found: %s";
    public static final String ACCOUNT_INACTIVE = "Account is not active for this operation";
    public static final String TRANSFER_TO_SAME_ACCOUNT = "Transfer to the same account is not allowed";
    public static final String OPERATION_AMOUNT_GREATER_THAN_ZERO = "Operation amount must be greater than zero";
    public static final String BALANCE_CANNOT_BE_NEGATIVE = "Balance cannot be negative";
    public static final String INSUFFICIENT_FUNDS_TEMPLATE = "Insufficient funds: balance=%s, attempted=%s";

    private DomainErrorMessages() {
    }
}

