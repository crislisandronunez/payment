package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.application.query.ListAccountMovementsQuery;
import com.cristian.playment.ledger.application.result.LedgerEntryPage;
import com.cristian.playment.ledger.domain.Currency;
import com.cristian.playment.ledger.domain.LedgerEntry;
import com.cristian.playment.ledger.domain.LedgerType;
import com.cristian.playment.ledger.domain.MoneyLedger;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba la consulta y traducción de páginas del historial del ledger. */
class ListAccountMovementsTest {

    @Test
    void mapsPageEntriesAndPassesCursorAndLimitToPersistence() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        UUID transferId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        LedgerEntry entry = LedgerEntry.debit(
                transferId,
                accountId,
                new MoneyLedger(new BigDecimal("12.50"), Currency.ARS)
        );
        LedgerEntry reconstitutedEntry = LedgerEntry.reconstitute(
                entry.getId(),
                transferId,
                accountId,
                LedgerType.DEBIT,
                entry.getMoney(),
                createdAt
        );
        when(persistence.findPageByAccountId(accountId, 25, "cursor"))
                .thenReturn(new LedgerEntryPage(List.of(reconstitutedEntry), Optional.of("next-cursor")));

        var result = new ListAccountMovements(persistence).list(
                new ListAccountMovementsQuery(accountId, 25, "cursor")
        );

        assertEquals(1, result.items().size());
        assertEquals(entry.getId(), result.items().get(0).movementId());
        assertEquals(transferId, result.items().get(0).transferId());
        assertEquals(accountId, result.items().get(0).accountId());
        assertEquals(LedgerType.DEBIT, result.items().get(0).direction());
        assertEquals(entry.getMoney(), result.items().get(0).money());
        assertEquals(createdAt, result.items().get(0).createdAt());
        assertEquals(Optional.of("next-cursor"), result.nextCursor());
        verify(persistence).findPageByAccountId(accountId, 25, "cursor");
    }

    @Test
    void returnsEmptyPageWhenAccountHasNoMovements() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        when(persistence.findPageByAccountId(accountId, 50, null))
                .thenReturn(new LedgerEntryPage(List.of(), Optional.empty()));

        var result = new ListAccountMovements(persistence).list(
                new ListAccountMovementsQuery(accountId, 50, null)
        );

        assertEquals(List.of(), result.items());
        assertEquals(Optional.empty(), result.nextCursor());
    }

    @Test
    void rejectsEntriesReturnedForAnotherAccount() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        LedgerEntry entry = LedgerEntry.credit(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyLedger(new BigDecimal("1.00"), Currency.ARS)
        );
        when(persistence.findPageByAccountId(accountId, 10, null))
                .thenReturn(new LedgerEntryPage(List.of(entry), Optional.empty()));

        assertThrows(IllegalStateException.class, () ->
                new ListAccountMovements(persistence).list(
                        new ListAccountMovementsQuery(accountId, 10, null)
                )
        );
    }

    @Test
    void rejectsPageLargerThanRequestedLimit() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID accountId = UUID.randomUUID();
        List<LedgerEntry> entries = List.of(
                entry(accountId),
                entry(accountId)
        );
        when(persistence.findPageByAccountId(accountId, 1, null))
                .thenReturn(new LedgerEntryPage(entries, Optional.empty()));

        assertThrows(IllegalStateException.class, () ->
                new ListAccountMovements(persistence).list(
                        new ListAccountMovementsQuery(accountId, 1, null)
                )
        );
    }

    @Test
    void queryRejectsInvalidLimitAndBlankCursor() {
        UUID accountId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> new ListAccountMovementsQuery(accountId, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ListAccountMovementsQuery(accountId, 101, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ListAccountMovementsQuery(accountId, 50, " "));
    }

    private LedgerEntry entry(UUID accountId) {
        return LedgerEntry.credit(
                UUID.randomUUID(),
                accountId,
                new MoneyLedger(new BigDecimal("1.00"), Currency.ARS)
        );
    }
}
