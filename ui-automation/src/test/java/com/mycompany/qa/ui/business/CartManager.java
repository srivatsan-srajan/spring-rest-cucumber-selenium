package com.mycompany.qa.ui.business;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private final List<String> cartItems = new ArrayList<>();

    public void addItem(String product) {

        if (product == null || product.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be blank");
        }

        cartItems.add(product);
    }

    public boolean removeItem(String product) {
        return cartItems.remove(product);
    }

    public List<String> getItems() {
        return List.copyOf(cartItems);
    }

    public void clearCart() {
        cartItems.clear();
    }
}