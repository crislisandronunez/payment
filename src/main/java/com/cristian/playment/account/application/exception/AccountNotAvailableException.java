package com.cristian.playment.account.application.exception;

/** Indica que la cuenta no existe o no está disponible para el solicitante. */
public class AccountNotAvailableException extends RuntimeException {

    public AccountNotAvailableException() {
        super("La cuenta no está disponible");
    }
}
