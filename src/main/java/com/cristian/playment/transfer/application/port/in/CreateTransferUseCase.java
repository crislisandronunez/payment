package com.cristian.playment.transfer.application.port.in;

import com.cristian.playment.transfer.application.command.CreateTransferCommand;
import com.cristian.playment.transfer.application.result.CreateTransferResult;

/** Contrato de entrada para crear una transferencia. */
public interface CreateTransferUseCase {

    CreateTransferResult create(CreateTransferCommand createTransferCommand);
}
