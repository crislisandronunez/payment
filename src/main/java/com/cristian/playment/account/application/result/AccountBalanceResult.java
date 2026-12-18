package com.cristian.playment.account.application.result;

import com.cristian.playment.account.domain.MoneyAccount;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Saldo de una cuenta y momento hasta el que se calcularon sus movimientos. */
public record AccountBalanceResult(UUID accountId, MoneyAccount balance, Instant asOf) {

    public AccountBalanceResult {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(balance, "El saldo es obligatorio");
        Objects.requireNonNull(asOf, "El momento del cálculo es obligatorio");
    }
}
