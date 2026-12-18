package com.cristian.playment.ledger.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Comprueba las validaciones del importe monetario del ledger. */
class MoneyLedgerTest {

    @Test
    void normalizesAmountAndRetainsItsCurrency() {
        MoneyLedger money = new MoneyLedger(new BigDecimal("12.5"), Currency.ARS);

        assertEquals(new BigDecimal("12.50"), money.amount());
        assertEquals(Currency.ARS, money.currency());
    }

    @Test
    void rejectsNonPositiveAmountsAndAmountsWithMoreThanTwoDecimals() {
        assertThrows(IllegalArgumentException.class,
                () -> new MoneyLedger(new BigDecimal("0.00"), Currency.ARS));
        assertThrows(IllegalArgumentException.class,
                () -> new MoneyLedger(new BigDecimal("-1.00"), Currency.ARS));
        assertThrows(IllegalArgumentException.class,
                () -> new MoneyLedger(new BigDecimal("1.001"), Currency.ARS));
    }
}
