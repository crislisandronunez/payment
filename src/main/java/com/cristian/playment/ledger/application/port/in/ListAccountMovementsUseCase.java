package com.cristian.playment.ledger.application.port.in;

import com.cristian.playment.ledger.application.query.ListAccountMovementsQuery;
import com.cristian.playment.ledger.application.result.LedgerMovementsResult;

/** Contrato de entrada para consultar una página de movimientos del ledger. */
public interface ListAccountMovementsUseCase {

    LedgerMovementsResult list(ListAccountMovementsQuery query);
}
