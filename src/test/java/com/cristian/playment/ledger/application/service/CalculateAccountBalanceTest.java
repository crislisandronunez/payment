package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.application.query.CalculateAccountBalanceQuery;
import com.cristian.playment.ledger.application.result.LedgerEntriesSnapshot;
import com.cristian.playment.ledger.domain.Currency;
import com.cristian.playment.ledger.domain.LedgerEntry;
import com.cristian.playment.ledger.domain.MoneyLedger;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Comprueba el cálculo del saldo a partir de movimientos contables. */
class CalculateAccountBalanceTest {

    @Test
    void calculatesBalanceFromCreditsAndDebits() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        UUID transferId = UUID.randomUUID();
        LedgerEntriesSnapshot snapshot = snapshot(List.of(
                LedgerEntry.credit(
                        transferId, accountId, new MoneyLedger(new BigDecimal("100.00"), Currency.ARS)
                ),
                LedgerEntry.debit(
                        transferId, accountId, new MoneyLedger(new BigDecimal("25.50"), Currency.ARS)
                )
        ));
        when(persistence.findSnapshotByAccountId(accountId)).thenReturn(snapshot);

        var result = new CalculateAccountBalance(persistence).calculate(
                new CalculateAccountBalanceQuery(accountId, Currency.ARS)
        );

        assertEquals(new BigDecimal("74.50"), result.amount());
        assertEquals(Currency.ARS, result.currency());
        assertEquals(snapshot.asOf(), result.asOf());
    }

    @Test
    void returnsZeroForAnAccountWithoutMovements() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        when(persistence.findSnapshotByAccountId(accountId)).thenReturn(snapshot(List.of()));

        var result = new CalculateAccountBalance(persistence).calculate(
                new CalculateAccountBalanceQuery(accountId, Currency.ARS)
        );

        assertEquals(new BigDecimal("0.00"), result.amount());
    }

    @Test
    void rejectsLedgerEntriesThatWouldProduceANegativeBalance() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        when(persistence.findSnapshotByAccountId(accountId)).thenReturn(snapshot(List.of(
                LedgerEntry.debit(
                        UUID.randomUUID(), accountId, new MoneyLedger(new BigDecimal("1.00"), Currency.ARS)
                )
        )));

        assertThrows(IllegalStateException.class, () ->
                new CalculateAccountBalance(persistence).calculate(
                        new CalculateAccountBalanceQuery(accountId, Currency.ARS)
                )
        );
    }

    @Test
    void rejectsEntriesReturnedForAnotherAccount() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        when(persistence.findSnapshotByAccountId(accountId)).thenReturn(snapshot(List.of(
                LedgerEntry.credit(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        new MoneyLedger(new BigDecimal("1.00"), Currency.ARS)
                )
        )));

        assertThrows(IllegalStateException.class, () ->
                new CalculateAccountBalance(persistence).calculate(
                        new CalculateAccountBalanceQuery(accountId, Currency.ARS)
                )
        );
    }

    private LedgerEntriesSnapshot snapshot(List<LedgerEntry> entries) {
        return new LedgerEntriesSnapshot(entries, Instant.parse("2026-01-01T10:00:00Z"));
    }
}
