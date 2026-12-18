package com.cristian.playment.ledger.application.result;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Página de movimientos del ledger y cursor para continuar la consulta. */
public record LedgerMovementsResult(
        List<LedgerMovementResult> items,
        Optional<String> nextCursor
) {
    public LedgerMovementsResult {
        items = List.copyOf(Objects.requireNonNull(items, "Los movimientos son obligatorios"));
        Objects.requireNonNull(nextCursor, "El cursor siguiente es obligatorio");
    }
}
