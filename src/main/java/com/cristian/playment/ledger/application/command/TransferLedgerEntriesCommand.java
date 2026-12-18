package com.cristian.playment.ledger.application.command;

import com.cristian.playment.ledger.domain.MoneyLedger;

import java.util.Objects;
import java.util.UUID;

/** Datos para registrar el débito y el crédito de una transferencia. */
public record TransferLedgerEntriesCommand(
        UUID transferId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        MoneyLedger money
) {
    public TransferLedgerEntriesCommand {
        Objects.requireNonNull(transferId, "El id de la transferencia es obligatorio");
        Objects.requireNonNull(sourceAccountId, "La cuenta de origen es obligatoria");
        Objects.requireNonNull(destinationAccountId, "La cuenta de destino es obligatoria");
        Objects.requireNonNull(money, "El importe del movimiento es obligatorio");
        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("El origen y el destino deben ser cuentas distintas");
        }
    }
}
