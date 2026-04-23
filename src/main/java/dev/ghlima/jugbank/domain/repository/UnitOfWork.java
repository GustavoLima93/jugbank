package dev.ghlima.jugbank.domain.repository;

import java.util.function.Supplier;

/**
 * Port que abstrai a demarcação transacional.
 * O domínio pede atomicidade sem saber como ela é implementada.
 */
public interface UnitOfWork {

    <T> T execute(Supplier<T> work);

    void executeVoid(Runnable work);
}
