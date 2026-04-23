# Jugbank - DDD + Arquitetura Hexagonal (Ports and Adapters)

Este projeto implementa uma API de contas bancarias usando **Spring Boot**, com foco em **DDD tatico** e **Arquitetura Hexagonal**.

A ideia central e simples e poderosa: **o dominio conhece apenas regras de negocio e contratos (ports)**. Tudo que e framework, HTTP, JPA, transacao e banco fica fora do nucleo, em adapters de entrada e saida.

---

## 1) Objetivo arquitetural

O projeto foi organizado para atender tres objetivos:

1. **Isolar o dominio** de detalhes tecnicos (Spring, JPA, H2)
2. **Permitir troca de adapters** (ex.: REST por CLI, H2 por outro banco) sem reescrever regra de negocio
3. **Manter regra de negocio no lugar certo**: entidades e servicos de dominio

---

## 2) Estrutura de pastas e camadas

```text
src/main/java/dev/ghlima/jugbank
├── application/      # Adapter de entrada (REST), DTOs de request/response, tratamento HTTP
├── domain/           # Nucleo de negocio (entidade, regras, ports, servico de dominio)
└── infrastructure/   # Adapters de saida (JPA/H2), mapeamento, configuracao Spring
```

### Application (outside)
- `application/rest/JugAccountController.java`: endpoints HTTP
- `application/request/*.java`: contratos de entrada (DTO)
- `application/response/*.java`: contratos de saida (DTO)
- `application/rest/exception/*.java`: tradutor de excecoes para status HTTP

### Domain (inside)
- `domain/entity/JugAccount.java`: aggregate root e invariantes de negocio
- `domain/service/JugAccountService.java`: port de caso de uso
- `domain/service/impl/DomainJugAccountService.java`: implementacao de regra de aplicacao no dominio
- `domain/repository/JugAccountRepository.java`: port de persistencia
- `domain/repository/UnitOfWork.java`: port de transacao
- `domain/exception/*.java`: erros de negocio

### Infrastructure (outside)
- `infrastructure/repository/H2JugAccountRepository.java`: adapter JPA que implementa port de repositorio
- `infrastructure/repository/JpaJugAccountRepository.java`: Spring Data JPA
- `infrastructure/entity/JugAccountJpaEntity.java`: entidade de persistencia (anotada)
- `infrastructure/entity/mapper/JugAccountJpaMapper.java`: tradutor dominio <-> persistencia
- `infrastructure/persistence/TransactionalUnitOfWork.java`: adapter transacional
- `infrastructure/configuration/BeanConfiguration.java`: wiring de beans

---

## 3) Como a Arquitetura Hexagonal foi aplicada

## 3.1 Portas (interfaces no dominio)

O dominio declara o que precisa do mundo externo, sem saber como isso sera implementado.

```java
// src/main/java/dev/ghlima/jugbank/domain/repository/JugAccountRepository.java
public interface JugAccountRepository {
    JugAccount save(JugAccount jugAccount);
    Optional<JugAccount> findById(UUID id);
    Optional<JugAccount> findByAccountNumberAndAgency(String accountNumber, String agency);
}
```

```java
// src/main/java/dev/ghlima/jugbank/domain/repository/UnitOfWork.java
public interface UnitOfWork {
    <T> T execute(Supplier<T> work);
    void executeVoid(Runnable work);
}
```

```java
// src/main/java/dev/ghlima/jugbank/domain/service/JugAccountService.java
public interface JugAccountService {
    JugAccount create(JugAccount jugAccount);
    JugAccount findById(UUID accountId);
    JugAccount deposit(UUID accountId, BigDecimal value);
    JugAccount withdraw(UUID accountId, BigDecimal value);
    JugAccount transfer(UUID sourceAccountId, UUID destinationAccountId, BigDecimal value);
    JugAccount block(UUID accountId);
    JugAccount activate(UUID accountId);
}
```

## 3.2 Adapters de saida (infra implementa as portas)

```java
// src/main/java/dev/ghlima/jugbank/infrastructure/repository/H2JugAccountRepository.java
@Repository
@Primary
public class H2JugAccountRepository implements JugAccountRepository {
    // implementa save/find usando Spring Data JPA
}
```

```java
// src/main/java/dev/ghlima/jugbank/infrastructure/persistence/TransactionalUnitOfWork.java
@Component
public class TransactionalUnitOfWork implements UnitOfWork {
    @Override
    @Transactional
    public <T> T execute(Supplier<T> work) {
        return work.get();
    }
}
```

## 3.3 Adapter de entrada (REST)

O controller apenas orquestra: recebe HTTP, valida DTO, invoca port de caso de uso e retorna resposta.

```java
// src/main/java/dev/ghlima/jugbank/application/rest/JugAccountController.java
@PostMapping(value = "/{accountId}/deposits")
public ResponseEntity<JugAccountResponse> deposit(
        @PathVariable final UUID accountId,
        @Valid @RequestBody final AmountOperationRequest request
) {
    final JugAccount updatedAccount = jugAccountService.deposit(accountId, request.value());
    return ResponseEntity.ok(JugAccountResponse.fromDomain(updatedAccount));
}
```

## 3.4 Wiring (infra conecta tudo)

```java
// src/main/java/dev/ghlima/jugbank/infrastructure/configuration/BeanConfiguration.java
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
```

