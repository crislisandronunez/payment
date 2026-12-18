package com.cristian.playment.account.application.port.out;

import com.cristian.playment.account.application.result.AccountMovementsResult;

import java.util.UUID;

/** Puerto para obtener movimientos de una cuenta ordenados por fecha e id descendentes. */
public interface AccountMovementHistory {

    AccountMovementsResult findPageByAccountId(UUID accountId, int limit, String cursor);
}
