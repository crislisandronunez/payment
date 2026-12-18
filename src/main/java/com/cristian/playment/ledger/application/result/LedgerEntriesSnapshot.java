package com.cristian.playment.ledger.application.result;

import com.cristian.playment.ledger.domain.LedgerEntry;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Movimientos de una cuenta leídos junto con el instante de su snapshot. */
public record LedgerEntriesSnapshot(List<LedgerEntry> entries, Instant asOf) {

    public LedgerEntriesSnapshot {
        entries = List.copyOf(Objects.requireNonNull(entries, "Los movimientos son obligatorios"));
        Objects.requireNonNull(asOf, "El instante del snapshot es obligatorio");
    }
}
