package controllers;

import java.util.Map;

public class OrderConfirmationClass {

    private final String orderNumber;
    private final Map<String, String> buyerDetails;
    private final Map<String, Integer> quantities;
    private final double total;

    public OrderConfirmationClass(String orderNumber, Map<String, String> buyerDetails,
            Map<String, Integer> quantities, double total) {
        this.orderNumber = orderNumber;
        this.buyerDetails = buyerDetails;
        this.quantities = quantities;
        this.total = total;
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

    public double getTotal() {
        return total;
    }
}
