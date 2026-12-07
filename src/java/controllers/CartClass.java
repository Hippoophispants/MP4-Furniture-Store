package controllers;

import java.util.LinkedHashMap;
import java.util.Map;

public class CartClass {

    private final Map<String, Integer> quantities = new LinkedHashMap<String, Integer>();

    public void addProduct(String productId) {
        addProduct(productId, 1);
    }

    public void addProduct(String productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        quantities.put(productId, quantity);
    }

    public boolean updateQuantity(String productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (!quantities.containsKey(productId)) {
            return false;
        }
        quantities.put(productId, quantity);
        return true;
    }

    public boolean removeProduct(String productId) {
        return quantities.remove(productId) != null;
    }

    public boolean removeProduct(String productId, int quantityToRemove) {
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

    public Map<String, Integer> getQuantities() {
        return quantities;
    }
}
