package com.cristian.playment.ledger.application.result;

import com.cristian.playment.ledger.domain.LedgerType;
import com.cristian.playment.ledger.domain.MoneyLedger;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Datos de un movimiento contable para una consulta paginada. */
public record LedgerMovementResult(
        UUID movementId,
        UUID transferId,
        UUID accountId,
        LedgerType direction,
        MoneyLedger money,
        Instant createdAt
) {
    public LedgerMovementResult {
        Objects.requireNonNull(movementId, "El id del movimiento es obligatorio");
        Objects.requireNonNull(transferId, "El id de la transferencia es obligatorio");
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(direction, "La dirección del movimiento es obligatoria");
        Objects.requireNonNull(money, "El dinero del movimiento es obligatorio");
        Objects.requireNonNull(createdAt, "La fecha del movimiento es obligatoria");
    }
}
