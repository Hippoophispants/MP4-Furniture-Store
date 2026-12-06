<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.io.IOException,java.util.LinkedHashMap,java.util.List,java.util.Locale,java.util.Map,java.util.UUID,controllers.LoginServlet,controllers.OrderConfirmation,controllers.Product,controllers.ProductCatalog,controllers.ShoppingCart"%>
<%@page import="javax.servlet.ServletException,javax.servlet.http.HttpServletRequest,javax.servlet.http.HttpServletResponse"%>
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

    private String parameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
%>
<%
    LoginServlet.preventBackCache(response);
    if (!LoginServlet.requireLogin(request, response, "checkout.jsp")) {
        return;
    }

    List<Product> products;
    try {
        products = ProductCatalog.load(application);
    } catch (IOException ex) {
        throw new ServletException("Unable to load the product catalog.", ex);
    }

    Map<String, Product> productsById = new LinkedHashMap<String, Product>();
    for (Product product : products) {
        productsById.put(product.getId(), product);
    }

    Object cartState = session.getAttribute("shoppingCart");
    ShoppingCart cart;
    if (cartState == null) {
        cart = new ShoppingCart();
    } else if (cartState instanceof ShoppingCart) {
        cart = (ShoppingCart) cartState;
    } else {
        throw new ServletException("Invalid shopping cart data in session.");
    }

    if ("POST".equalsIgnoreCase(request.getMethod())) {
        Map<String, Integer> quantities = cart.getQuantities();
        if (quantities.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Your cart is empty.");
            return;
        }

        Map<String, String> buyerDetails = new LinkedHashMap<String, String>();
        buyerDetails.put("name", parameter(request, "name"));
        buyerDetails.put("address", parameter(request, "address"));
        buyerDetails.put("phone", parameter(request, "phone"));
        buyerDetails.put("additionalInformation", parameter(request, "additionalInformation"));

        for (String key : new String[] {"name", "address", "phone"}) {
            if (buyerDetails.get(key).isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please complete all required buyer details.");
                return;
            }
        }

        long totalCents = 0;
        try {
            for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
                Product product = productsById.get(entry.getKey());
                if (product == null) {
                    throw new ServletException("The shopping cart contains an unknown product.");
                }
                totalCents = Math.addExact(totalCents,
                        Math.multiplyExact(product.getPriceCents(), entry.getValue().longValue()));
            }
        } catch (ArithmeticException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "The order total is too large.");
            return;
        }

        String orderNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        OrderConfirmation confirmation = new OrderConfirmation(orderNumber, buyerDetails, quantities, totalCents);
        session.setAttribute("orderConfirmation", confirmation);
        session.removeAttribute("shoppingCart");
        response.sendRedirect(request.getContextPath() + "/checkout.jsp?confirmed=1");
        return;
    }

    OrderConfirmation orderConfirmation = null;
    if ("1".equals(request.getParameter("confirmed"))) {
        Object confirmationState = session.getAttribute("orderConfirmation");
        if (confirmationState instanceof OrderConfirmation) {
            orderConfirmation = (OrderConfirmation) confirmationState;
            session.removeAttribute("orderConfirmation");
        }
    }

    Map<String, Integer> cartQuantities = cart.getQuantities();
    long cartTotalCents = 0;
    for (Map.Entry<String, Integer> entry : cartQuantities.entrySet()) {
        Product product = productsById.get(entry.getKey());
        if (product == null) {
            throw new ServletException("The shopping cart contains an unknown product.");
        }
        cartTotalCents = Math.addExact(cartTotalCents,
                Math.multiplyExact(product.getPriceCents(), entry.getValue().longValue()));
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
        <title>Checkout | Furniture Store</title>
    </head>
    <body class="checkout-screen">
        <jsp:include page="header.jsp" />
        <main class="checkout-layout">
            <% if (orderConfirmation != null) { %>
                <section class="checkout-confirmation" role="status">
                    <h1>Order confirmed</h1>
                    <p class="checkout-confirmation-number">Order reference: <strong><%= escapeHtml(orderConfirmation.getOrderNumber()) %></strong></p>
                    <p>Your order has been recorded in this session. No payment is processed.</p>
                    <dl class="checkout-confirmation-details">
                        <div><dt>Name</dt><dd><%= escapeHtml(orderConfirmation.getBuyerDetails().get("name")) %></dd></div>
                        <div><dt>Phone</dt><dd><%= escapeHtml(orderConfirmation.getBuyerDetails().get("phone")) %></dd></div>
                        <div><dt>Address</dt><dd><%= escapeHtml(orderConfirmation.getBuyerDetails().get("address")) %></dd></div>
                        <% if (!orderConfirmation.getBuyerDetails().get("additionalInformation").isEmpty()) { %>
                            <div><dt>Additional information</dt><dd><%= escapeHtml(orderConfirmation.getBuyerDetails().get("additionalInformation")) %></dd></div>
                        <% } %>
                    </dl>
                    <h2>Items</h2>
                    <ul class="checkout-items">
                        <% for (Map.Entry<String, Integer> entry : orderConfirmation.getQuantities().entrySet()) {
                            Product product = productsById.get(entry.getKey()); %>
                            <li>
                                <span><%= escapeHtml(product.getName()) %> × <%= entry.getValue() %></span>
                                <strong><%= formatPrice(Math.multiplyExact(product.getPriceCents(), entry.getValue().longValue())) %></strong>
                            </li>
                        <% } %>
                    </ul>
                    <p class="checkout-total"><span>Total</span><strong><%= formatPrice(orderConfirmation.getTotalCents()) %></strong></p>
                    <a class="cart-continue" href="./products.jsp">Continue shopping</a>
                </section>
            <% } else if (cartQuantities.isEmpty()) { %>
                <section class="checkout-empty">
                    <h1>Checkout</h1>
                    <p class="cart-empty">Your cart is empty.</p>
                    <a class="checkout-back" href="./products.jsp">Browse Products</a>
                </section>
            <% } else { %>
                <form class="checkout-page checkout-form" action="<%= request.getContextPath() %>/checkout.jsp" method="post">
                    <h1>Please enter your delivery details</h1>
                    <p class="checkout-intro">Delivery details will be used in the next step to find the best delivery and pickup options.</p>
                    <fieldset>
                        <legend class="checkout-visually-hidden">Buyer details</legend>
                        <div class="checkout-fields">
                            <label class="checkout-field" for="buyer-name">
                                <span>Full Name</span>
                                <input id="buyer-name" name="name" type="text" autocomplete="name" required>
                            </label>
                            <label class="checkout-field" for="buyer-phone">
                                <span>Phone</span>
                                <input id="buyer-phone" name="phone" type="tel" autocomplete="tel" required>
                            </label>
                            <label class="checkout-field" for="buyer-address">
                                <span>Address</span>
                                <input id="buyer-address" name="address" type="text" autocomplete="street-address" required>
                            </label>
                            <label class="checkout-field" for="buyer-additional">
                                <span>Additional Details</span>
                                <textarea id="buyer-additional" name="additionalInformation" rows="4"></textarea>
                            </label>
                        </div>
                    </fieldset>
                    <div class="checkout-actions">
                        <a class="checkout-back" href="./cart.jsp">Back to Cart</a>
                        <button class="checkout-place-order" type="submit">Place Order</button>
                    </div>
                </form>
                <aside class="checkout-order-summary" aria-label="Order summary">
                    <div class="checkout-total-price">
                        <h2>Total Price</h2>
                        <strong><%= formatPrice(cartTotalCents) %></strong>
                    </div>
                    <ul class="checkout-products">
                        <% for (Map.Entry<String, Integer> entry : cartQuantities.entrySet()) {
                            Product product = productsById.get(entry.getKey()); %>
                            <li class="checkout-product">
                                <img src="<%= request.getContextPath() %>/<%= escapeHtml(product.getImagePath()) %>"
                                     alt="<%= escapeHtml(product.getName()) %>">
                                <div class="checkout-product-details">
                                    <div class="checkout-product-heading">
                                        <h3><%= escapeHtml(product.getName()) %></h3>
                                        <strong><%= formatPrice(product.getPriceCents()) %></strong>
                                    </div>
                                    <p class="checkout-product-description"><%= escapeHtml(product.getDescription()) %></p>
                                    <p class="checkout-product-quantity">Quantity: <%= entry.getValue() %></p>
                                </div>
                            </li>
                        <% } %>
                    </ul>
                </aside>
            <% } %>
        </main>
        <jsp:include page="footer.jsp" />
    </body>
</html>