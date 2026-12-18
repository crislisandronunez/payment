package com.cristian.playment.transfer.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Representa una transferencia interna completada entre dos cuentas. */
public class Transfer {

    private final UUID id;
    private final UUID accountId;
    private final UUID destinationAccount;
    private final MoneyTransfer money;
    private final Instant createAt;

    private Transfer(
            UUID id,
            UUID accountId,
            UUID destinationAccount,
            MoneyTransfer money,
            Instant createAt
    ){
        this.id = Objects.requireNonNull(id, "El id es obligatorio");
        this.accountId = Objects.requireNonNull(accountId,"La cuenta de origen es obligatoria");
        this.destinationAccount = Objects.requireNonNull(destinationAccount,"La cuenta de destino es obligatoria");
        this.money = Objects.requireNonNull(money,"El importe es obligatorio");
        this.createAt = Objects.requireNonNull(createAt,"La fecha de creacion es obligatoria");
    }

    public static Transfer create(
            UUID accountId,
            UUID destinationAccount,
            MoneyTransfer money
    ){
        validateDifferentAccounts(accountId, destinationAccount);

        return new Transfer(
                UUID.randomUUID(),
                accountId,
                destinationAccount,
                money,
                Instant.now());
    }

    public static Transfer reconstitute(
            UUID id,
            UUID accountId,
            UUID destinationAccount,
            MoneyTransfer money,
            Instant createAt
    ){
        return new Transfer(
                id,
                accountId,
                destinationAccount,
                money,
                createAt
        );
    }

    private static void validateDifferentAccounts(UUID accountId, UUID destinationAccount) {
        Objects.requireNonNull(accountId, "La cuenta de origen es obligatoria");
        Objects.requireNonNull(destinationAccount, "La cuenta de destino es obligatoria");
        if (accountId.equals(destinationAccount)) {
            throw new IllegalArgumentException("El origen y el destino deben ser cuentas distintas");
        }

    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getDestinationAccount() {
        return destinationAccount;
    }

    public MoneyTransfer getMoney() {
        return money;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Transfer transfer = (Transfer) o;
        return Objects.equals(id, transfer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
