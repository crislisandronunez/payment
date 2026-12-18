package com.cristian.playment.ledger.application.port.in;

import com.cristian.playment.ledger.application.command.TransferLedgerEntriesCommand;
import com.cristian.playment.ledger.application.result.TransferLedgerEntriesResult;

/** Contrato de entrada para registrar los dos movimientos de una transferencia. */
public interface TransferLedgerEntriesUseCase {

    TransferLedgerEntriesResult record(TransferLedgerEntriesCommand command);
}
