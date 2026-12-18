package com.cristian.playment.transfer.application.result;

import com.cristian.playment.transfer.domain.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Saldo y moneda devueltos para validar una transferencia. */
public record AccountBalanceResult(
        BigDecimal amount,
        Currency currency) {

    public AccountBalanceResult {
        Objects.requireNonNull(amount, "El saldo es obligatorio");
        Objects.requireNonNull(currency, "La moneda del saldo es obligatoria");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El saldo no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
