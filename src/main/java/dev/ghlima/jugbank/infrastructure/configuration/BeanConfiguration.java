package dev.ghlima.jugbank.infrastructure.configuration;

import dev.ghlima.jugbank.domain.repository.JugAccountRepository;
import dev.ghlima.jugbank.domain.repository.UnitOfWork;
import dev.ghlima.jugbank.domain.service.JugAccountService;
import dev.ghlima.jugbank.domain.service.impl.DomainJugAccountService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class BeanConfiguration {

    @Bean
    JugAccountService jugAccountService(
            final JugAccountRepository jugAccountRepository,
            final UnitOfWork unitOfWork
    ) {
        return new DomainJugAccountService(jugAccountRepository, unitOfWork);
    }
}
