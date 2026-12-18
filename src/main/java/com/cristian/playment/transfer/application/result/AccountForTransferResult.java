package com.cristian.playment.transfer.application.result;

import com.cristian.playment.transfer.domain.Currency;

import java.util.Objects;
import java.util.UUID;

/** Datos de titularidad, moneda y estado de una cuenta consultada por Transfer. */
public record AccountForTransferResult(
        UUID accountId,
        UUID ownerCustomerId,
        Currency currency,
        boolean active
) {
    public AccountForTransferResult {
        Objects.requireNonNull(accountId, "El id de la cuenta es obligatorio");
        Objects.requireNonNull(ownerCustomerId, "El titular de la cuenta es obligatorio");
        Objects.requireNonNull(currency, "La moneda de la cuenta es obligatoria");
    }
}
