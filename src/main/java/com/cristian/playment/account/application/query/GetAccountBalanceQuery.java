package com.cristian.playment.account.application.query;

import java.util.Objects;
import java.util.UUID;

/** Identifica la cuenta propia cuyo saldo se quiere consultar. */

public record GetAccountBalanceQuery(
        UUID accountId,
        UUID requestingCustomerId) {

    public GetAccountBalanceQuery {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(requestingCustomerId, "El cliente solicitante es obligatorio");
    }
}
