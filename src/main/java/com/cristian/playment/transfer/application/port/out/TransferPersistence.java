package com.cristian.playment.transfer.application.port.out;

import com.cristian.playment.transfer.domain.Transfer;

import java.util.Optional;
import java.util.UUID;

/** Puerto para guardar una transferencia junto con sus movimientos contables. */
public interface TransferPersistence {

    void saveCompletedTransfer(Transfer transfer);

    Optional<Transfer> findById(UUID transferId);
}
