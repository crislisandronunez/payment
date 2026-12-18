package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.exception.AccountNotAvailableException;
import com.cristian.playment.account.application.port.in.ListAccountMovementsUseCase;
import com.cristian.playment.account.application.port.out.AccountMovementHistory;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.query.ListAccountMovementsQuery;
import com.cristian.playment.account.application.result.AccountMovementsResult;
import com.cristian.playment.account.domain.Account;

import java.util.Objects;

/** Valida la titularidad y coordina la consulta paginada del historial. */
public class ListAccountMovements implements ListAccountMovementsUseCase {

    private final AccountPersistence accountPersistence;
    private final AccountMovementHistory movementHistory;

    public ListAccountMovements(
            AccountPersistence accountPersistence,
            AccountMovementHistory movementHistory
    ) {
        this.accountPersistence = Objects.requireNonNull(accountPersistence);
        this.movementHistory = Objects.requireNonNull(movementHistory);
    }

    @Override
    public AccountMovementsResult list(ListAccountMovementsQuery query) {
        Objects.requireNonNull(query, "La consulta de movimientos es obligatoria");

        Account account = accountPersistence.findByAccountId(query.accountId())
                .orElseThrow(AccountNotAvailableException::new);

        if (!account.isOwnedBy(query.requestingCustomerId())) {
            throw new AccountNotAvailableException();
        }

        AccountMovementsResult movements =
                Objects.requireNonNull(movementHistory.findPageByAccountId(
                account.getId(),
                query.limit(),
                query.cursor()
        ), "El puerto de historial no puede devolver una página nula");

        if (movements.items().stream().anyMatch(movement ->
                !movement.accountId().equals(account.getId())
                        || movement.currency() != account.getCurrency())) {

            throw new IllegalStateException("El historial contiene movimientos incompatibles con la cuenta");
        }

        return movements;
    }
}
