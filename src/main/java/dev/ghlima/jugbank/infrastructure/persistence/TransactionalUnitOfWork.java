package dev.ghlima.jugbank.infrastructure.persistence;

import dev.ghlima.jugbank.domain.repository.UnitOfWork;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

@Component
public class TransactionalUnitOfWork implements UnitOfWork {

    @Override
    @Transactional
    public <T> T execute(Supplier<T> work) {
        return work.get();
    }

    @Override
    @Transactional
    public void executeVoid(Runnable work) {
        work.run();
    }
}
