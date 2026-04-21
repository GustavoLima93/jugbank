package dev.ghlima.jugbank.domain.repository;

import dev.ghlima.jugbank.domain.entity.JugAccount;

import java.util.Optional;
import java.util.UUID;

public interface JugAccountRepository {

    JugAccount save(JugAccount jugAccount);

    Optional<JugAccount> findById(UUID id);

    Optional<JugAccount> findByAccountNumberAndAgency(String accountNumber, String agency);
}

