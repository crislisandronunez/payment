package com.cristian.playment.customer.application.port.in;

import com.cristian.playment.customer.application.command.CreateCustomerCommand;
import com.cristian.playment.customer.domain.Customer;

/** Contrato de entrada para crear un cliente. */
public interface CreateCustomerUsecase {

    Customer create(CreateCustomerCommand createCustomerCommand);
}