Esse ponto e importante: o `DomainJugAccountService` nao tem anotacao Spring. O dominio continua agnostico de framework.

---

## 4) Enfase: dominio desacoplado e por que isso importa

A camada de dominio (`domain/*`) concentra as regras criticas:

- bloqueio/ativacao de conta
- validacao de operacoes (valor obrigatorio e > 0)
- validacao de saldo suficiente
- proibicao de transferencia para mesma conta
- controle de estado da conta ativa/inativa

Trecho da entidade:

```java
// src/main/java/dev/ghlima/jugbank/domain/entity/JugAccount.java
public void withdraw(final BigDecimal value) {
    validateOperationAmount(value);
    ensureAccountCanOperate();
    ensureSufficientFunds(value);

    this.balance = this.balance.subtract(value);
    touch();
}
```

A entidade **nao possui** anotacoes de JPA (`@Entity`) nem dependencias de Spring. Isso reduz acoplamento e permite:

1. Testar regras sem subir contexto Spring
2. Trocar persistencia sem mexer na regra
3. Reusar dominio em outros adapters de entrada (CLI, mensageria, gRPC)

---

## 5) Fluxo de uma requisicao (exemplo: deposito)

```text
HTTP POST /v1/accounts/{id}/deposits
  -> JugAccountController (application)
    -> JugAccountService (port)
      -> DomainJugAccountService (domain)
        -> UnitOfWork.execute(...) (port)
          -> TransactionalUnitOfWork (infrastructure)
        -> JugAccountRepository.findById/save (port)
          -> H2JugAccountRepository + Spring Data JPA (infrastructure)
            -> JugAccountJpaMapper <-> JugAccountJpaEntity
```

---

## 6) Decisao de modelagem relevante: criacao x reidratacao de conta

Regra de negocio aplicada:

- **Criacao** de conta: saldo inicial e `0`
- **Reidratacao** (carregar do banco): usa saldo persistido

Implementacao no dominio:

```java
// construtor de criacao
public JugAccount(..., JugAccountStatus status, Instant createdAt, Instant updatedAt, Long version) {
    this(..., BigDecimal.ZERO, status, createdAt, updatedAt, version);
}

// construtor de reidratacao
public JugAccount(..., BigDecimal balance, JugAccountStatus status, Instant createdAt, Instant updatedAt, Long version) {
    this.balance = validateBalance(balance);
}
```

E no mapper de infraestrutura:

```java
// src/main/java/dev/ghlima/jugbank/infrastructure/entity/mapper/JugAccountJpaMapper.java
public JugAccount toDomain() {
    return new JugAccount(id, accountNumber, agency, ownerId, balance, status, createdAt, updatedAt, version);
}
```

Resultado: a regra de criacao foi mantida sem perder saldo ao ler dados persistidos.

---

## 7) Tratamento de erros por camada

- **Domain**: lanca excecoes de negocio (`AccountInactiveException`, `InsufficientFundsException`, etc.)
- **Application**: `GlobalRestExceptionHandler` traduz excecoes para HTTP (`404`, `409`, `422`, `400`, `500`)

Isso evita poluir o dominio com codigos HTTP e mantem cada camada na sua responsabilidade.

---

## 8) Endpoints principais

Com base em `/.http/jugbank.http`:

- `POST /v1/accounts`
- `GET /v1/accounts/{accountId}`
- `POST /v1/accounts/{accountId}/deposits`
- `POST /v1/accounts/{accountId}/withdrawals`
- `POST /v1/accounts/{sourceAccountId}/transfers`
- `PATCH /v1/accounts/{accountId}/status/blocked`
- `PATCH /v1/accounts/{accountId}/status/active`

---

## 9) Como executar

### Requisitos
- Java 21

### Rodar aplicacao

```bash
./mvnw spring-boot:run
```

### Rodar testes

```bash
./mvnw test
```

---

## 10) Testes e cobertura arquitetural atual

Testes presentes no projeto:

- `src/test/java/dev/ghlima/jugbank/JugbankApplicationTests.java`
  - valida que o contexto sobe e o bean `JugAccountService` foi montado
- `src/test/java/dev/ghlima/jugbank/domain/entity/JugAccountTest.java`
  - valida regra de saldo inicial na criacao
  - valida reidratacao com saldo persistido
- `src/test/java/dev/ghlima/jugbank/infrastructure/entity/mapper/JugAccountJpaMapperTest.java`
  - valida mapeamento de saldo da entidade JPA para dominio

Sugestao de evolucao natural:

1. testes unitarios para `DomainJugAccountService` com repositorio mockado
2. testes de contrato dos adapters (application e infrastructure)
3. testes de concorrencia para cenarios de transferencia/lock otimista

---

## 11) Pontos fortes da implementacao

- Separacao clara de responsabilidades entre camadas
- Dominio sem dependencia de framework
- Ports explicitos para persistencia e transacao
- Adapters substituiveis sem impacto no nucleo
- Tratamento de erro centralizado na camada de aplicacao

---

## 12) Conclusao

O projeto aplica bem os conceitos do artigo: **dominio no centro, adapters nas bordas**.

A principal disciplina arquitetural observada e: **a regra de negocio vive no dominio e o dominio nao conhece detalhes de tecnologia**.

Esse desacoplamento torna o sistema mais testavel, mais facil de evoluir e preparado para trocar interface de entrada ou mecanismo de persistencia com custo muito menor.

