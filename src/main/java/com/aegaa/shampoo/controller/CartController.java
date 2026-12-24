package com.aegaa.shampoo.controller;

import com.aegaa.shampoo.exception.CartEmptyException;
import com.aegaa.shampoo.model.*;
import org.springframework.stereotype.*;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * Simple in‑memory cart backed by the HttpSession.
 * Add items, checkout (persist a dummy Order), and clear the cart.
 * All exceptions are thrown as domain‑specific types and handled by the global exception handler.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    // key under which the cart list is stored in the session
    private static final String CART_KEY = "cartItems";

    // Helper to get the cart list from the session
    @SuppressWarnings("unchecked")
    private List<Map<String,Object>> getCart(HttpSession session) {
        return (List<Map<String,Object>>) session.getAttribute(CART_KEY);
    }

    // Helper to save the cart back to the session
    private void saveCart(HttpSession session, List<Map<String,Object>> items) {
        session.setAttribute(CART_KEY, items);
    }

    // DTO for receiving an add‑item request from the front‑end
    public static class AddItem {
        public String productName;
        public int quantity;
        public double priceInr; // rupees
    }

    // Initialise an empty cart on every request (model attribute not used for view rendering)
    @ModelAttribute("cart")
    public Map<String,Object> cartModel(HttpSession session) {
        List<Map<String,Object>> items = getCart(session);
        if (items == null) {
            items = new ArrayList<>();
            session.setAttribute(CART_KEY, items);
        }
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

    @PostMapping("/add")
    @ResponseBody
    public Map<String,Object> addItem(@RequestBody AddItem add, HttpSession session) {
        Map<String,Object> response = new HashMap<>();
        try {
            List<Map<String,Object>> items = getCart(session);
            // check if product already present → increase quantity
            for (Map<String,Object> item : items) {
                if (item.get("productName").equals(add.productName)) {
                    int qty = (Integer)item.get("quantity");
                    item.put("quantity", qty + add.quantity);
                    saveCart(session, items);
                    response.put("status", "updated");
                    response.put("message", "Cart item quantity updated");
                    return response;
                }
            }
            // add new item
            Map<String,Object> newItem = new HashMap<>();
            newItem.put("productName", add.productName);
            newItem.put("quantity", add.quantity);
            newItem.put("priceInr", add.priceInr);
            items.add(newItem);
            saveCart(session, items);
            response.put("status", "added");
            response.put("message", "Item added to cart");
            return response;
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to add item: " + e.getMessage());
            return response;
        }
    }

    @PostMapping("/checkout")
    @ResponseBody
    public Map<String,Object> checkout(HttpSession session) {
        Map<String,Object> response = new HashMap<>();
        try {
            List<Map<String,Object>> items = getCart(session);
            if (items.isEmpty()) {
                throw new CartEmptyException("Cannot checkout with an empty cart");
            }
            // Simulate creating an order – generate a random order id
            long orderId = System.currentTimeMillis() / 1000; // seconds since epoch
            // Prepare response
            Map<String,Object> resp = new HashMap<>();
            resp.put("id", orderId);
            resp.put("status", "ORDER_PLACED");
            // Clear the cart
            session.removeAttribute(CART_KEY);
            return resp;
        } catch (CartEmptyException ce) {
            response.put("status", "error");
            response.put("message", ce.getMessage());
            return response;
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Checkout failed: " + e.getMessage());
            return response;
        }
    }
}