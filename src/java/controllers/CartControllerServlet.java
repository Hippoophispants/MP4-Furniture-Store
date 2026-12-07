package controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Handles viewing, adding, and removing shopping cart items, then forwards
 * prepared view data to cart.jsp.
 */
public class CartControllerServlet extends HttpServlet {

    public static final class CartItem {

        private final ProductsServlet.Product product;
        private final int quantity;
        private final double subtotal;

        public CartItem(ProductsServlet.Product product, int quantity, double subtotal) {
            this.product = product;
            this.quantity = quantity;
            this.subtotal = subtotal;
        }

        public ProductsServlet.Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getSubtotal() {
            return subtotal;
        }

        public String getFormattedSubtotal() {
            return ProductsServlet.Product.formatPrice(subtotal);
        }
    }

    public static List<CartItem> buildCartItems(ServletContext context, Map<String, Integer> quantities) {
        List<CartItem> items = new ArrayList<CartItem>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            ProductsServlet.Product product = ProductCatalogClass.findById(context, entry.getKey());
            if (product != null) {
                int quantity = entry.getValue();
                items.add(new CartItem(product, quantity, product.getPrice() * quantity));
            }
        }
        return items;
    }

    public static double calculateTotal(List<CartItem> items) {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        CartClass cart = getOrCreateCart(request.getSession(true));
        List<CartItem> cartItems = buildCartItems(getServletContext(), cart.getQuantities());
        double total = calculateTotal(cartItems);

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("formattedTotal", ProductsServlet.Product.formatPrice(total));
        request.setAttribute("isLoggedIn", LoginServlet.isLoggedIn(request.getSession(false)));
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        HttpSession session = request.getSession(true);
        CartClass cart = getOrCreateCart(session);

        String action = request.getParameter("action");
        String productId = request.getParameter("id");
        if (productId == null || productId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A product ID is required.");
            return;
        }

        if ("update".equals(action)) {
            int requestedQuantity = parseQuantity(request.getParameter("quantity"), response);
            if (requestedQuantity < 1) {
                return;
            }

            boolean updated = cart.updateQuantity(productId, requestedQuantity);
            if (!updated) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product is not in the cart.");
                return;
            }

            saveIfLoggedIn(session, cart);
            response.sendRedirect(request.getContextPath() + "/cart?updated=1");
            return;
        }

        if ("remove".equals(action)) {
            String quantityParam = request.getParameter("quantity");
            boolean removed;
            if (quantityParam == null || quantityParam.trim().isEmpty()) {
                removed = cart.removeProduct(productId);
            } else {
                int requestedQuantity = parseQuantity(quantityParam, response);
                if (requestedQuantity < 1) {
                    return;
                }
                try {
                    removed = cart.removeProduct(productId, requestedQuantity);
                } catch (IllegalArgumentException ex) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
                    return;
                }
            }
            if (!removed) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product is not in the cart.");
                return;
            }

            saveIfLoggedIn(session, cart);
            response.sendRedirect(request.getContextPath() + "/cart?removed=1");
            return;
        }

        if (!"add".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid cart action.");
            return;
        }

        int requestedQuantity = parseQuantity(request.getParameter("quantity"), response);
        if (requestedQuantity < 1) {
            return;
        }

        if (ProductCatalogClass.findById(getServletContext(), productId) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
            return;
        }

        cart.addProduct(productId, requestedQuantity);

        saveIfLoggedIn(session, cart);
        response.sendRedirect(request.getContextPath() + "/cart?added=1");
    }

    private CartClass getOrCreateCart(HttpSession session) throws ServletException {
        Object cartState = session.getAttribute("shoppingCart");
        if (cartState == null) {
            CartClass cart = new CartClass();
            session.setAttribute("shoppingCart", cart);
            return cart;
        }
        if (cartState instanceof CartClass) {
            return (CartClass) cartState;
        }
        throw new ServletException("Invalid shopping cart data in session.");
    }

    private int parseQuantity(String quantityParameter, HttpServletResponse response) throws IOException {
        int requestedQuantity;
        try {
            requestedQuantity = Integer.parseInt(quantityParameter);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be a positive whole number.");
            return -1;
        }
        if (requestedQuantity < 1) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be at least 1.");
            return -1;
        }
        return requestedQuantity;
    }

    private void saveIfLoggedIn(HttpSession session, CartClass cart) {
        if (LoginServlet.isLoggedIn(session)) {
            AccountStoreClass.saveCart(getServletContext(), String.valueOf(session.getAttribute("user")), cart);
        }
    }
}
