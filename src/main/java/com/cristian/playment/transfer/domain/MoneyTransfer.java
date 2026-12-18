package com.cristian.playment.transfer.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Representa el importe y la moneda de una transferencia. */
public record MoneyTransfer(BigDecimal amount, Currency currency) {

    public MoneyTransfer {
        Objects.requireNonNull(amount, "El importe es obligatorio");
        Objects.requireNonNull(currency, "La moneda es obligatoria");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe debe ser positivo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El importe no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
