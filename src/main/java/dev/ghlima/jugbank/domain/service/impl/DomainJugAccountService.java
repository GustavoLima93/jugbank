package dev.ghlima.jugbank.domain.service.impl;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.exception.AccountNotFoundException;
import dev.ghlima.jugbank.domain.exception.DomainErrorMessages;
import dev.ghlima.jugbank.domain.exception.RequiredFieldException;
import dev.ghlima.jugbank.domain.repository.JugAccountRepository;
import dev.ghlima.jugbank.domain.repository.UnitOfWork;
import dev.ghlima.jugbank.domain.service.JugAccountService;

import java.math.BigDecimal;
import java.util.UUID;

public class DomainJugAccountService implements JugAccountService {

    private final JugAccountRepository jugAccountRepository;
    private final UnitOfWork unitOfWork;

    public DomainJugAccountService(
            final JugAccountRepository jugAccountRepository,
            final UnitOfWork unitOfWork
    ) {
        this.jugAccountRepository = validateRequired(jugAccountRepository, DomainErrorMessages.FIELD_JUG_ACCOUNT_REPOSITORY);
        this.unitOfWork = validateRequired(unitOfWork, DomainErrorMessages.FIELD_JUG_UNITOFWORK);
    }

    @Override
    public JugAccount create(final JugAccount jugAccount) {
        return unitOfWork.execute(() ->
                jugAccountRepository.save(validateRequired(jugAccount, DomainErrorMessages.FIELD_JUG_ACCOUNT))
        );
    }

    @Override
    public JugAccount findById(final UUID accountId) {
        return findAccountOrThrow(accountId);
    }

    @Override
    public JugAccount deposit(final UUID accountId, final BigDecimal value) {
        return unitOfWork.execute(() -> {
            final JugAccount account = findAccountOrThrow(accountId);
            account.deposit(value);
            return jugAccountRepository.save(account);
        });
    }

    @Override
    public JugAccount withdraw(final UUID accountId, final BigDecimal value) {
        return unitOfWork.execute(() -> {
            final JugAccount account = findAccountOrThrow(accountId);
            account.withdraw(value);
            return jugAccountRepository.save(account);
        });
    }

    @Override
    public JugAccount transfer(final UUID sourceAccountId, final UUID destinationAccountId, final BigDecimal value) {
        return unitOfWork.execute(() -> {
            final JugAccount sourceAccount = findAccountOrThrow(sourceAccountId);
            final JugAccount destinationAccount = findAccountOrThrow(destinationAccountId);

            sourceAccount.transfer(value, destinationAccount);

            jugAccountRepository.save(destinationAccount);
            return jugAccountRepository.save(sourceAccount);
        });
    }

    @Override
    public JugAccount block(final UUID accountId) {
        return unitOfWork.execute(() -> {
            final JugAccount account = findAccountOrThrow(accountId);
            account.block();
            return jugAccountRepository.save(account);
        });
    }

    @Override
    public JugAccount activate(final UUID accountId) {
        return unitOfWork.execute(() -> {
            final JugAccount account = findAccountOrThrow(accountId);
            account.activate();
            return jugAccountRepository.save(account);
        });
    }

    private JugAccount findAccountOrThrow(final UUID accountId) {
        validateRequired(accountId, DomainErrorMessages.FIELD_ACCOUNT_ID);

        return jugAccountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private static <T> T validateRequired(final T value, final String fieldName) {
        if (value == null) {
            throw new RequiredFieldException(fieldName);
        }
        return value;
    }
}

