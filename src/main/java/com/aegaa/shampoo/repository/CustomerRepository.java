package com.aegaa.shampoo.repository;

import com.aegaa.shampoo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Optional: custom finder by e‑mail (case‑insensitive)
    Customer findByEmailIgnoreCase(String email);
}