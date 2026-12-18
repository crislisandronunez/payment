package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.command.TransferLedgerEntriesCommand;
import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.domain.Currency;
import com.cristian.playment.ledger.domain.LedgerEntry;
import com.cristian.playment.ledger.domain.LedgerType;
import com.cristian.playment.ledger.domain.MoneyLedger;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Comprueba la creación del par contable de una transferencia. */
class RecordTransferLedgerEntriesTest {

    @Test
    void recordsEqualDebitAndCreditEntriesLinkedToTheSameTransfer() {
        LedgerPersistence persistence = mock(LedgerPersistence.class);
        UUID transferId = UUID.randomUUID();
        UUID sourceAccountId = UUID.randomUUID();
        UUID destinationAccountId = UUID.randomUUID();
        MoneyLedger money = new MoneyLedger(new BigDecimal("12.50"), Currency.ARS);

        var result = new RecordTransferLedgerEntries(persistence).record(
                new TransferLedgerEntriesCommand(
                        transferId, sourceAccountId, destinationAccountId, money
                )
        );

        ArgumentCaptor<LedgerEntry> debitCaptor = ArgumentCaptor.forClass(LedgerEntry.class);
        ArgumentCaptor<LedgerEntry> creditCaptor = ArgumentCaptor.forClass(LedgerEntry.class);
        verify(persistence).savePair(debitCaptor.capture(), creditCaptor.capture());
        LedgerEntry debit = debitCaptor.getValue();
        LedgerEntry credit = creditCaptor.getValue();

        assertEquals(LedgerType.DEBIT, debit.getType());
        assertEquals(LedgerType.CREDIT, credit.getType());
        assertEquals(transferId, debit.getTransferId());
        assertEquals(transferId, credit.getTransferId());
        assertEquals(sourceAccountId, debit.getAccountId());
        assertEquals(destinationAccountId, credit.getAccountId());
        assertEquals(debit.getMoney(), credit.getMoney());
        assertEquals(debit.getId(), result.debitEntryId());
        assertEquals(credit.getId(), result.creditEntryId());
    }

    @Test
    void rejectsEntriesForTheSameAccount() {
        UUID accountId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new TransferLedgerEntriesCommand(
                        UUID.randomUUID(),
                        accountId,
                        accountId,
                        new MoneyLedger(new BigDecimal("1.00"), Currency.ARS)
                )
        );
    }
}
