package controllers;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ShoppingCart implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Map<String, Integer> quantities = new LinkedHashMap<String, Integer>();

    public synchronized void addProduct(String productId) {
        int quantity = quantities.containsKey(productId) ? quantities.get(productId) : 0;
        quantities.put(productId, Math.addExact(quantity, 1));
    }

    public synchronized boolean removeProduct(String productId) {
        return quantities.remove(productId) != null;
    }

    public synchronized Map<String, Integer> getQuantities() {
        return Collections.unmodifiableMap(new LinkedHashMap<String, Integer>(quantities));
    }
}
