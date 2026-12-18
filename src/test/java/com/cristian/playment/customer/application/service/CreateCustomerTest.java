package com.cristian.playment.customer.application.service;

import com.cristian.playment.customer.application.command.CreateCustomerCommand;
import com.cristian.playment.customer.application.port.out.CustomerPersistence;
import com.cristian.playment.customer.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba la coordinación del caso de uso de creación de cliente. */
class CreateCustomerTest {

    @Test
    void createsAndPersistsCustomerWhenDniIsAvailable() {
        CustomerPersistence persistence = mock(CustomerPersistence.class);
        when(persistence.findByDni(12_345_678)).thenReturn(Optional.empty());
        when(persistence.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer customer = new CreateCustomer(persistence).create(
                new CreateCustomerCommand(" Ana ", " Pérez ", 12_345_678)
        );

        assertEquals("ana", customer.getName());
        assertEquals("pérez", customer.getFirtName());
        assertEquals(12_345_678, customer.getDni());
        verify(persistence).save(customer);
    }

    @Test
    void rejectsDuplicateDniWithoutSavingAnotherCustomer() {
        CustomerPersistence persistence = mock(CustomerPersistence.class);
        when(persistence.findByDni(12_345_678))
                .thenReturn(Optional.of(Customer.create("ana", "perez", 12_345_678)));

        assertThrows(IllegalStateException.class, () ->
                new CreateCustomer(persistence).create(
                        new CreateCustomerCommand("Ana", "Pérez", 12_345_678)
                )
        );

        verify(persistence, never()).save(any());
    }
}
