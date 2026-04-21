package dev.ghlima.jugbank.infrastructure.repository;

import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.exception.DomainException;
import dev.ghlima.jugbank.domain.repository.JugAccountRepository;
import dev.ghlima.jugbank.infrastructure.entity.JugAccountJpaEntity;
import dev.ghlima.jugbank.infrastructure.entity.mapper.JugAccountJpaMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


@Repository
@Primary
public class H2JugAccountRepository implements JugAccountRepository {

    private final JpaJugAccountRepository jugAccountRepository;

    public H2JugAccountRepository(final JpaJugAccountRepository jugAccountRepository) {
        this.jugAccountRepository = jugAccountRepository;
    }


    @Override
    @Transactional
    public JugAccount save(final JugAccount jugAccount) {
        final JugAccount accountToSave = Objects.requireNonNull(jugAccount, "JugAccount is required");

        try {
            final JugAccountJpaEntity entity = JugAccountJpaMapper.fromDomain(accountToSave).toEntity();
            final JugAccountJpaEntity persisted = jugAccountRepository.save(entity);
            return JugAccountJpaMapper.fromEntity(persisted).toDomain();
        } catch (DataIntegrityViolationException ex) {
            throw new DomainException("Account number and agency already in use");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JugAccount> findById(final UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        return jugAccountRepository.findById(id)
                .map(JugAccountJpaMapper::fromEntity)
                .map(JugAccountJpaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JugAccount> findByAccountNumberAndAgency(final String accountNumber, final String agency) {
        if (accountNumber == null || agency == null) {
            return Optional.empty();
        }

        return jugAccountRepository.findByAccountNumberAndAgency(accountNumber.trim(), agency.trim())
                .map(JugAccountJpaMapper::fromEntity)
                .map(JugAccountJpaMapper::toDomain);
    }
}
