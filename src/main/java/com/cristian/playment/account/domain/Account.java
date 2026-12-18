package com.cristian.playment.account.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Representa una cuenta de cliente o una fuente simulada de fondos. */
public final class Account {

    private final UUID id;
    private final UUID customerId;
    private final AccountType type;
    private final Currency currency;
    private AccountState state;
    private final Instant createdAt;
    private Instant updatedAt;

    private Account(
            UUID id,
            UUID customerId,
            AccountType type,
            Currency currency,
            AccountState state,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "El id es obligatorio");
        this.type = Objects.requireNonNull(type, "El tipo de cuenta es obligatorio");
        this.currency = Objects.requireNonNull(currency, "La moneda es obligatoria");
        this.state = Objects.requireNonNull(state, "El estado de la cuenta es obligatorio");
        this.createdAt = Objects.requireNonNull(createdAt, "La fecha de creación es obligatoria");
        this.updatedAt = Objects.requireNonNull(updatedAt, "La fecha de actualización es obligatoria");

        validateOwnership(type, customerId);
        this.customerId = customerId;
    }

    private static void validateOwnership(AccountType type, UUID customerId) {
        if (type == AccountType.CUSTOMER && customerId == null) {
            throw new IllegalArgumentException("Una cuenta de cliente debe tener un customerId obligatorio");
        }
        if (type == AccountType.SIMULATED_FUNDING_SOURCE && customerId != null) {
            throw new IllegalArgumentException("La fuente de fondos simulada no puede pertenecer a un cliente");
        }
    }

    public static Account create(UUID customerId, Currency currency) {
        Instant now = Instant.now();
        return new Account(
                UUID.randomUUID(),
                customerId,
                AccountType.CUSTOMER,
                currency,
                AccountState.ACTIVE,
                now,
                now
        );
    }

    public static Account createSimulatedFundingSource(Currency currency) {
        Instant now = Instant.now();
        return new Account(
                UUID.randomUUID(),
                null,
                AccountType.SIMULATED_FUNDING_SOURCE,
                currency,
                AccountState.ACTIVE,
                now,
                now
        );
    }

    public static Account reconstitute(
            UUID id,
            UUID customerId,
            AccountType type,
            Currency currency,
            AccountState state,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Account(
                id,
                customerId,
                type,
                currency,
                state,
                createdAt,
                updatedAt
        );
    }

    public boolean isOwnedBy(UUID customerId) {
        return this.type == AccountType.CUSTOMER && Objects.equals(this.customerId, customerId);
    }

    public boolean isFundingSource() {
        return this.type == AccountType.SIMULATED_FUNDING_SOURCE;
    }

    public void suspend() {
        this.state = AccountState.SUSPENDED;
        this.updatedAt = Instant.now();
    }

    public void block() {
        this.state = AccountState.BLOCKED;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public AccountType getType() {
        return type;
    }

    public Currency getCurrency() {
        return currency;
    }

    public AccountState getState() {
        return state;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(id, account.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
