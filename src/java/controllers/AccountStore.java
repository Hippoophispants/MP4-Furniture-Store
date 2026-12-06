package controllers;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletContext;

/**
 * Stores each signed-in account's cart and checkout personal details in
 * ServletContext so they remain saved after logging out and logging back in.
 */
public final class AccountStore {

    public static final String SAVED_CARTS_ATTR = "savedAccountCarts";
    public static final String SAVED_DETAILS_ATTR = "savedAccountDetails";

    private AccountStore() {
    }

    public static void init(ServletContext context) {
        synchronized (context) {
            if (context.getAttribute(SAVED_CARTS_ATTR) == null) {
                context.setAttribute(SAVED_CARTS_ATTR, new HashMap<String, CartServlet>());
            }
            if (context.getAttribute(SAVED_DETAILS_ATTR) == null) {
                context.setAttribute(SAVED_DETAILS_ATTR, new HashMap<String, Map<String, String>>());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, CartServlet> getCartMap(ServletContext context) {
        init(context);
        return (Map<String, CartServlet>) context.getAttribute(SAVED_CARTS_ATTR);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Map<String, String>> getDetailsMap(ServletContext context) {
        init(context);
        return (Map<String, Map<String, String>>) context.getAttribute(SAVED_DETAILS_ATTR);
    }

    public static void saveCart(ServletContext context, String username, CartServlet cart) {
        if (username == null || cart == null) {
            return;
        }
        synchronized (context) {
            CartServlet copy = new CartServlet();
            for (Map.Entry<String, Integer> entry : cart.getQuantities().entrySet()) {
                copy.addProduct(entry.getKey(), entry.getValue());
            }
            getCartMap(context).put(username, copy);
        }
    }

    public static CartServlet loadCart(ServletContext context, String username) {
        CartServlet result = new CartServlet();
        if (username == null) {
            return result;
        }
        synchronized (context) {
            CartServlet saved = getCartMap(context).get(username);
            if (saved != null) {
                for (Map.Entry<String, Integer> entry : saved.getQuantities().entrySet()) {
                    result.addProduct(entry.getKey(), entry.getValue());
                }
            }
        }
        return result;
    }

    public static void clearCart(ServletContext context, String username) {
        if (username == null) {
            return;
        }
        synchronized (context) {
            getCartMap(context).remove(username);
        }
    }

    public static void saveBuyerDetails(ServletContext context, String username, Map<String, String> details) {
        if (username == null || details == null) {
            return;
        }
        synchronized (context) {
            getDetailsMap(context).put(username, new LinkedHashMap<String, String>(details));
        }
    }

    public static Map<String, String> loadBuyerDetails(ServletContext context, String username) {
        if (username == null) {
            return new LinkedHashMap<String, String>();
        }
        synchronized (context) {
            Map<String, String> saved = getDetailsMap(context).get(username);
            if (saved == null) {
                return new LinkedHashMap<String, String>();
            }
            return new LinkedHashMap<String, String>(saved);
        }
    }
}
