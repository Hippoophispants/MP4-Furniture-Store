<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.io.IOException,java.util.List,java.util.Locale,java.util.Map,controllers.LoginServlet,controllers.ProductCatalog,controllers.Product,controllers.ShoppingCart"%>
<%@page import="javax.servlet.ServletException,javax.servlet.http.HttpServletResponse"%>
<%!
    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String formatPrice(long priceCents) {
        long pesos = priceCents / 100;
        long centavos = priceCents % 100;
        String price = String.format(Locale.US, "%,d", pesos);
        if (centavos != 0) {
            price += String.format(Locale.US, ".%02d", centavos);
        }
        return "₱" + price;
    }
%>
<%
    LoginServlet.preventBackCache(response);
    List<Product> products;
    try {
        products = ProductCatalog.load(application);
    } catch (IOException ex) {
        throw new ServletException("Unable to load the product catalog.", ex);
    }

    Object cartState = session.getAttribute("shoppingCart");
    ShoppingCart cart;
    if (cartState == null) {
        cart = new ShoppingCart();
        session.setAttribute("shoppingCart", cart);
    } else if (cartState instanceof ShoppingCart) {
        cart = (ShoppingCart) cartState;
    } else {
        throw new ServletException("Invalid shopping cart data in session.");
    }

    if ("POST".equalsIgnoreCase(request.getMethod())) {
        String action = request.getParameter("action");
        String productId = request.getParameter("id");
        if (productId == null || productId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A product ID is required.");
            return;
        }

        if ("remove".equals(action)) {
            String quantityParameter = request.getParameter("quantity");
            int requestedQuantity;
            try {
                requestedQuantity = Integer.parseInt(quantityParameter);
            } catch (NumberFormatException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be a positive whole number.");
                return;
            }
            if (requestedQuantity < 1) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be at least 1.");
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
            response.sendRedirect(request.getContextPath() + "/cart.jsp?removed=1");
            return;
        }
        if (!"add".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid cart action.");
            return;
        }

        String quantityParameter = request.getParameter("quantity");
        int requestedQuantity;
        try {
            requestedQuantity = Integer.parseInt(quantityParameter);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be a positive whole number.");
            return;
        }
        if (requestedQuantity < 1) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Quantity must be at least 1.");
            return;
        }

        boolean productExists = false;
        for (Product product : products) {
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
        response.sendRedirect(request.getContextPath() + "/cart.jsp?added=1");
        return;
    }

    Map<String, Integer> quantities = cart.getQuantities();
    long totalCents = 0;
    for (Product product : products) {
        Integer quantity = quantities.get(product.getId());
        if (quantity != null) {
            totalCents = Math.addExact(totalCents,
                    Math.multiplyExact(product.getPriceCents(), quantity.longValue()));
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" href="./styles/products.css">
        <link rel="stylesheet" href="./styles/header.css">
        <link rel="stylesheet" href="./styles/footer.css">
        <title>Your Cart | Furniture Store</title>
    </head>
    <body class="cart-screen">
        <jsp:include page="header.jsp" />
        <main class="cart-page">
            <h1>Your Cart</h1>
            <% if ("1".equals(request.getParameter("added"))) { %>
                <p class="cart-notice" role="status">Product added to your cart.</p>
            <% } %>
            <% if ("1".equals(request.getParameter("removed"))) { %>
                <p class="cart-notice" role="status">Selected quantity removed from your cart.</p>
            <% } %>
            <% if (quantities.isEmpty()) { %>
                <p class="cart-empty">Your cart is empty.</p>
                <a class="cart-continue" href="./products.jsp">Browse Products</a>
            <% } else { %>
                <div class="cart-items-wrapper">
                    <table class="cart-table">
                        <thead>
                            <tr>
                                <th scope="col">Product</th>
                                <th scope="col">Price</th>
                                <th scope="col">Quantity</th>
                                <th scope="col">Subtotal</th>
                                <th scope="col">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Product product : products) {
                                Integer quantity = quantities.get(product.getId());
                                if (quantity != null) { %>
                                    <tr>
                                        <td>
                                            <div class="cart-product">
                                                <img src="<%= request.getContextPath() %>/<%= escapeHtml(product.getImagePath()) %>" alt="">
                                                <span><%= escapeHtml(product.getName()) %></span>
                                            </div>
                                        </td>
                                        <td><%= formatPrice(product.getPriceCents()) %></td>
                                        <td><%= quantity %></td>
                                        <td><%= formatPrice(Math.multiplyExact(product.getPriceCents(), quantity.longValue())) %></td>
                                        <td>
                                            <form class="cart-remove-form" action="./cart.jsp" method="post">
                                                <input type="hidden" name="action" value="remove">
                                                <input type="hidden" name="id" value="<%= escapeHtml(product.getId()) %>">
                                                <label class="cart-remove-label" for="remove-quantity-<%= escapeHtml(product.getId()) %>">Remove:</label>
                                                <input class="quantity-input cart-remove-quantity" id="remove-quantity-<%= escapeHtml(product.getId()) %>" type="number" name="quantity" min="1" max="<%= quantity %>" value="1" required>
                                                <button class="cart-remove-button" type="submit">Remove</button>
                                            </form>
                                        </td>
                                    </tr>
                                <% }
                            } %>
                        </tbody>
                    </table>
                </div>
                <div class="cart-summary">
                    <span>Total</span>
                    <strong><%= formatPrice(totalCents) %></strong>
                </div>
                <div class="cart-actions">
                    <a class="cart-continue" href="./products.jsp">Continue Shopping</a>
                    <a class="checkout-button" href="./checkout.jsp">Proceed to Checkout</a>
                </div>
            <% } %>
        </main>
        <jsp:include page="footer.jsp" />
    </body>
</html>
