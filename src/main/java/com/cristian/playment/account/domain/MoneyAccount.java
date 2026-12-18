package com.cristian.playment.account.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Representa un saldo de cuenta con importe y moneda. */
public record MoneyAccount(BigDecimal amount, Currency currency) {

    public static final MoneyAccount ZERO = new MoneyAccount(BigDecimal.ZERO, Currency.ARS);

    public MoneyAccount {
        Objects.requireNonNull(amount, "El saldo no puede ser nulo");
        Objects.requireNonNull(currency, "La moneda no puede ser nula");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("El saldo no puede tener más de dos posiciones decimales");
        }
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static MoneyAccount of(BigDecimal amount, Currency currency) {
        return new MoneyAccount(amount, currency);
    }

    public boolean hasEnough(MoneyAccount debitAmount) {
        validateOperationAmount(debitAmount);
        ensureSameCurrency(debitAmount);
        return amount.compareTo(debitAmount.amount) >= 0;
    }

    public MoneyAccount add(MoneyAccount creditAmount) {
        validateOperationAmount(creditAmount);
        ensureSameCurrency(creditAmount);
        return new MoneyAccount(amount.add(creditAmount.amount), currency);
    }

    public MoneyAccount subtract(MoneyAccount debitAmount) {
        validateOperationAmount(debitAmount);
        ensureSameCurrency(debitAmount);
        if (!hasEnough(debitAmount)) {
            throw new IllegalStateException("Saldo insuficiente para realizar la operación");
        }
        return new MoneyAccount(amount.subtract(debitAmount.amount), currency);
    }

    private static void validateOperationAmount(MoneyAccount operationAmount) {
        Objects.requireNonNull(operationAmount, "El importe de la operación no puede ser nulo");
        if (operationAmount.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El importe de la operación debe ser positivo");
        }
    }

    private void ensureSameCurrency(MoneyAccount other) {
        if (currency != other.currency) {
            throw new IllegalArgumentException("No se pueden operar importes de monedas distintas");
        }
    }
}
