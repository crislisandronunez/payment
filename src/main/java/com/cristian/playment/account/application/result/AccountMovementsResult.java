package com.cristian.playment.account.application.result;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Página de movimientos de una cuenta y cursor para continuar la consulta. */
public record AccountMovementsResult(
        List<AccountMovementResult> items,
        Optional<String> nextCursor
) {
    public AccountMovementsResult {
        items = List.copyOf(Objects.requireNonNull(items, "Los movimientos son obligatorios"));
        Objects.requireNonNull(nextCursor, "El cursor siguiente es obligatorio");
    }
}
