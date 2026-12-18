package com.cristian.playment.transfer.application.service;

import com.cristian.playment.transfer.application.command.CreateTransferCommand;
import com.cristian.playment.transfer.application.port.in.CreateTransferUseCase;
import com.cristian.playment.transfer.application.port.out.AccountBalanceLookup;
import com.cristian.playment.transfer.application.port.out.AccountLookup;
import com.cristian.playment.transfer.application.port.out.TransferPersistence;
import com.cristian.playment.transfer.application.result.AccountBalanceResult;
import com.cristian.playment.transfer.application.result.AccountForTransferResult;
import com.cristian.playment.transfer.application.result.CreateTransferResult;
import com.cristian.playment.transfer.domain.Transfer;

import java.util.Objects;
import java.util.Optional;

/** Valida y coordina la creación de una transferencia entre clientes. */
public class CreateTransfer implements CreateTransferUseCase {

    private final TransferPersistence persistence;
    private final AccountLookup accountLookup;
    private final AccountBalanceLookup balanceLookup;

    public CreateTransfer(
            TransferPersistence persistence,
            AccountLookup accountLookup,
            AccountBalanceLookup balanceLookup) {
        this.persistence = Objects.requireNonNull(persistence);
        this.accountLookup = Objects.requireNonNull(accountLookup);
        this.balanceLookup = Objects.requireNonNull(balanceLookup);
    }

    @Override
    public CreateTransferResult create(CreateTransferCommand command) {
        Objects.requireNonNull(command, "El comando de transferencia es obligatorio");

        AccountForTransferResult sourceAccount =
                accountLookup.findCustomerWalletById(command.sourceAccountId())
                .orElseThrow(() -> new IllegalStateException("La cuenta de origen no existe"));
        AccountForTransferResult destinationAccount =
                accountLookup.findCustomerWalletById(command.destinationAccountId())
                .orElseThrow(() -> new IllegalStateException("La cuenta de destino no existe"));

        if (!sourceAccount.active()) {
            throw new IllegalStateException("La cuenta de origen no está habilitada");
        }
        if (!destinationAccount.active()) {
            throw new IllegalStateException("La cuenta de destino no está habilitada");
        }
        if (!sourceAccount.ownerCustomerId().equals(command.requestingCustomerId())) {
            throw new IllegalStateException("El cliente solicitante no es dueño de la cuenta de origen");
        }
        if (sourceAccount.currency() != destinationAccount.currency()
                || sourceAccount.currency() != command.moneyTransfer().currency()) {
            throw new IllegalArgumentException("Las cuentas y la transferencia deben usar la misma moneda");
        }

        AccountBalanceResult sourceBalance = balanceLookup.findBalanceByAccountId(sourceAccount.accountId());
        if (sourceBalance.currency() != sourceAccount.currency()) {
            throw new IllegalStateException("La moneda del saldo no coincide con la moneda de la cuenta");
        }
        if (sourceBalance.amount().compareTo(command.moneyTransfer().amount()) < 0) {
            throw new IllegalStateException("Saldo insuficiente para realizar la transferencia");
        }

        Transfer transfer = Transfer.create(
                sourceAccount.accountId(),
                destinationAccount.accountId(),
                command.moneyTransfer()
        );
        persistence.saveCompletedTransfer(transfer);

        return new CreateTransferResult(
                transfer.getId(),
                transfer.getAccountId(),
                transfer.getDestinationAccount(),
                transfer.getMoney(),
                transfer.getCreateAt()
        );
    }
}
