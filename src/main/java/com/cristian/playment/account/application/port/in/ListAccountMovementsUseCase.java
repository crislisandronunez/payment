package com.cristian.playment.account.application.port.in;

import com.cristian.playment.account.application.query.ListAccountMovementsQuery;
import com.cristian.playment.account.application.result.AccountMovementsResult;

/** Contrato de entrada para consultar los movimientos de una cuenta propia. */
public interface ListAccountMovementsUseCase {

    AccountMovementsResult list(ListAccountMovementsQuery query);
}
