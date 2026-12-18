package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.exception.AccountNotAvailableException;
import com.cristian.playment.account.application.port.out.AccountMovementHistory;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.query.ListAccountMovementsQuery;
import com.cristian.playment.account.application.result.AccountMovementResult;
import com.cristian.playment.account.application.result.AccountMovementsResult;
import com.cristian.playment.account.application.result.MovementDirection;
import com.cristian.playment.account.domain.Account;
import com.cristian.playment.account.domain.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba el acceso y la coordinación del historial paginado de una cuenta. */
class ListAccountMovementsTest {

    private final AccountPersistence accountPersistence = mock(AccountPersistence.class);
    private final AccountMovementHistory movementHistory = mock(AccountMovementHistory.class);
    private final ListAccountMovements listAccountMovements =
            new ListAccountMovements(accountPersistence, movementHistory);

    private final UUID customerId = UUID.randomUUID();
    private final Account account = Account.create(customerId, Currency.ARS);

    @BeforeEach
    void setUp() {
        when(accountPersistence.findByAccountId(account.getId())).thenReturn(Optional.of(account));
    }

    @Test
    void returnsMovementsAndCursorForAccountOwner() {
        AccountMovementResult movement = movement(account.getId());
        AccountMovementsResult expected = new AccountMovementsResult(
                List.of(movement),
                Optional.of("opaque-next-cursor")
        );
        when(movementHistory.findPageByAccountId(account.getId(), 20, "opaque-cursor"))
                .thenReturn(expected);

        AccountMovementsResult result = listAccountMovements.list(
                new ListAccountMovementsQuery(account.getId(), customerId, 20, "opaque-cursor")
        );

        assertEquals(expected, result);
        verify(movementHistory).findPageByAccountId(account.getId(), 20, "opaque-cursor");
    }

    @Test
    void requestsFirstPageWithNullCursor() {
        when(movementHistory.findPageByAccountId(account.getId(), 50, null))
                .thenReturn(new AccountMovementsResult(List.of(), Optional.empty()));

        AccountMovementsResult result = listAccountMovements.list(
                new ListAccountMovementsQuery(account.getId(), customerId, 50, null)
        );

        assertEquals(List.of(), result.items());
        verify(movementHistory).findPageByAccountId(account.getId(), 50, null);
    }

    @Test
    void rejectsRequestWhenAccountDoesNotExist() {
        when(accountPersistence.findByAccountId(account.getId())).thenReturn(Optional.empty());

        assertThrows(AccountNotAvailableException.class, () ->
                listAccountMovements.list(new ListAccountMovementsQuery(account.getId(), customerId, 50, null))
        );

        verify(movementHistory, never()).findPageByAccountId(account.getId(), 50, null);
    }

    @Test
    void rejectsRequestWhenRequesterDoesNotOwnAccount() {
        assertThrows(AccountNotAvailableException.class, () ->
                listAccountMovements.list(
                        new ListAccountMovementsQuery(account.getId(), UUID.randomUUID(), 50, null)
                )
        );

        verify(movementHistory, never()).findPageByAccountId(account.getId(), 50, null);
    }

    @Test
    void rejectsMovementForAnotherAccount() {
        when(movementHistory.findPageByAccountId(account.getId(), 50, null))
                .thenReturn(new AccountMovementsResult(
                        List.of(movement(UUID.randomUUID())),
                        Optional.empty()
                ));

        assertThrows(IllegalStateException.class, () ->
                listAccountMovements.list(new ListAccountMovementsQuery(account.getId(), customerId, 50, null))
        );
    }

    @Test
    void queryRejectsLimitsOutsideSupportedRange() {
        assertThrows(IllegalArgumentException.class, () ->
                new ListAccountMovementsQuery(account.getId(), customerId, 0, null)
        );
        assertThrows(IllegalArgumentException.class, () ->
                new ListAccountMovementsQuery(account.getId(), customerId, 101, null)
        );
    }

    @Test
    void queryRejectsBlankCursor() {
        assertThrows(IllegalArgumentException.class, () ->
                new ListAccountMovementsQuery(account.getId(), customerId, 50, " ")
        );
    }

    private AccountMovementResult movement(UUID accountId) {
        return new AccountMovementResult(
                UUID.randomUUID(),
                UUID.randomUUID(),
                accountId,
                MovementDirection.CREDIT,
                new BigDecimal("12.50"),
                Currency.ARS,
                Instant.parse("2026-01-01T10:00:00Z")
        );
    }
}
