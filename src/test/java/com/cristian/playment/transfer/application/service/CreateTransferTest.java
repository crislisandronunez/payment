package com.cristian.playment.transfer.application.service;

import com.cristian.playment.transfer.application.command.CreateTransferCommand;
import com.cristian.playment.transfer.application.port.out.AccountBalanceLookup;
import com.cristian.playment.transfer.application.port.out.AccountLookup;
import com.cristian.playment.transfer.application.port.out.TransferPersistence;
import com.cristian.playment.transfer.application.result.AccountBalanceResult;
import com.cristian.playment.transfer.application.result.AccountForTransferResult;
import com.cristian.playment.transfer.domain.Currency;
import com.cristian.playment.transfer.domain.MoneyTransfer;
import com.cristian.playment.transfer.domain.Transfer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

/** Comprueba las validaciones y coordinación del caso de uso de transferencia. */
class CreateTransferTest {

    private final TransferPersistence persistence = mock(TransferPersistence.class);
    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final AccountBalanceLookup balanceLookup = mock(AccountBalanceLookup.class);
    private final CreateTransfer createTransfer =
            new CreateTransfer(persistence, accountLookup, balanceLookup);

    private final UUID customerId = UUID.randomUUID();
    private final UUID sourceAccountId = UUID.randomUUID();
    private final UUID destinationAccountId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(accountLookup.findCustomerWalletById(sourceAccountId))
                .thenReturn(Optional.of(new AccountForTransferResult(
                        sourceAccountId, customerId, Currency.ARS, true
                )));
        when(accountLookup.findCustomerWalletById(destinationAccountId))
                .thenReturn(Optional.of(new AccountForTransferResult(
                        destinationAccountId, UUID.randomUUID(), Currency.ARS, true
                )));
        when(balanceLookup.findBalanceByAccountId(sourceAccountId))
                .thenReturn(new AccountBalanceResult(
                        new BigDecimal("100.00"), Currency.ARS
                ));
    }

    @Test
    void createsTransferAndPersistsItWithItsLedgerMovements() {
        CreateTransferCommand command = command(new BigDecimal("12.50"));

        var result = createTransfer.create(command);

        assertEquals(sourceAccountId, result.sourceAccountId());
        assertEquals(destinationAccountId, result.destinationAccountId());
        assertEquals(new BigDecimal("12.50"), result.money().amount());
        verify(persistence).saveCompletedTransfer(any(Transfer.class));
    }

    @Test
    void rejectsTransferWhenRequesterDoesNotOwnSourceAccount() {
        UUID anotherCustomerId = UUID.randomUUID();
        when(accountLookup.findCustomerWalletById(sourceAccountId))
                .thenReturn(Optional.of(new AccountForTransferResult(
                        sourceAccountId, anotherCustomerId, Currency.ARS, true
                )));

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void rejectsTransferWhenSourceAccountDoesNotExist() {
        when(accountLookup.findCustomerWalletById(sourceAccountId)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(accountLookup, never()).findCustomerWalletById(destinationAccountId);
        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void rejectsTransferWhenDestinationAccountDoesNotExist() {
        when(accountLookup.findCustomerWalletById(destinationAccountId)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void rejectsTransferWhenSourceAccountIsInactive() {
        when(accountLookup.findCustomerWalletById(sourceAccountId))
                .thenReturn(Optional.of(new AccountForTransferResult(
                        sourceAccountId, customerId, Currency.ARS, false
                )));

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void rejectsTransferWhenSourceBalanceIsInsufficient() {
        when(balanceLookup.findBalanceByAccountId(sourceAccountId))
                .thenReturn(new AccountBalanceResult(
                        new BigDecimal("12.49"), Currency.ARS
                ));

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void acceptsTransferWhenSourceBalanceExactlyMatchesAmount() {
        when(balanceLookup.findBalanceByAccountId(sourceAccountId))
                .thenReturn(new AccountBalanceResult(
                        new BigDecimal("12.50"), Currency.ARS
                ));

        var result = createTransfer.create(command(new BigDecimal("12.50")));

        assertEquals(new BigDecimal("12.50"), result.money().amount());
        verify(persistence).saveCompletedTransfer(any(Transfer.class));
    }

    @Test
    void rejectsTransferToAnInactiveDestination() {
        when(accountLookup.findCustomerWalletById(destinationAccountId))
                .thenReturn(Optional.of(new AccountForTransferResult(
                        destinationAccountId, UUID.randomUUID(), Currency.ARS, false
                )));

        assertThrows(IllegalStateException.class,
                () -> createTransfer.create(command(new BigDecimal("12.50"))));

        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    @Test
    void rejectsTransferBetweenTheSameAccountBeforeCallingPorts() {
        assertThrows(IllegalArgumentException.class, () -> new CreateTransferCommand(
                customerId,
                sourceAccountId,
                sourceAccountId,
                new MoneyTransfer(new BigDecimal("1.00"), Currency.ARS)
        ));

        verify(accountLookup, never()).findCustomerWalletById(any());
        verify(balanceLookup, never()).findBalanceByAccountId(any());
        verify(persistence, never()).saveCompletedTransfer(any());
    }

    private CreateTransferCommand command(BigDecimal amount) {
        return new CreateTransferCommand(
                customerId,
                sourceAccountId,
                destinationAccountId,
                new MoneyTransfer(amount, Currency.ARS)
        );
    }
}
