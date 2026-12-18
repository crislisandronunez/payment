package com.cristian.playment.ledger.application.result;

import com.cristian.playment.ledger.domain.MoneyLedger;

import java.util.Objects;
import java.util.UUID;

/** Identificadores y dinero de los movimientos registrados para una transferencia. */
public record TransferLedgerEntriesResult(
        UUID transferId,
        UUID debitEntryId,
        UUID creditEntryId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        MoneyLedger money
) {
    public TransferLedgerEntriesResult {
        Objects.requireNonNull(transferId, "El id de la transferencia es obligatorio");
        Objects.requireNonNull(debitEntryId, "El id del débito es obligatorio");
        Objects.requireNonNull(creditEntryId, "El id del crédito es obligatorio");
        Objects.requireNonNull(sourceAccountId, "La cuenta de origen es obligatoria");
        Objects.requireNonNull(destinationAccountId, "La cuenta de destino es obligatoria");
        Objects.requireNonNull(money, "El importe del movimiento es obligatorio");
    }
}
