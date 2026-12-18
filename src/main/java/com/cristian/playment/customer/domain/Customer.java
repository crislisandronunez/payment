package com.cristian.playment.customer.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Representa a un cliente de Playment. */
public class Customer {

    private UUID id;
    private String name;
    private String firtName;
    private int dni;
    private Instant createdAt;

    protected Customer (
            UUID id,
            String name,
            String firtName,
            int dni,
            Instant createdAt){
        this.id = Objects.requireNonNull(id,"El id es obligatorio");
        this.name = Objects.requireNonNull(name,"El nombre es obligatorio");
        this.firtName =Objects.requireNonNull(firtName,"El apellido es obligatorio");
        this.dni = Objects.requireNonNull(dni,"El dni es obligatorio");
        this.createdAt =Objects.requireNonNull(createdAt, "La fecha de creacion es obligatoria");
    }

    public static Customer create(String name,String firtName,int dni){
        return new Customer(
                UUID.randomUUID(),
                name,
                firtName,
                dni,
                Instant.now()
        );
    }

    public static Customer reconstitute (
            UUID id,
            String name,
            String firtName,
            int dni,
            Instant createdAt){
        return new Customer(
                id,
                name,
                firtName,
                dni,
                createdAt
        );
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFirtName() {
        return firtName;
    }

    public int getDni() {
        return dni;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(id, customer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
