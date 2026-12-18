package com.cristian.playment.ledger.application.port.in;

import com.cristian.playment.ledger.application.query.CalculateAccountBalanceQuery;
import com.cristian.playment.ledger.application.result.AccountBalanceResult;

/** Contrato de entrada para calcular el saldo de una cuenta desde el ledger. */

public interface CalculateAccountBalanceUseCase {

    AccountBalanceResult calculate(CalculateAccountBalanceQuery query);
}
