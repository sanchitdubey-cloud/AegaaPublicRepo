package com.aegaa.shampoo.controller;

import com.aegaa.shampoo.model.*;
import com.aegaa.shampoo.repository.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private CustomerRepository custRepo; // assume customer with id=1 exists

    @GetMapping("/{id}")
    public OrderDto getOrder(@PathVariable Long id) {
        Order o = orderRepo.findById(id).orElseThrow();
        return new OrderDto(o);
    }

    @GetMapping
    public List<OrderDto> listByStatus(@RequestParam String status) {
        return orderRepo.findAll().stream()
                .filter(o -> o.getStatus() != null
                        && o.getStatus().toString().equalsIgnoreCase(status))
                .map(OrderDto::new)
                .toList();
    }

    // DTO for JSON serialisation
    public static class OrderDto {
        private Long id;
        private String status;
        private double totalInr;
        private List<String> productNames;

        public OrderDto(Order o) {
            this.id = o.getId();
            this.status = o.getStatus().toString();
            this.totalInr = o.getItems().stream()
                    .mapToDouble(item -> item.getPriceInr())
                    .sum();
            this.productNames = o.getItems().stream()
                    .map(item -> item.getProductName())
                    .toList();
        }
    }
}