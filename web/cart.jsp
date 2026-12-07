<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,controllers.CartControllerServlet.CartItem,controllers.ProductsServlet.Product"%>
<%
    if (request.getAttribute("cartItems") == null) {
        request.getRequestDispatcher("/cart").forward(request, response);
        return;
    }
    List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
    String formattedTotal = (String) request.getAttribute("formattedTotal");
    boolean isLoggedIn = Boolean.TRUE.equals(request.getAttribute("isLoggedIn"));
%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" href="./styles/base.css">
        <link rel="stylesheet" href="./styles/header.css">
        <link rel="stylesheet" href="./styles/footer.css">
        <link rel="stylesheet" href="./styles/products.css">
        <title>Your Cart | Furniture Store</title>
    </head>
    <body class="cart-screen">
        <jsp:include page="header.jsp" />
        <main class="cart-page">
            <h1>Your Cart</h1>
            <% if ("1".equals(request.getParameter("added"))) { %>
                <p class="cart-notice" role="status">Product added to your cart.</p>
            <% } %>
            <% if ("1".equals(request.getParameter("updated"))) { %>
                <p class="cart-notice" role="status">Cart quantity updated.</p>
            <% } %>
            <% if ("1".equals(request.getParameter("removed"))) { %>
                <p class="cart-notice" role="status">Item removed from your cart.</p>
            <% } %>
            <% if (cartItems.isEmpty()) { %>
                <p class="cart-empty">Your cart is empty.</p>
                <a class="cart-continue" href="./products">Browse Products</a>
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
                            <% for (CartItem item : cartItems) {
                                Product product = item.getProduct(); %>
                                <tr>
                                    <td>
                                        <div class="cart-product">
                                            <img src="<%= request.getContextPath() %>/<%= Product.escapeHtml(product.getImagePath()) %>" alt="">
                                            <span><%= Product.escapeHtml(product.getName()) %></span>
                                        </div>
                                    </td>
                                    <td><%= product.getFormattedPrice() %></td>
                                    <td>
                                        <form class="cart-quantity-form" action="./cart" method="post">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="id" value="<%= Product.escapeHtml(product.getId()) %>">
                                            <input class="quantity-input cart-quantity-input" id="quantity-<%= Product.escapeHtml(product.getId()) %>" type="number" name="quantity" min="1" value="<%= item.getQuantity() %>" aria-label="Quantity for <%= Product.escapeHtml(product.getName()) %>" required>
                                        </form>
                                    </td>
                                    <td><%= item.getFormattedSubtotal() %></td>
                                    <td>
                                        <form class="cart-remove-form" action="./cart" method="post">
                                            <input type="hidden" name="action" value="remove">
                                            <input type="hidden" name="id" value="<%= Product.escapeHtml(product.getId()) %>">
                                            <button class="cart-remove-button" type="submit">Remove</button>
                                        </form>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
                <div class="cart-summary">
                    <span>Total</span>
                    <strong><%= formattedTotal %></strong>
                </div>
                <% if (!isLoggedIn) { %>
                    <p class="cart-guest-note">Browsing as <strong>Guest</strong>. Please sign in as a customer at checkout to place your order (your cart items will be preserved).</p>
                <% } %>
                <div class="cart-actions">
                    <a class="cart-continue" href="./products">Continue Shopping</a>
                    <a class="checkout-button" href="./checkout">Proceed to Checkout</a>
                </div>
            <% } %>
        </main>
        <jsp:include page="footer.jsp" />
        <script>
            document.querySelectorAll(".cart-quantity-input").forEach(function (input) {
                input.addEventListener("change", function () {
                    var qty = parseInt(input.value, 10);
                    if (isNaN(qty) || qty < 1) {
                        input.value = input.defaultValue;
                        return;
                    }
                    input.value = qty;
                    input.form.submit();
                });
            });
        </script>
    </body>
</html>
