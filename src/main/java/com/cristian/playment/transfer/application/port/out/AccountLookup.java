package com.cristian.playment.transfer.application.port.out;

import com.cristian.playment.transfer.application.result.AccountForTransferResult;

import java.util.Optional;
import java.util.UUID;

/** Puerto para consultar los datos de cuentas necesarios en una transferencia. */
public interface AccountLookup {

    Optional<AccountForTransferResult> findCustomerWalletById(UUID accountId);
}
