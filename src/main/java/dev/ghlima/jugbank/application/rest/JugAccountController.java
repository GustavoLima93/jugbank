package dev.ghlima.jugbank.application.rest;

import dev.ghlima.jugbank.application.request.AmountOperationRequest;
import dev.ghlima.jugbank.application.request.CreateJugAccountRequest;
import dev.ghlima.jugbank.application.request.TransferRequest;
import dev.ghlima.jugbank.application.response.JugAccountResponse;
import dev.ghlima.jugbank.application.service.TransactionalJugAccountService;
import dev.ghlima.jugbank.domain.entity.JugAccount;
import dev.ghlima.jugbank.domain.entity.enums.JugAccountStatus;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/v1/accounts")
public class JugAccountController {
    private final TransactionalJugAccountService jugAccountService;

    public JugAccountController(final TransactionalJugAccountService jugAccountService) {
        this.jugAccountService = jugAccountService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> createAccount(@Valid @RequestBody final CreateJugAccountRequest request) {
        final Instant now = Instant.now();

        final JugAccount accountToCreate = new JugAccount(
                UUID.randomUUID(),
                request.accountNumber(),
                request.agency(),
                request.ownerId(),
                request.initialBalance(),
                JugAccountStatus.ACTIVE,
                now,
                now
        );

        final JugAccount createdAccount = jugAccountService.create(accountToCreate);
        final JugAccountResponse response = JugAccountResponse.fromDomain(createdAccount);
        final URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{accountId}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping(value = "/{accountId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> findById(@PathVariable final UUID accountId) {
        final JugAccount account = jugAccountService.findById(accountId);
        final JugAccountResponse response = JugAccountResponse.fromDomain(account);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/{accountId}/deposits", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> deposit(
            @PathVariable final UUID accountId,
            @Valid @RequestBody final AmountOperationRequest request
    ) {
        final JugAccount updatedAccount = jugAccountService.deposit(accountId, request.value());
        final JugAccountResponse response = JugAccountResponse.fromDomain(updatedAccount);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/{accountId}/withdrawals", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> withdraw(
            @PathVariable final UUID accountId,
            @Valid @RequestBody final AmountOperationRequest request
    ) {
        final JugAccount updatedAccount = jugAccountService.withdraw(accountId, request.value());
        final JugAccountResponse response = JugAccountResponse.fromDomain(updatedAccount);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/{sourceAccountId}/transfers", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> transfer(
            @PathVariable final UUID sourceAccountId,
            @Valid @RequestBody final TransferRequest request
    ) {
        final JugAccount updatedSourceAccount = jugAccountService.transfer(
                sourceAccountId,
                request.destinationAccountId(),
                request.value()
        );
        final JugAccountResponse response = JugAccountResponse.fromDomain(updatedSourceAccount);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{accountId}/status/blocked", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> block(@PathVariable final UUID accountId) {
        final JugAccount blockedAccount = jugAccountService.block(accountId);
        final JugAccountResponse response = JugAccountResponse.fromDomain(blockedAccount);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{accountId}/status/active", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JugAccountResponse> activate(@PathVariable final UUID accountId) {
        final JugAccount activatedAccount = jugAccountService.activate(accountId);
        final JugAccountResponse response = JugAccountResponse.fromDomain(activatedAccount);
        return ResponseEntity.ok(response);
    }

}
