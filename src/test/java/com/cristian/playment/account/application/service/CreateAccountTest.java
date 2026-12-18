package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.command.CreateAccountCommand;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.port.out.CustomerLookup;
import com.cristian.playment.account.domain.Account;
import com.cristian.playment.account.domain.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba la coordinación del caso de uso de creación de cuenta. */
class CreateAccountTest {

    private final UUID customerId = UUID.randomUUID();
    private final AccountPersistence persistence = mock(AccountPersistence.class);
    private final CustomerLookup customerLookup = mock(CustomerLookup.class);
    private final CreateAccount createAccount = new CreateAccount(persistence, customerLookup);

    @BeforeEach
    void setUp() {
        when(customerLookup.findCustomerIdByDni(12_345_678)).thenReturn(Optional.of(customerId));
        when(persistence.findByCustomerId(customerId)).thenReturn(Optional.empty());
        when(persistence.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsAccountUsingCustomerIdFromItsLookupPort() {
        Account account = createAccount.create(new CreateAccountCommand(12_345_678, Currency.ARS));

        assertEquals(customerId, account.getCustomerId());
        assertEquals(Currency.ARS, account.getCurrency());
        verify(persistence).save(account);
    }

    @Test
    void rejectsCreationWhenCustomerDoesNotExist() {
        when(customerLookup.findCustomerIdByDni(12_345_678)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> createAccount.create(new CreateAccountCommand(12_345_678, Currency.ARS)));

        verify(persistence, never()).findByCustomerId(any());
        verify(persistence, never()).save(any());
    }

    @Test
    void rejectsCreationWhenCustomerAlreadyHasAnAccount() {
        when(persistence.findByCustomerId(customerId))
                .thenReturn(Optional.of(Account.create(customerId, Currency.ARS)));

        assertThrows(IllegalStateException.class,
                () -> createAccount.create(new CreateAccountCommand(12_345_678, Currency.ARS)));

        verify(persistence, never()).save(any());
    }
}
