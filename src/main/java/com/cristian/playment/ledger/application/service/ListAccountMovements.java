package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.port.in.ListAccountMovementsUseCase;
import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.application.query.ListAccountMovementsQuery;
import com.cristian.playment.ledger.application.result.LedgerMovementResult;
import com.cristian.playment.ledger.application.result.LedgerMovementsResult;
import com.cristian.playment.ledger.domain.LedgerEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Obtiene una página de movimientos del ledger mediante el puerto de persistencia. */
public class ListAccountMovements implements ListAccountMovementsUseCase {

    private final LedgerPersistence persistence;

    public ListAccountMovements(LedgerPersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    @Override
    public LedgerMovementsResult list(ListAccountMovementsQuery query) {
        Objects.requireNonNull(query, "La consulta de movimientos es obligatoria");

        var page = Objects.requireNonNull(
                persistence.findPageByAccountId(query.accountId(), query.limit(), query.cursor()),
                "La persistencia no puede devolver una página nula"
        );
        if (page.entries().size() > query.limit()) {
            throw new IllegalStateException("La persistencia devolvió más movimientos que el límite solicitado");
        }
        List<LedgerMovementResult> items = new ArrayList<>(page.entries().size());
        for (LedgerEntry entry : page.entries()) {
            Objects.requireNonNull(entry, "La persistencia devolvió un movimiento nulo");
            if (!entry.getAccountId().equals(query.accountId())) {
                throw new IllegalStateException("El ledger devolvió un movimiento de otra cuenta");
            }
            items.add(new LedgerMovementResult(
                    entry.getId(),
                    entry.getTransferId(),
                    entry.getAccountId(),
                    entry.getType(),
                    entry.getMoney(),
                    entry.getCreatedAt()
            ));
        }

        return new LedgerMovementsResult(items, page.nextCursor());
    }
}
