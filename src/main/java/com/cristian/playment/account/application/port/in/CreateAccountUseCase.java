package com.cristian.playment.account.application.port.in;

import com.cristian.playment.account.application.command.CreateAccountCommand;
import com.cristian.playment.account.domain.Account;

/** Contrato de entrada para crear una cuenta de cliente. */
public interface   CreateAccountUseCase {

    Account create (CreateAccountCommand createAccountCommand);
}
