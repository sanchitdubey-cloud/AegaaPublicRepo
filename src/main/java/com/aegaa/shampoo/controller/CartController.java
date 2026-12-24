package com.aegaa.shampoo.controller;

import com.aegaa.shampoo.model.*;
import org.springframework.stereotype.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * Simple in‑memory cart backed by the HttpSession.
 * Add items, checkout (persist a dummy Order), and clear the cart.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    // key under which the cart list is stored in the session
    private static final String CART_KEY = "cartItems";

    // Helper to get the cart list from the session
    private List<Map<String,Object>> getCart(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<Map<String,Object>> items = (List<Map<String,Object>>) session.getAttribute(CART_KEY);
        if (items == null) {
            items = new ArrayList<>();
            session.setAttribute(CART_KEY, items);
        }
        return items;
    }

    // DTO for receiving an add‑item request from the front‑end
    public static class AddItem {
        public String productName;
        public int quantity;
        public double priceInr; // rupees
    }

    // Initialise an empty cart on every request (model attribute not needed)
    @ModelAttribute("cart")
    public Map<String,Object> cartModel(HttpSession session) {
        List<Map<String,Object>> items = getCart(session);
        Map<String,Object> model = new HashMap<>();
        model.put("items", items);
        // compute total price
        double total = 0;
        for (Map<String,Object> item : items) {
            total += ((Double)item.get("priceInr")) * ((Integer)item.get("quantity"));
        }
        model.put("total", total);
        return model;
    }

    @GetMapping
    public String getCart(Model model) {
        // model already populated by @ModelAttribute; just return a view name (unused in API mode)
        return "cart";
    }

    @PostMapping("/add")
    @ResponseBody
    public String addItem(@RequestBody AddItem add, HttpSession session) {
        List<Map<String,Object>> items = getCart(session);
        // check if product already present → increase quantity
        for (Map<String,Object> item : items) {
            if (item.get("productName").equals(add.productName)) {
                int qty = (Integer)item.get("quantity");
                item.put("quantity", qty + add.quantity);
                saveCart(session);
                return "updated";
            }
        }
        // add new item
        Map<String,Object> newItem = new HashMap<>();
        newItem.put("productName", add.productName);
        newItem.put("quantity", add.quantity);
        newItem.put("priceInr", add.priceInr);
        items.add(newItem);
        saveCart(session);
        return "added";
    }

    @PostMapping("/checkout")
    @ResponseBody
    public Map<String,Object> checkout(HttpSession session) {
        List<Map<String,Object>> items = getCart(session);
        if (items.isEmpty()) {
            return Collections.singletonMap("error", "cart is empty");
        }
        // Simulate creating an order – generate a random order id
        long orderId = System.currentTimeMillis() / 1000; // seconds since epoch
        // Prepare response
        Map<String,Object> response = new HashMap<>();
        response.put("id", orderId);
        response.put("status", "ORDER_PLACED");
        // Clear the cart
        session.removeAttribute(CART_KEY);
        return response;
    }

    private void saveCart(HttpSession session) {
        // nothing else needed – the list in the session is already updated
    }
}