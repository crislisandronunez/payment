package com.cristian.playment.account.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Comprueba titularidad y tipo de las cuentas del dominio. */
class AccountTest {

    @Test
    void createsCustomerAccountOwnedByItsCustomer() {
        UUID customerId = UUID.randomUUID();

        Account account = Account.create(customerId, Currency.ARS);

        assertTrue(account.isOwnedBy(customerId));
        assertFalse(account.isOwnedBy(UUID.randomUUID()));
        assertFalse(account.isFundingSource());
        assertEquals(AccountType.CUSTOMER, account.getType());
        assertEquals(AccountState.ACTIVE, account.getState());
    }

    @Test
    void createsFundingSourceWithoutCustomerOwner() {
        Account account = Account.createSimulatedFundingSource(Currency.ARS);

        assertTrue(account.isFundingSource());
        assertNull(account.getCustomerId());
        assertFalse(account.isOwnedBy(UUID.randomUUID()));
    }

    @Test
    void rejectsInvalidCustomerOwnershipWhenReconstituting() {
        assertThrows(IllegalArgumentException.class, () -> Account.reconstitute(
                UUID.randomUUID(),
                null,
                AccountType.CUSTOMER,
                Currency.ARS,
                AccountState.ACTIVE,
                Instant.now(),
                Instant.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> Account.reconstitute(
                UUID.randomUUID(),
                UUID.randomUUID(),
                AccountType.SIMULATED_FUNDING_SOURCE,
                Currency.ARS,
                AccountState.ACTIVE,
                Instant.now(),
                Instant.now()
        ));
    }

    @Test
    void suspensionAndBlockingChangeTheAccountState() {
        Account account = Account.create(UUID.randomUUID(), Currency.ARS);

        account.suspend();
        assertEquals(AccountState.SUSPENDED, account.getState());

        account.block();
        assertEquals(AccountState.BLOCKED, account.getState());
    }
}
