package com.cristian.playment.transfer.application.service;

import com.cristian.playment.transfer.application.command.CheckTransferIdCommand;
import com.cristian.playment.transfer.application.exception.TransferNotAvailableException;
import com.cristian.playment.transfer.application.port.out.AccountLookup;
import com.cristian.playment.transfer.application.port.out.TransferPersistence;
import com.cristian.playment.transfer.application.result.AccountForTransferResult;
import com.cristian.playment.transfer.domain.Currency;
import com.cristian.playment.transfer.domain.MoneyTransfer;
import com.cristian.playment.transfer.domain.Transfer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Comprueba acceso y resultado al consultar una transferencia. */
class CheckTransferIdTest {

    private final TransferPersistence persistence = mock(TransferPersistence.class);
    private final AccountLookup accountLookup = mock(AccountLookup.class);
    private final CheckTransferId checkTransferId = new CheckTransferId(persistence, accountLookup);
    private final UUID transferId = UUID.randomUUID();
    private final UUID sourceAccountId = UUID.randomUUID();
    private final UUID destinationAccountId = UUID.randomUUID();
    private final UUID sourceCustomerId = UUID.randomUUID();
    private final UUID destinationCustomerId = UUID.randomUUID();
    private final Transfer transfer = Transfer.reconstitute(
            transferId,
            sourceAccountId,
            destinationAccountId,
            new MoneyTransfer(new BigDecimal("14.25"), Currency.ARS),
            Instant.parse("2026-01-01T10:00:00Z")
    );

    @BeforeEach
    void setUp() {
        when(persistence.findById(transferId)).thenReturn(Optional.of(transfer));
        when(accountLookup.findCustomerWalletById(sourceAccountId))
                .thenReturn(Optional.of(account(sourceAccountId, sourceCustomerId)));
        when(accountLookup.findCustomerWalletById(destinationAccountId))
                .thenReturn(Optional.of(account(destinationAccountId, destinationCustomerId)));
    }

    @Test
    void returnsTransferDetailsWhenRequesterOwnsSourceAccount() {
        var result = checkTransferId.checkTransfer(
                new CheckTransferIdCommand(transferId, sourceCustomerId)
        );

        assertEquals(transfer.getId(), result.transferId());
        assertEquals(sourceAccountId, result.sourceAccountId());
        assertEquals(destinationAccountId, result.destinationAccountId());
        assertEquals(transfer.getMoney(), result.money());
        assertEquals(transfer.getCreateAt(), result.createdAt());
    }

    @Test
    void allowsDestinationOwnerToConsultTransfer() {
        var result = checkTransferId.checkTransfer(
                new CheckTransferIdCommand(transferId, destinationCustomerId)
        );

        assertEquals(transfer.getId(), result.transferId());
    }

    @Test
    void hidesWhetherTransferExistsWhenRequesterIsNotAParticipant() {
        UUID unrelatedCustomerId = UUID.randomUUID();

        TransferNotAvailableException exception = assertThrows(
                TransferNotAvailableException.class,
                () -> checkTransferId.checkTransfer(
                        new CheckTransferIdCommand(transferId, unrelatedCustomerId)
                )
        );

        assertEquals("La transferencia no está disponible", exception.getMessage());
    }

    @Test
    void reportsMissingTransferAsNotAvailableWithoutLookingUpAccounts() {
        when(persistence.findById(transferId)).thenReturn(Optional.empty());

        assertThrows(TransferNotAvailableException.class, () ->
                checkTransferId.checkTransfer(new CheckTransferIdCommand(transferId, sourceCustomerId))
        );

        verify(accountLookup, never()).findCustomerWalletById(sourceAccountId);
        verify(accountLookup, never()).findCustomerWalletById(destinationAccountId);
    }

    @Test
    void reportsTransferWithMissingAccountAsNotAvailable() {
        when(accountLookup.findCustomerWalletById(destinationAccountId)).thenReturn(Optional.empty());

        assertThrows(TransferNotAvailableException.class, () ->
                checkTransferId.checkTransfer(new CheckTransferIdCommand(transferId, sourceCustomerId))
        );
    }

    private AccountForTransferResult account(UUID accountId, UUID ownerCustomerId) {
        return new AccountForTransferResult(accountId, ownerCustomerId, Currency.ARS, true);
    }
}
