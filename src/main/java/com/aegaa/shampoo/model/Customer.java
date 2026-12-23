package com.aegaa.shampoo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Maps to the "customers" table in the database.
 */
@Entity
@Table(name = "customers")
@Data // Lombok generates getters, setters, toString, equals, hashCode
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;

    // Default constructor (required by JPA)
    public Customer() {}

    // Convenience constructor
    public Customer(String firstName, String lastName,
                    String email, String phone, String address) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }
}