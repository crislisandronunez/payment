package com.cristian.playment.transfer.application.exception;

/** Indica que la transferencia no existe o no está disponible para el solicitante. */
public class TransferNotAvailableException extends RuntimeException {

    public TransferNotAvailableException() {
        super("La transferencia no está disponible");
    }
}
