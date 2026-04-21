package dev.ghlima.jugbank.application.service;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.service.JugAccountService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Primary
@Transactional(readOnly = true)
public class TransactionalJugAccountService implements JugAccountService {

    private final JugAccountService domainService;

    public TransactionalJugAccountService(final JugAccountService domainService) {
        this.domainService = domainService;
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount create(final JugAccount jugAccount) {
        return domainService.create(jugAccount);
    }

    @Override
    public JugAccount findById(final UUID accountId) {
        return domainService.findById(accountId);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount deposit(final UUID accountId, final BigDecimal value) {
        return domainService.deposit(accountId, value);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount withdraw(final UUID accountId, final BigDecimal value) {
        return domainService.withdraw(accountId, value);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount transfer(final UUID sourceAccountId, final UUID destinationAccountId, final BigDecimal value) {
        return domainService.transfer(sourceAccountId, destinationAccountId, value);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount block(final UUID accountId) {
        return domainService.block(accountId);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public JugAccount activate(final UUID accountId) {
        return domainService.activate(accountId);
    }
}

