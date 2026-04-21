package dev.ghlima.jugbank.domain.service;

import dev.ghlima.jugbank.domain.entity.JugAccount;

import java.math.BigDecimal;
import java.util.UUID;

public interface JugAccountService {

    JugAccount create(JugAccount jugAccount);

    JugAccount findById(UUID accountId);

    JugAccount deposit(UUID accountId, BigDecimal value);

    JugAccount withdraw(UUID accountId, BigDecimal value);

    JugAccount transfer(UUID sourceAccountId, UUID destinationAccountId, BigDecimal value);

    JugAccount block(UUID accountId);

    JugAccount activate(UUID accountId);
}

