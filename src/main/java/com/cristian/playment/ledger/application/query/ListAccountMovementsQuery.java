package com.cristian.playment.ledger.application.query;

import java.util.Objects;
import java.util.UUID;

/** Identifica la cuenta y la página de movimientos que se debe consultar. */
public record ListAccountMovementsQuery(UUID accountId, int limit, String cursor) {

    public ListAccountMovementsQuery {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("El límite debe estar entre 1 y 100");
        }
        if (cursor != null && cursor.isBlank()) {
            throw new IllegalArgumentException("El cursor no puede estar vacío");
        }
    }
}
