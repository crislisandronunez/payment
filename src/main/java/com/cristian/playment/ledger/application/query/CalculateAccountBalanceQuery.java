package com.cristian.playment.ledger.application.query;

import com.cristian.playment.ledger.domain.Currency;

import java.util.Objects;
import java.util.UUID;

/** Identifica la cuenta y moneda cuyo saldo se debe calcular. */

public record CalculateAccountBalanceQuery(
        UUID accountId,
        Currency currency) {

    public CalculateAccountBalanceQuery {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(currency, "La moneda de la cuenta es obligatoria");
    }
}
