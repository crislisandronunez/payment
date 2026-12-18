package com.cristian.playment.transfer.application.command;

import java.util.Objects;
import java.util.UUID;

/** Datos para consultar una transferencia desde la identidad solicitante. */
public record CheckTransferIdCommand(UUID transferId, UUID requestingCustomerId) {
    public CheckTransferIdCommand {
        Objects.requireNonNull(transferId, "El identificador es obligatorio");
        Objects.requireNonNull(requestingCustomerId, "El cliente solicitante es obligatorio");
    }
}
