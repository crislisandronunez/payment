package com.cristian.playment.transfer.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Comprueba las invariantes del dominio de transferencia. */
class TransferTest {

    @Test
    void createNormalizesAmountToTwoDecimals() {
        Transfer transfer = Transfer.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyTransfer(new BigDecimal("12.5"), Currency.ARS)
        );

        assertEquals(new BigDecimal("12.50"), transfer.getMoney().amount());
    }

    @Test
    void createRejectsZeroOrNegativeAmount() {
        UUID sourceAccountId = UUID.randomUUID();
        UUID destinationAccountId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                sourceAccountId, destinationAccountId, new MoneyTransfer(new BigDecimal("0.00"), Currency.ARS)
        ));
        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                sourceAccountId, destinationAccountId, new MoneyTransfer(new BigDecimal("-1.00"), Currency.ARS)
        ));
    }

    @Test
    void createRejectsSameSourceAndDestinationAccount() {
        UUID accountId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                accountId, accountId, new MoneyTransfer(new BigDecimal("1.00"), Currency.ARS)
        ));
    }

    @Test
    void createRejectsAmountWithMoreThanTwoDecimals() {
        assertThrows(IllegalArgumentException.class, () -> Transfer.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new MoneyTransfer(new BigDecimal("1.001"), Currency.ARS)
        ));
    }
}
