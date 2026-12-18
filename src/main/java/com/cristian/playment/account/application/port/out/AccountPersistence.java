package com.cristian.playment.account.application.port.out;

import com.cristian.playment.account.domain.Account;

import java.util.Optional;
import java.util.UUID;

/** Puerto de persistencia de las cuentas. */
public interface AccountPersistence {

    Account save (Account account);

    Optional<Account> findByAccountId(UUID id);

    Optional<Account> findByCustomerId(UUID customerId);
}
