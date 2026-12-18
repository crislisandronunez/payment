package com.cristian.playment.transfer.application.command;

import com.cristian.playment.transfer.domain.Currency;
import com.cristian.playment.transfer.domain.MoneyTransfer;

import java.util.Objects;
import java.util.UUID;

/** Datos para solicitar una transferencia entre cuentas. */
public record CreateTransferCommand(
        UUID requestingCustomerId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        MoneyTransfer moneyTransfer
) {
    public CreateTransferCommand {
        Objects.requireNonNull(requestingCustomerId, "El cliente solicitante es obligatorio");
        Objects.requireNonNull(sourceAccountId, "La cuenta de origen es obligatoria");
        Objects.requireNonNull(destinationAccountId, "La cuenta de destino es obligatoria");
        Objects.requireNonNull(moneyTransfer, "El importe de la transferencia es obligatorio");
        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("El origen y el destino deben ser cuentas distintas");
        }
        if (moneyTransfer.currency() != Currency.ARS) {
            throw new IllegalArgumentException("La moneda no está habilitada");
        }
    }
}
