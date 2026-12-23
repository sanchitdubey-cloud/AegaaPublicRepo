package com.aegaa.shampoo.controller;

import com.aegaa.shampoo.model.Customer;
import com.aegaa.shampoo.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository repo;

    // ----- GET all customers -----
    @GetMapping("")
    public List<Customer> getAll() {
        return repo.findAll();
    }

    // ----- GET one by id -----
    @GetMapping("/{id}")
    public org.springframework.http.ResponseEntity<Customer> getById(@PathVariable Long id) {
        return repo.findById(id)
                .map(org.springframework.http.ResponseEntity::ok)
                .orElse(org.springframework.http.ResponseEntity.notFound().build());
    }

    // ----- POST create a new customer -----
    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@RequestBody Customer customer) {
        // Optional: simple duplicate‑e‑mail check
        if (repo.findByEmailIgnoreCase(customer.getEmail()) != null) {
            throw new RuntimeException("E‑mail already registered");
        }
        return repo.save(customer);
    }

    // ----- DELETE by id (optional) -----
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}