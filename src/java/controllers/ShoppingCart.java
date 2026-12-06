package controllers;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ShoppingCart implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Map<String, Integer> quantities = new LinkedHashMap<String, Integer>();

    public synchronized void addProduct(String productId) {
        addProduct(productId, 1);
    }

    public synchronized void addProduct(String productId, int quantityToAdd) {
        if (quantityToAdd < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        int quantity = quantities.containsKey(productId) ? quantities.get(productId) : 0;
        quantities.put(productId, Math.addExact(quantity, quantityToAdd));
    }

    public synchronized boolean removeProduct(String productId) {
        return quantities.remove(productId) != null;
    }

    public synchronized boolean removeProduct(String productId, int quantityToRemove) {
        if (quantityToRemove < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        Integer quantity = quantities.get(productId);
        if (quantity == null) {
            return false;
        }
        if (quantityToRemove > quantity) {
            throw new IllegalArgumentException("Cannot remove more than the cart quantity.");
        }
        if (quantityToRemove == quantity) {
            quantities.remove(productId);
        } else {
            quantities.put(productId, quantity - quantityToRemove);
        }
        return true;
    }

    public synchronized Map<String, Integer> getQuantities() {
        return Collections.unmodifiableMap(new LinkedHashMap<String, Integer>(quantities));
    }
}
