package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.port.in.CalculateAccountBalanceUseCase;
import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.application.query.CalculateAccountBalanceQuery;
import com.cristian.playment.ledger.application.result.AccountBalanceResult;
import com.cristian.playment.ledger.application.result.LedgerEntriesSnapshot;
import com.cristian.playment.ledger.domain.Currency;
import com.cristian.playment.ledger.domain.LedgerEntry;
import com.cristian.playment.ledger.domain.LedgerType;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/** Calcula el saldo sumando créditos y restando débitos del ledger. */
public class CalculateAccountBalance implements CalculateAccountBalanceUseCase {

    private final LedgerPersistence persistence;

    public CalculateAccountBalance(LedgerPersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    @Override
    public AccountBalanceResult calculate(CalculateAccountBalanceQuery query) {
        Objects.requireNonNull(query, "La consulta de saldo es obligatoria");
        LedgerEntriesSnapshot snapshot = Objects.requireNonNull(
                persistence.findSnapshotByAccountId(query.accountId()),
                "La persistencia no puede devolver una lectura nula"
        );

        BigDecimal balance = BigDecimal.ZERO;
        for (LedgerEntry entry : snapshot.entries()) {
            validateEntry(entry, query.accountId(), query.currency());
            if (entry.getType() == LedgerType.CREDIT) {
                balance = balance.add(entry.getMoney().amount());
            } else {
                balance = balance.subtract(entry.getMoney().amount());
            }
        }

        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("El ledger contiene movimientos que producen un saldo negativo");
        }

        return new AccountBalanceResult(balance, query.currency(), snapshot.asOf());
    }

    private static void validateEntry(LedgerEntry entry, UUID accountId,
                                      Currency currency) {
        Objects.requireNonNull(entry, "La persistencia devolvió un movimiento nulo");
        if (!entry.getAccountId().equals(accountId)) {
            throw new IllegalStateException("El ledger devolvió un movimiento de otra cuenta");
        }
        if (entry.getMoney().currency() != currency) {
            throw new IllegalStateException("El ledger contiene movimientos en monedas distintas");
        }
    }
}
