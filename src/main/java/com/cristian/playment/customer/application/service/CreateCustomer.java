package com.cristian.playment.customer.application.service;

import com.cristian.playment.customer.application.command.CreateCustomerCommand;
import com.cristian.playment.customer.application.port.in.CreateCustomerUsecase;
import com.cristian.playment.customer.application.port.out.CustomerPersistence;
import com.cristian.playment.customer.domain.Customer;

import java.util.Optional;

/** Coordina la validación y creación de un cliente. */
public class CreateCustomer implements CreateCustomerUsecase {

    private final CustomerPersistence persistence;

    public CreateCustomer(CustomerPersistence persistence) {
        this.persistence = persistence;
    }

    @Override
    public Customer create(CreateCustomerCommand createCustomerCommand) {

        Optional<Customer> customerOptional = persistence.findByDni(createCustomerCommand.dni());

        if(customerOptional.isPresent()){
            throw new IllegalStateException("El cliente ya existe.");
        }

        Customer customer = Customer.create(
                createCustomerCommand.name(),
                createCustomerCommand.firtsName(),
                createCustomerCommand.dni());

        return persistence.save(customer);
    }
}
