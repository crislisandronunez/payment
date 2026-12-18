package com.cristian.playment.account.application.service;

import com.cristian.playment.account.application.command.CreateAccountCommand;
import com.cristian.playment.account.application.port.in.CreateAccountUseCase;
import com.cristian.playment.account.application.port.out.AccountPersistence;
import com.cristian.playment.account.application.port.out.CustomerLookup;
import com.cristian.playment.account.domain.Account;
import com.cristian.playment.account.domain.Currency;

import java.util.Optional;
import java.util.UUID;

/** Coordina la creación de una cuenta para un cliente existente. */
public class CreateAccount implements CreateAccountUseCase {

    private final AccountPersistence persistence;
    private final CustomerLookup customerLookup;

    public CreateAccount(AccountPersistence persistence, CustomerLookup customerLookup) {
        this.persistence = persistence;
        this.customerLookup = customerLookup;
    }

    @Override
    public Account create(CreateAccountCommand createAccountCommand) {

        Optional<UUID> customerIdOptional = customerLookup.findCustomerIdByDni(createAccountCommand.dni());

        if (customerIdOptional.isEmpty()) {
            throw new IllegalStateException("No existe un cliente asociado a este dni");
        }
        UUID customerId = customerIdOptional.get();

        Optional<Account> verification = persistence.findByCustomerId(customerId);

        if (verification.isPresent()){
            throw new IllegalStateException("El cliente ya cuenta con una cuenta asociada");
        }

        if(createAccountCommand.currency() != Currency.ARS){
            throw new IllegalArgumentException("No se puede crear una cuenta con esta moneda");
        }

        Account account = Account.create(customerId,createAccountCommand.currency());


        return persistence.save(account);
    }
}
