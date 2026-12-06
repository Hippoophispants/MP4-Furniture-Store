package controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        private final long subtotalCents;

        public CartItem(ProductsServlet.Product product, int quantity, long subtotalCents) {
            this.product = product;
            this.quantity = quantity;
            this.subtotalCents = subtotalCents;
        }

        public ProductsServlet.Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getFormattedSubtotal() {
            return ProductsServlet.Product.formatPrice(subtotalCents);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        List<ProductsServlet.Product> products = loadCatalog();
        CartServlet cart = getOrCreateCart(request.getSession(true));
        Map<String, Integer> quantities = cart.getQuantities();

        List<CartItem> cartItems = new ArrayList<CartItem>();
        long totalCents = 0;
        for (ProductsServlet.Product product : products) {
            Integer quantity = quantities.get(product.getId());
            if (quantity != null) {
                long subtotal = Math.multiplyExact(product.getPriceCents(), quantity.longValue());
                totalCents = Math.addExact(totalCents, subtotal);
                cartItems.add(new CartItem(product, quantity, subtotal));
            }
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("formattedTotal", ProductsServlet.Product.formatPrice(totalCents));
        request.setAttribute("isLoggedIn", LoginServlet.isLoggedIn(request.getSession(false)));
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        HttpSession session = request.getSession(true);
        List<ProductsServlet.Product> products = loadCatalog();
        CartServlet cart = getOrCreateCart(session);

        String action = request.getParameter("action");
        String productId = request.getParameter("id");
        if (productId == null || productId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A product ID is required.");
            return;
        }

        if ("remove".equals(action)) {
            int requestedQuantity = parseQuantity(request.getParameter("quantity"), response);
            if (requestedQuantity < 1) {
                return;
            }

            boolean removed;
            try {
                removed = cart.removeProduct(productId, requestedQuantity);
            } catch (IllegalArgumentException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
                return;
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

        boolean productExists = false;
        for (ProductsServlet.Product product : products) {
            if (product.getId().equals(productId)) {
                productExists = true;
                break;
            }
        }
        if (!productExists) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
            return;
        }

        try {
            cart.addProduct(productId, requestedQuantity);
        } catch (ArithmeticException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "The requested quantity is too large.");
            return;
        }

        saveIfLoggedIn(session, cart);
        response.sendRedirect(request.getContextPath() + "/cart?added=1");
    }

    private List<ProductsServlet.Product> loadCatalog() throws ServletException {
        try {
            return ProductCatalog.load(getServletContext());
        } catch (IOException ex) {
            throw new ServletException("Unable to load the product catalog.", ex);
        }
    }

    private CartServlet getOrCreateCart(HttpSession session) throws ServletException {
        Object cartState = session.getAttribute("shoppingCart");
        if (cartState == null) {
            CartServlet cart = new CartServlet();
            session.setAttribute("shoppingCart", cart);
            return cart;
        }
        if (cartState instanceof CartServlet) {
            return (CartServlet) cartState;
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

    private void saveIfLoggedIn(HttpSession session, CartServlet cart) {
        if (LoginServlet.isLoggedIn(session)) {
            AccountStore.saveCart(getServletContext(), String.valueOf(session.getAttribute("user")), cart);
        }
    }
}
