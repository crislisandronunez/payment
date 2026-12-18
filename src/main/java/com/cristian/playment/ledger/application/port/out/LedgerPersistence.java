package com.cristian.playment.ledger.application.port.out;

import com.cristian.playment.ledger.application.result.LedgerEntryPage;
import com.cristian.playment.ledger.application.result.LedgerEntriesSnapshot;
import com.cristian.playment.ledger.domain.LedgerEntry;

import java.util.UUID;

/** Puerto para guardar pares contables y paginar movimientos por fecha e id descendentes. */
public interface LedgerPersistence {

    // Guarda juntos el débito y el crédito de la transferencia.
    void savePair(LedgerEntry debit, LedgerEntry credit);

    LedgerEntriesSnapshot findSnapshotByAccountId(UUID accountId);

    LedgerEntryPage findPageByAccountId(UUID accountId, int limit, String cursor);
}
