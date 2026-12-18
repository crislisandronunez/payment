package com.cristian.playment.transfer.application.port.in;

import com.cristian.playment.transfer.application.command.CheckTransferIdCommand;
import com.cristian.playment.transfer.application.result.CheckTransferIdResult;

/** Contrato de entrada para consultar una transferencia disponible al solicitante. */
public interface CheckTransferIdUseCase {

    CheckTransferIdResult checkTransfer(CheckTransferIdCommand checkTransferIdCommand);
}
