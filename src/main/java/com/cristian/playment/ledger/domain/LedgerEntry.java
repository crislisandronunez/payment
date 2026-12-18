package com.cristian.playment.ledger.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Movimiento contable inmutable asociado a una transferencia y una cuenta. */
public final class LedgerEntry {

    private final UUID id;
    private final UUID transferId;
    private final UUID accountId;
    private final LedgerType type;
    private final MoneyLedger money;
    private final Instant createdAt;

    private LedgerEntry(
            UUID id,
            UUID transferId,
            UUID accountId,
            LedgerType type,
            MoneyLedger money,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.transferId = Objects.requireNonNull(transferId);
        this.accountId = Objects.requireNonNull(accountId);
        this.type = Objects.requireNonNull(type);
        this.money = Objects.requireNonNull(money);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static LedgerEntry debit(
            UUID transferId,
            UUID accountId,
            MoneyLedger money) {
        return new LedgerEntry(
                UUID.randomUUID(),
                transferId,
                accountId,
                LedgerType.DEBIT,
                money,
                Instant.now());
    }

    public static LedgerEntry credit(
            UUID transferId,
            UUID accountId,
            MoneyLedger money) {
        return new LedgerEntry(
                UUID.randomUUID(),
                transferId,
                accountId,
                LedgerType.CREDIT,
                money,
                Instant.now());
    }

    public static LedgerEntry reconstitute(
            UUID id,
            UUID transferId,
            UUID accountId,
            LedgerType type,
            MoneyLedger money,
            Instant createdAt
    ) {
        return new LedgerEntry(id, transferId, accountId, type, money, createdAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public LedgerType getType() {
        return type;
    }

    public MoneyLedger getMoney() {
        return money;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        LedgerEntry that = (LedgerEntry) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
