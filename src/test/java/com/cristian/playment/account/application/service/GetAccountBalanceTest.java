package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.exception.AccountNotAvailableException;
import com.cristian.playment.account.application.port.out.AccountBalanceLookup;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.query.GetAccountBalanceQuery;
import com.cristian.playment.account.application.result.AccountBalanceResult;
import com.cristian.playment.account.domain.Account;
import com.cristian.playment.account.domain.Currency;
import com.cristian.playment.account.domain.MoneyAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba la autorización y coordinación de la consulta de saldo. */
class GetAccountBalanceTest {

    private final AccountPersistence accountPersistence = mock(AccountPersistence.class);
    private final AccountBalanceLookup balanceLookup = mock(AccountBalanceLookup.class);
    private final GetAccountBalance getAccountBalance =
            new GetAccountBalance(accountPersistence, balanceLookup);

    private final UUID customerId = UUID.randomUUID();
    private final Account account = Account.create(customerId, Currency.ARS);

    @BeforeEach
    void setUp() {
        when(accountPersistence.findByAccountId(account.getId())).thenReturn(Optional.of(account));
    }

    @Test
    void returnsBalanceAndSnapshotTimeForAccountOwner() {
        Instant asOf = Instant.parse("2026-01-01T10:00:00Z");
        AccountBalanceResult expected = new AccountBalanceResult(
                account.getId(),
                new MoneyAccount(new BigDecimal("25.50"), Currency.ARS),
                asOf
        );
        when(balanceLookup.findBalanceByAccountId(account.getId())).thenReturn(expected);

        AccountBalanceResult result = getAccountBalance.get(
                new GetAccountBalanceQuery(account.getId(), customerId)
        );

        assertEquals(expected, result);
        assertEquals(asOf, result.asOf());
        verify(balanceLookup).findBalanceByAccountId(account.getId());
    }

    @Test
    void returnsZeroBalanceWhenLedgerHasNoMovements() {
        AccountBalanceResult zeroBalance = new AccountBalanceResult(
                account.getId(),
                MoneyAccount.ZERO,
                Instant.parse("2026-01-01T10:00:00Z")
        );
        when(balanceLookup.findBalanceByAccountId(account.getId())).thenReturn(zeroBalance);

        AccountBalanceResult result = getAccountBalance.get(
                new GetAccountBalanceQuery(account.getId(), customerId)
        );

        assertEquals(new BigDecimal("0.00"), result.balance().amount());
    }

    @Test
    void rejectsRequestWhenAccountDoesNotExist() {
        when(accountPersistence.findByAccountId(account.getId())).thenReturn(Optional.empty());

        assertThrows(AccountNotAvailableException.class, () ->
                getAccountBalance.get(new GetAccountBalanceQuery(account.getId(), customerId))
        );

        verify(balanceLookup, never()).findBalanceByAccountId(account.getId());
    }

    @Test
    void rejectsRequestWhenRequesterDoesNotOwnAccount() {
        assertThrows(AccountNotAvailableException.class, () ->
                getAccountBalance.get(new GetAccountBalanceQuery(account.getId(), UUID.randomUUID()))
        );

        verify(balanceLookup, never()).findBalanceByAccountId(account.getId());
    }

    @Test
    void rejectsBalanceResultForAnotherAccount() {
        when(balanceLookup.findBalanceByAccountId(account.getId())).thenReturn(
                new AccountBalanceResult(
                        UUID.randomUUID(),
                        new MoneyAccount(new BigDecimal("25.50"), Currency.ARS),
                        Instant.now()
                )
        );

        assertThrows(IllegalStateException.class, () ->
                getAccountBalance.get(new GetAccountBalanceQuery(account.getId(), customerId))
        );
    }
}
