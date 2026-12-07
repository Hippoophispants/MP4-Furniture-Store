package controllers;

import controllers.CartControllerServlet.CartItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Handles customer checkout display, saving account delivery details,
 * and placing orders, then forwards prepared view data to checkout.jsp.
 */
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);
        if (!LoginServlet.requireLogin(request, response, "checkout")) {
            return;
        }

        HttpSession session = request.getSession(false);
        String signedInUser = String.valueOf(session.getAttribute("user"));

        OrderConfirmationClass orderConfirmation = null;
        List<CartItem> confirmedItems = new ArrayList<CartItem>();
        String formattedConfirmationTotal = "";
        if ("1".equals(request.getParameter("confirmed"))) {
            Object confirmationState = session.getAttribute("orderConfirmation");
            if (confirmationState instanceof OrderConfirmationClass) {
                orderConfirmation = (OrderConfirmationClass) confirmationState;
                session.removeAttribute("orderConfirmation");
                confirmedItems = CartControllerServlet.buildCartItems(getServletContext(), orderConfirmation.getQuantities());
                formattedConfirmationTotal = ProductsServlet.Product.formatPrice(orderConfirmation.getTotal());
            }
        }

        Map<String, String> savedDetails = AccountStoreClass.loadBuyerDetails(getServletContext(), signedInUser);
        session.setAttribute("buyerDetails", savedDetails);

        CartClass cart = getCart(session);
        List<CartItem> cartItems = CartControllerServlet.buildCartItems(getServletContext(), cart.getQuantities());
        double cartTotal = CartControllerServlet.calculateTotal(cartItems);

        request.setAttribute("checkoutReady", Boolean.TRUE);
        request.setAttribute("orderConfirmation", orderConfirmation);
        request.setAttribute("confirmedItems", confirmedItems);
        request.setAttribute("formattedConfirmationTotal", formattedConfirmationTotal);
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("formattedCartTotal", ProductsServlet.Product.formatPrice(cartTotal));
        request.setAttribute("savedName", detailValue(savedDetails, "name"));
        request.setAttribute("savedPhone", detailValue(savedDetails, "phone"));
        request.setAttribute("savedAddress", detailValue(savedDetails, "address"));
        request.setAttribute("savedAdditional", detailValue(savedDetails, "additionalInformation"));
        request.setAttribute("detailsSaved", "1".equals(request.getParameter("saved")));

        request.getRequestDispatcher("/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);
        if (!LoginServlet.requireLogin(request, response, "checkout")) {
            return;
        }

        HttpSession session = request.getSession(false);
        String signedInUser = String.valueOf(session.getAttribute("user"));
        String action = request.getParameter("action");

        Map<String, String> buyerDetails = new LinkedHashMap<String, String>();
        buyerDetails.put("name", parameter(request, "name"));
        buyerDetails.put("address", parameter(request, "address"));
        buyerDetails.put("phone", parameter(request, "phone"));
        buyerDetails.put("additionalInformation", parameter(request, "additionalInformation"));

        if ("saveDetails".equals(action)) {
            session.setAttribute("buyerDetails", buyerDetails);
            AccountStoreClass.saveBuyerDetails(getServletContext(), signedInUser, buyerDetails);
            response.sendRedirect(request.getContextPath() + "/checkout?saved=1");
            return;
        }

        CartClass cart = getCart(session);
        Map<String, Integer> quantities = cart.getQuantities();
        if (quantities.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Your cart is empty.");
            return;
        }

        for (String key : new String[]{"name", "address", "phone"}) {
            if (buyerDetails.get(key).isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please complete all required buyer details.");
                return;
            }
        }

        List<CartItem> cartItems = CartControllerServlet.buildCartItems(getServletContext(), quantities);
        double total = CartControllerServlet.calculateTotal(cartItems);

        String orderNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        OrderConfirmationClass confirmation = new OrderConfirmationClass(orderNumber, buyerDetails, quantities, total);
        session.setAttribute("orderConfirmation", confirmation);
        session.removeAttribute("shoppingCart");
        session.setAttribute("buyerDetails", buyerDetails);
        AccountStoreClass.saveBuyerDetails(getServletContext(), signedInUser, buyerDetails);
        AccountStoreClass.clearCart(getServletContext(), signedInUser);

        response.sendRedirect(request.getContextPath() + "/checkout?confirmed=1");
    }

    private CartClass getCart(HttpSession session) throws ServletException {
        Object cartState = session.getAttribute("shoppingCart");
        if (cartState == null) {
            return new CartClass();
        }
        if (cartState instanceof CartClass) {
            return (CartClass) cartState;
        }
        throw new ServletException("Invalid shopping cart data in session.");
    }

    private static String parameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private static String detailValue(Map<String, String> details, String key) {
        if (details == null || details.get(key) == null) {
            return "";
        }
        return details.get(key);
    }
}
