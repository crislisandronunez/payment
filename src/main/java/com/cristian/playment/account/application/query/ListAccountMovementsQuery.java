package com.cristian.playment.account.application.query;

import java.util.Objects;
import java.util.UUID;

/** Identifica la cuenta, el solicitante y la página de movimientos requerida. */
public record ListAccountMovementsQuery(
        UUID accountId,
        UUID requestingCustomerId,
        int limit,
        String cursor
) {
    public static final int DEFAULT_LIMIT = 50;

    public ListAccountMovementsQuery {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(requestingCustomerId, "El cliente solicitante es obligatorio");
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("El límite debe estar entre 1 y 100");
        }
        if (cursor != null && cursor.isBlank()) {
            throw new IllegalArgumentException("El cursor no puede estar vacío");
        }
    }
}
