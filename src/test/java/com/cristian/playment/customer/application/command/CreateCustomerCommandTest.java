package com.cristian.playment.customer.application.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Comprueba las validaciones de los datos para crear un cliente. */
class CreateCustomerCommandTest {

    @Test
    void trimsAndNormalizesCustomerNames() {
        CreateCustomerCommand command = new CreateCustomerCommand(" Ana ", " PÉREZ ", 12_345_678);

        assertEquals("ana", command.name());
        assertEquals("pérez", command.firtsName());
    }

    @Test
    void rejectsBlankNamesAndInvalidDni() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreateCustomerCommand(" ", "Pérez", 12_345_678));
        assertThrows(IllegalArgumentException.class,
                () -> new CreateCustomerCommand("Ana", " ", 12_345_678));
        assertThrows(IllegalArgumentException.class,
                () -> new CreateCustomerCommand("Ana", "Pérez", 999_999));
        assertThrows(IllegalArgumentException.class,
                () -> new CreateCustomerCommand("Ana", "Pérez", 100_000_000));
    }
}
