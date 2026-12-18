package com.cristian.playment.ledger.application.result;

import com.cristian.playment.ledger.domain.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

/** Saldo calculado y su moneda. */
public record AccountBalanceResult(BigDecimal amount, Currency currency, Instant asOf) {

    public AccountBalanceResult {
        Objects.requireNonNull(amount, "El saldo es obligatorio");
        Objects.requireNonNull(currency, "La moneda del saldo es obligatoria");
        Objects.requireNonNull(asOf, "El momento del cálculo es obligatorio");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El saldo no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
