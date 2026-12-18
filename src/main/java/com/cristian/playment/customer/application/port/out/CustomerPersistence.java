package com.cristian.playment.customer.application.port.out;

import com.cristian.playment.customer.domain.Customer;

import java.util.Optional;

/** Puerto de persistencia de los clientes. */
public interface CustomerPersistence {

    Customer save (Customer customer);

    Optional<Customer> findByDni(int dni);

}
