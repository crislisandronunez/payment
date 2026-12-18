package com.cristian.playment.account.application.command;

import com.cristian.playment.account.domain.Currency;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Comprueba las validaciones de los datos para crear una cuenta. */
class CreateAccountCommandTest {

    @Test
    void rejectsDniOutsideSupportedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreateAccountCommand(999_999, Currency.ARS));
        assertThrows(IllegalArgumentException.class,
                () -> new CreateAccountCommand(100_000_000, Currency.ARS));
    }

    @Test
    void rejectsUnsupportedOrMissingCurrency() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreateAccountCommand(12_345_678, null));
    }
}
