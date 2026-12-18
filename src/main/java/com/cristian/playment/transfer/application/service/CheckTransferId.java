package com.cristian.playment.transfer.application.service;

import com.cristian.playment.transfer.application.command.CheckTransferIdCommand;
import com.cristian.playment.transfer.application.exception.TransferNotAvailableException;
import com.cristian.playment.transfer.application.port.in.CheckTransferIdUseCase;
import com.cristian.playment.transfer.application.port.out.AccountLookup;
import com.cristian.playment.transfer.application.port.out.TransferPersistence;
import com.cristian.playment.transfer.application.result.AccountForTransferResult;
import com.cristian.playment.transfer.application.result.CheckTransferIdResult;
import com.cristian.playment.transfer.domain.Transfer;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Consulta una transferencia solo si el solicitante participa en ella. */
public class CheckTransferId implements CheckTransferIdUseCase {

    private final TransferPersistence persistence;
    private final AccountLookup accountLookup;

    public CheckTransferId(TransferPersistence persistence, AccountLookup accountLookup) {
        this.persistence = Objects.requireNonNull(persistence);
        this.accountLookup = Objects.requireNonNull(accountLookup);
    }

    @Override
    public CheckTransferIdResult checkTransfer(CheckTransferIdCommand command) {

        Optional<Transfer> transferOptional = persistence.findById(command.transferId());
        if (transferOptional.isEmpty()) {
            throw new TransferNotAvailableException();
        }
        Transfer transfer = transferOptional.get();

        Optional<AccountForTransferResult> sourceAccount =
                accountLookup.findCustomerWalletById(transfer.getAccountId());

        Optional<AccountForTransferResult> destinationAccount =
                accountLookup.findCustomerWalletById(transfer.getDestinationAccount());

        if (sourceAccount.isEmpty() || destinationAccount.isEmpty()) {
            throw new TransferNotAvailableException();
        }

        UUID requestingCustomerId = command.requestingCustomerId();

        boolean requesterParticipates =
                sourceAccount.get().ownerCustomerId().equals(requestingCustomerId)
                        || destinationAccount.get().ownerCustomerId().equals(requestingCustomerId);

        if (!requesterParticipates) {
            throw new TransferNotAvailableException();
        }

        return new CheckTransferIdResult(
                transfer.getId(),
                transfer.getAccountId(),
                transfer.getDestinationAccount(),
                transfer.getMoney(),
                transfer.getCreateAt()
        );
    }
}
