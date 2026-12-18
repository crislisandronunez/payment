package com.cristian.playment.ledger.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Representa el importe y la moneda de un movimiento del ledger. */
public record MoneyLedger(BigDecimal amount, Currency currency) {

    public MoneyLedger {
        Objects.requireNonNull(amount, "El importe es obligatorio");
        Objects.requireNonNull(currency, "La moneda es obligatoria");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe del movimiento debe ser positivo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El importe no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
