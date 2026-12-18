package com.cristian.playment.ledger.application.service;

import com.cristian.playment.ledger.application.command.TransferLedgerEntriesCommand;
import com.cristian.playment.ledger.application.port.in.TransferLedgerEntriesUseCase;
import com.cristian.playment.ledger.application.port.out.LedgerPersistence;
import com.cristian.playment.ledger.application.result.TransferLedgerEntriesResult;
import com.cristian.playment.ledger.domain.LedgerEntry;

import java.util.Objects;

/** Crea y registra el débito y el crédito vinculados a una transferencia. */
public class RecordTransferLedgerEntries implements TransferLedgerEntriesUseCase {

    private final LedgerPersistence persistence;

    public RecordTransferLedgerEntries(LedgerPersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    @Override
    public TransferLedgerEntriesResult record(TransferLedgerEntriesCommand command) {
        Objects.requireNonNull(command, "El comando de registro contable es obligatorio");

        LedgerEntry debit = LedgerEntry.debit(
                command.transferId(),
                command.sourceAccountId(),
                command.money()
        );
        LedgerEntry credit = LedgerEntry.credit(
                command.transferId(),
                command.destinationAccountId(),
                command.money()
        );

        persistence.savePair(debit, credit);

        return new TransferLedgerEntriesResult(
                command.transferId(),
                debit.getId(),
                credit.getId(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.money()
        );
    }
}
