package com.cristian.playment.transfer.application.result;

import com.cristian.playment.transfer.domain.MoneyTransfer;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Datos principales de una transferencia creada. */
public record CreateTransferResult(
        UUID transferId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        MoneyTransfer money,
        Instant createdAt
) {
    public CreateTransferResult {
        Objects.requireNonNull(transferId, "El id de la transferencia es obligatorio");
        Objects.requireNonNull(sourceAccountId, "La cuenta de origen es obligatoria");
        Objects.requireNonNull(destinationAccountId, "La cuenta de destino es obligatoria");
        Objects.requireNonNull(money, "El importe de la transferencia es obligatorio");
        Objects.requireNonNull(createdAt, "La fecha de creación es obligatoria");
    }
}
