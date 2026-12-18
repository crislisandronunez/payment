package com.cristian.playment.transfer.application.port.out;

import com.cristian.playment.transfer.application.result.AccountBalanceResult;

import java.util.UUID;

/** Puerto para consultar el saldo calculado de una cuenta. */
public interface AccountBalanceLookup {

    AccountBalanceResult findBalanceByAccountId(UUID accountId);
}
