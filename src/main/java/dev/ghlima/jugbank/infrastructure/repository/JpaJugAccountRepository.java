package dev.ghlima.jugbank.infrastructure.repository;

import dev.ghlima.jugbank.infrastructure.entity.JugAccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaJugAccountRepository extends JpaRepository<JugAccountJpaEntity, UUID> {

	@Lock(LockModeType.PESSIMISTIC_READ)
	Optional<JugAccountJpaEntity> findByAccountNumberAndAgency(String accountNumber, String agency);
}
