package com.cristian.playment.customer.application.command;

import java.util.Locale;
import java.util.Objects;

/** Datos necesarios para solicitar la creación de un cliente. */
public record CreateCustomerCommand(
        String name,
        String firtsName,
        int dni
) {
    public CreateCustomerCommand {
        Objects.requireNonNull(name, "El nombre es obligatorio");
        Objects.requireNonNull(firtsName, "El apellido es obligatorio");

        if (name.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (firtsName.isBlank()) {
            throw new IllegalArgumentException("El apellido no puede estar vacío");
        }
        if (dni < 1_000_000 || dni > 99_999_999) {
            throw new IllegalArgumentException("Ingrese un DNI válido");
        }

        name = name.trim().toLowerCase(Locale.ROOT);
        firtsName = firtsName.trim().toLowerCase(Locale.ROOT);
    }
}
