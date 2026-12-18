package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.exception.AccountNotAvailableException;
import com.cristian.playment.account.application.port.in.GetAccountBalanceUseCase;
import com.cristian.playment.account.application.port.out.AccountBalanceLookup;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.query.GetAccountBalanceQuery;
import com.cristian.playment.account.application.result.AccountBalanceResult;
import com.cristian.playment.account.domain.Account;

import java.util.Objects;

/** Valida la titularidad y coordina la consulta del saldo calculado. */
public class GetAccountBalance implements GetAccountBalanceUseCase {

    private final AccountPersistence accountPersistence;
    private final AccountBalanceLookup balanceLookup;

    public GetAccountBalance(
            AccountPersistence accountPersistence,
            AccountBalanceLookup balanceLookup
    ) {
        this.accountPersistence = Objects.requireNonNull(accountPersistence);
        this.balanceLookup = Objects.requireNonNull(balanceLookup);
    }

    @Override
    public AccountBalanceResult get(GetAccountBalanceQuery query) {
        Objects.requireNonNull(query, "La consulta de saldo es obligatoria");

        Account account = accountPersistence.findByAccountId(query.accountId())
                .orElseThrow(AccountNotAvailableException::new);

        if (!account.isOwnedBy(query.requestingCustomerId())) {
            throw new AccountNotAvailableException();
        }

        AccountBalanceResult balance = Objects.requireNonNull(
                balanceLookup.findBalanceByAccountId(account.getId()),
                "El puerto de saldo no puede devolver un resultado nulo"
        );
        if (!balance.accountId().equals(account.getId())
                || balance.balance().currency() != account.getCurrency()) {
            throw new IllegalStateException("El saldo devuelto no corresponde a la cuenta consultada");
        }

        return balance;
    }
}
