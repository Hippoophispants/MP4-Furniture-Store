package controllers;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletContext;

/**
 * Stores each signed-in account's cart and checkout personal details in
 * ServletContext so they remain saved after logging out and logging back in.
 */
public class AccountStoreClass {

    public static final String SAVED_CARTS_ATTR = "savedAccountCarts";
    public static final String SAVED_DETAILS_ATTR = "savedAccountDetails";

    public static void init(ServletContext context) {
        if (context.getAttribute(SAVED_CARTS_ATTR) == null) {
            context.setAttribute(SAVED_CARTS_ATTR, new HashMap<String, CartClass>());
        }
        if (context.getAttribute(SAVED_DETAILS_ATTR) == null) {
            context.setAttribute(SAVED_DETAILS_ATTR, new HashMap<String, Map<String, String>>());
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, CartClass> getCartMap(ServletContext context) {
        init(context);
        return (Map<String, CartClass>) context.getAttribute(SAVED_CARTS_ATTR);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Map<String, String>> getDetailsMap(ServletContext context) {
        init(context);
        return (Map<String, Map<String, String>>) context.getAttribute(SAVED_DETAILS_ATTR);
    }

    public static void saveCart(ServletContext context, String username, CartClass cart) {
        if (username != null && cart != null) {
            getCartMap(context).put(username, cart);
        }
    }

    public static CartClass loadCart(ServletContext context, String username) {
        if (username == null) {
            return new CartClass();
        }
        CartClass saved = getCartMap(context).get(username);
        return (saved != null) ? saved : new CartClass();
    }

    public static void clearCart(ServletContext context, String username) {
        if (username != null) {
            getCartMap(context).remove(username);
        }
    }

    public static void saveBuyerDetails(ServletContext context, String username, Map<String, String> details) {
        if (username != null && details != null) {
            getDetailsMap(context).put(username, details);
        }
    }

    public static Map<String, String> loadBuyerDetails(ServletContext context, String username) {
        if (username == null) {
            return new HashMap<String, String>();
        }
        Map<String, String> saved = getDetailsMap(context).get(username);
        return (saved != null) ? saved : new HashMap<String, String>();
    }
}
