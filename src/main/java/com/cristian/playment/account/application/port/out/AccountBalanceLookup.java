package com.cristian.playment.account.application.port.out;

import com.cristian.playment.account.application.result.AccountBalanceResult;

import java.util.UUID;

/** Puerto para obtener el saldo calculado de una cuenta. */
public interface AccountBalanceLookup {

    AccountBalanceResult findBalanceByAccountId(UUID accountId);
}
