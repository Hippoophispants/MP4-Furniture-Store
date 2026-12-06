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
        Map<String, ProductsServlet.Product> productsById = loadProductsById();

        OrderConfirmation orderConfirmation = null;
        List<CartItem> confirmedItems = new ArrayList<CartItem>();
        String formattedConfirmationTotal = "";
        if ("1".equals(request.getParameter("confirmed"))) {
            Object confirmationState = session.getAttribute("orderConfirmation");
            if (confirmationState instanceof OrderConfirmation) {
                orderConfirmation = (OrderConfirmation) confirmationState;
                session.removeAttribute("orderConfirmation");
                confirmedItems = buildItems(orderConfirmation.getQuantities(), productsById);
                formattedConfirmationTotal = ProductsServlet.Product.formatPrice(orderConfirmation.getTotalCents());
            }
        }

        Map<String, String> savedDetails = AccountStore.loadBuyerDetails(getServletContext(), signedInUser);
        session.setAttribute("buyerDetails", savedDetails);

        CartServlet cart = getCart(session);
        List<CartItem> cartItems = buildItems(cart.getQuantities(), productsById);
        long cartTotalCents = computeTotal(cart.getQuantities(), productsById);

        request.setAttribute("checkoutReady", Boolean.TRUE);
        request.setAttribute("orderConfirmation", orderConfirmation);
        request.setAttribute("confirmedItems", confirmedItems);
        request.setAttribute("formattedConfirmationTotal", formattedConfirmationTotal);
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("formattedCartTotal", ProductsServlet.Product.formatPrice(cartTotalCents));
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
            AccountStore.saveBuyerDetails(getServletContext(), signedInUser, buyerDetails);
            response.sendRedirect(request.getContextPath() + "/checkout?saved=1");
            return;
        }

        CartServlet cart = getCart(session);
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

        Map<String, ProductsServlet.Product> productsById = loadProductsById();
        long totalCents;
        try {
            totalCents = computeTotal(quantities, productsById);
        } catch (ArithmeticException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "The order total is too large.");
            return;
        }

        String orderNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        OrderConfirmation confirmation = new OrderConfirmation(orderNumber, buyerDetails, quantities, totalCents);
        session.setAttribute("orderConfirmation", confirmation);
        session.removeAttribute("shoppingCart");
        session.setAttribute("buyerDetails", buyerDetails);
        AccountStore.saveBuyerDetails(getServletContext(), signedInUser, buyerDetails);
        AccountStore.clearCart(getServletContext(), signedInUser);

        response.sendRedirect(request.getContextPath() + "/checkout?confirmed=1");
    }

    private Map<String, ProductsServlet.Product> loadProductsById() throws ServletException {
        List<ProductsServlet.Product> products;
        try {
            products = ProductCatalog.load(getServletContext());
        } catch (IOException ex) {
            throw new ServletException("Unable to load the product catalog.", ex);
        }
        Map<String, ProductsServlet.Product> productsById = new LinkedHashMap<String, ProductsServlet.Product>();
        for (ProductsServlet.Product product : products) {
            productsById.put(product.getId(), product);
        }
        return productsById;
    }

    private CartServlet getCart(HttpSession session) throws ServletException {
        Object cartState = session.getAttribute("shoppingCart");
        if (cartState == null) {
            return new CartServlet();
        }
        if (cartState instanceof CartServlet) {
            return (CartServlet) cartState;
        }
        throw new ServletException("Invalid shopping cart data in session.");
    }

    private List<CartItem> buildItems(Map<String, Integer> quantities, Map<String, ProductsServlet.Product> productsById)
            throws ServletException {
        List<CartItem> items = new ArrayList<CartItem>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            ProductsServlet.Product product = productsById.get(entry.getKey());
            if (product == null) {
                throw new ServletException("The shopping cart contains an unknown product.");
            }
            long subtotal = Math.multiplyExact(product.getPriceCents(), entry.getValue().longValue());
            items.add(new CartItem(product, entry.getValue(), subtotal));
        }
        return items;
    }

    private long computeTotal(Map<String, Integer> quantities, Map<String, ProductsServlet.Product> productsById)
            throws ServletException {
        long totalCents = 0;
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            ProductsServlet.Product product = productsById.get(entry.getKey());
            if (product == null) {
                throw new ServletException("The shopping cart contains an unknown product.");
            }
            totalCents = Math.addExact(totalCents,
                    Math.multiplyExact(product.getPriceCents(), entry.getValue().longValue()));
        }
        return totalCents;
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
