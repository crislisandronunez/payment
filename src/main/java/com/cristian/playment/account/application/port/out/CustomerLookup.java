package com.cristian.playment.account.application.port.out;

import java.util.Optional;
import java.util.UUID;

/** Puerto para obtener el identificador de un cliente por su DNI. */
public interface CustomerLookup {

    Optional<UUID> findCustomerIdByDni(int dni);
}
