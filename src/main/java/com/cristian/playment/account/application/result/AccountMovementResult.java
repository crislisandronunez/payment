package com.cristian.playment.account.application.result;

import com.cristian.playment.account.domain.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Datos de un movimiento devueltos en el historial de una cuenta. */
public record AccountMovementResult(
        UUID movementId,
        UUID transferId,
        UUID accountId,
        MovementDirection direction,
        BigDecimal amount,
        Currency currency,
        Instant createdAt
) {
    public AccountMovementResult {
        Objects.requireNonNull(movementId, "El id del movimiento es obligatorio");
        Objects.requireNonNull(transferId, "El id de la transferencia es obligatorio");
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(direction, "La dirección del movimiento es obligatoria");
        Objects.requireNonNull(amount, "El importe del movimiento es obligatorio");
        Objects.requireNonNull(currency, "La moneda del movimiento es obligatoria");
        Objects.requireNonNull(createdAt, "La fecha del movimiento es obligatoria");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe del movimiento debe ser positivo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El importe no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
