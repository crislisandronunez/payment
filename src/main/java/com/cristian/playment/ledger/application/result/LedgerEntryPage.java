package com.cristian.playment.ledger.application.result;

import com.cristian.playment.ledger.domain.LedgerEntry;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Página de movimientos del ledger con cursor opcional para continuar. */
public record LedgerEntryPage(List<LedgerEntry> entries, Optional<String> nextCursor) {

    public LedgerEntryPage {
        entries = List.copyOf(Objects.requireNonNull(entries, "Los movimientos son obligatorios"));
        Objects.requireNonNull(nextCursor, "El cursor siguiente es obligatorio");
    }
}
