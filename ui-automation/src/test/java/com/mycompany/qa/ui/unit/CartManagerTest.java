package com.mycompany.qa.ui.unit;

import com.mycompany.qa.ui.business.CartManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartManagerTest {

    private CartManager cartManager;

    @BeforeEach
    void setUp() {
        cartManager = new CartManager();
    }

    @Test
    void shouldAddItemToCart() {
        cartManager.addItem("Backpack");

        assertEquals(List.of("Backpack"), cartManager.getItems());
    }

    @Test
    void shouldAddMultipleItems() {
        cartManager.addItem("Backpack");
        cartManager.addItem("Bike Light");

        assertEquals(2, cartManager.getItems().size());
    }

    @Test
    void shouldRemoveItemFromCart() {
        cartManager.addItem("Backpack");

        assertTrue(cartManager.removeItem("Backpack"));
        assertTrue(cartManager.getItems().isEmpty());
    }

    @Test
    void shouldReturnFalseWhenRemovingNonExistingItem() {
        assertFalse(cartManager.removeItem("Backpack"));
    }

    @Test
    void shouldAllowDuplicateItems() {
        cartManager.addItem("Backpack");
        cartManager.addItem("Backpack");

        assertEquals(2, cartManager.getItems().size());
    }

    @Test
    void shouldClearCart() {
        cartManager.addItem("Backpack");
        cartManager.addItem("Bike Light");

        cartManager.clearCart();

        assertTrue(cartManager.getItems().isEmpty());
    }

    @Test
    void shouldRejectBlankProductName() {
        assertThrows(IllegalArgumentException.class,
                () -> cartManager.addItem(" "));
    }

    @Test
    void shouldReturnImmutableItemList() {
        cartManager.addItem("Backpack");

        assertThrows(UnsupportedOperationException.class,
                () -> cartManager.getItems().add("Bike Light"));
    }
}