package com.aegaa.shampoo.controller;

import com.aegaa.shampoo.exception.OrderNotFoundException;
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

    /**
     * Get an order by its ID.
     * Returns a JSON map with order details or an error if not found.
     */
    @GetMapping("/{id}")
    public Map<String,Object> getOrder(@PathVariable Long id) {
        Map<String,Object> response = new HashMap<>();
        try {
            Order o = orderRepo.findById(id)
                    .orElseThrow(() -> new OrderNotFoundException(id));
            OrderDto dto = new OrderDto(o);
            response.put("id", dto.id);
            response.put("status", dto.status);
            response.put("totalInr", dto.totalInr);
            response.put("productNames", dto.productNames);
            response.put("status", "success");
        } catch (OrderNotFoundException one) {
            response.put("status", "not_found");
            response.put("message", one.getMessage());
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to fetch order: " + e.getMessage());
        }
        return response;
    }

    /**
     * List orders filtered by status.
     * Returns a map with the count of matching orders and their product names.
     */
    @GetMapping
    public Map<String,Object> listByStatus(@RequestParam String status) {
        Map<String,Object> response = new HashMap<>();
        try {
            List<Order> orders = orderRepo.findAll().stream()
                    .filter(o -> o.getStatus() != null
                            && o.getStatus().toString().equalsIgnoreCase(status))
                    .toList();
            List<String> pNames = new ArrayList<>();
            for (Order o : orders) {
                for (OrderItem item : o.getItems()) {
                    pNames.add(item.getProductName());
                }
            }
            Map<String,Object> inner = new HashMap<>();
            inner.put("count", orders.size());
            inner.put("productNames", pNames);
            response.put("inner", inner);
            response.put("status", "success");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to list orders: " + e.getMessage());
        }
        return response;
    }

    /**
     * Simple DTO for order data transferred to the UI.
     */
    public static class OrderDto {
        private Long id;
        private String status;
        private double totalInr;
        private List<String> productNames;

        public OrderDto(Order o) {
            this.id = o.getId();
            this.status = o.getStatus() != null ? o.getStatus().toString() : "UNKNOWN";
            this.totalInr = o.getItems().stream()
                    .mapToDouble(item -> item.getPriceInr())
                    .sum();
            this.productNames = o.getItems().stream()
                    .map(OrderItem::getProductName)
                    .toList();
        }
    }
}