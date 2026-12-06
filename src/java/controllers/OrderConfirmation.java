package controllers;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class OrderConfirmation implements Serializable {

    private static final long serialVersionUID = 1L;
    private final String orderNumber;
    private final Map<String, String> buyerDetails;
    private final Map<String, Integer> quantities;
    private final long totalCents;

    public OrderConfirmation(String orderNumber, Map<String, String> buyerDetails,
            Map<String, Integer> quantities, long totalCents) {
        this.orderNumber = orderNumber;
        this.buyerDetails = Collections.unmodifiableMap(
                new LinkedHashMap<String, String>(buyerDetails));
        this.quantities = Collections.unmodifiableMap(
                new LinkedHashMap<String, Integer>(quantities));
        this.totalCents = totalCents;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Map<String, String> getBuyerDetails() {
        return buyerDetails;
    }

    public Map<String, Integer> getQuantities() {
        return quantities;
    }

    public long getTotalCents() {
        return totalCents;
    }
}
