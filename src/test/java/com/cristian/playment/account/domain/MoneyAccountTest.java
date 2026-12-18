package com.cristian.playment.account.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Comprueba las reglas monetarias del saldo de una cuenta. */
class MoneyAccountTest {

    @Test
    void normalizesAmountAndKeepsCurrencyWhenAddingAndSubtracting() {
        MoneyAccount balance = new MoneyAccount(new BigDecimal("12.5"), Currency.ARS);

        assertEquals(new BigDecimal("12.50"), balance.amount());
        assertEquals(
                new BigDecimal("15.00"),
                balance.add(new MoneyAccount(new BigDecimal("2.50"), Currency.ARS)).amount()
        );
        assertEquals(
                new BigDecimal("10.00"),
                balance.subtract(new MoneyAccount(new BigDecimal("2.50"), Currency.ARS)).amount()
        );
    }

    @Test
    void rejectsNegativeBalancesAndAmountsWithMoreThanTwoDecimals() {
        assertThrows(IllegalArgumentException.class,
                () -> new MoneyAccount(new BigDecimal("-0.01"), Currency.ARS));
        assertThrows(IllegalArgumentException.class,
                () -> new MoneyAccount(new BigDecimal("1.001"), Currency.ARS));
    }

    @Test
    void rejectsSubtractingMoreThanTheBalance() {
        MoneyAccount balance = new MoneyAccount(new BigDecimal("1.00"), Currency.ARS);
        MoneyAccount debit = new MoneyAccount(new BigDecimal("2.00"), Currency.ARS);

        assertFalse(balance.hasEnough(debit));
        assertThrows(IllegalStateException.class, () -> balance.subtract(debit));
    }

    @Test
    void reportsWhenBalanceCoversDebit() {
        MoneyAccount balance = new MoneyAccount(new BigDecimal("2.00"), Currency.ARS);
        MoneyAccount debit = new MoneyAccount(new BigDecimal("2.00"), Currency.ARS);

        assertTrue(balance.hasEnough(debit));
    }

    @Test
    void rejectsZeroAsAnOperationAmount() {
        MoneyAccount balance = new MoneyAccount(new BigDecimal("2.00"), Currency.ARS);

        assertThrows(IllegalArgumentException.class,
                () -> balance.add(new MoneyAccount(new BigDecimal("0.00"), Currency.ARS)));
        assertThrows(IllegalArgumentException.class,
                () -> balance.hasEnough(new MoneyAccount(new BigDecimal("0.00"), Currency.ARS)));
    }
}
