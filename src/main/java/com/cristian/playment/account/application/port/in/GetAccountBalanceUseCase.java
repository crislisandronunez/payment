package com.cristian.playment.account.application.port.in;

import com.cristian.playment.account.application.query.GetAccountBalanceQuery;
import com.cristian.playment.account.application.result.AccountBalanceResult;

/** Contrato de entrada para consultar el saldo de una cuenta propia. */
public interface GetAccountBalanceUseCase {

    AccountBalanceResult get(GetAccountBalanceQuery query);
}
