package com.cristian.playment.account.application.command;

import com.cristian.playment.account.domain.Currency;

/** Datos necesarios para solicitar la creación de una cuenta. */
public record CreateAccountCommand (
        int dni,
        Currency currency
){ public CreateAccountCommand{
    if (dni < 1_000_000 || dni > 99_999_999) {
        throw new IllegalArgumentException("Ingrese un DNI válido");
    }
    if (currency != Currency.ARS){
        throw new IllegalArgumentException("Moneda invalida");
    }
}
}
