<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,controllers.CartControllerServlet.CartItem,controllers.OrderConfirmationClass,controllers.ProductsServlet.Product"%>
<%
    if (!Boolean.TRUE.equals(request.getAttribute("checkoutReady"))) {
        request.getRequestDispatcher("/checkout").forward(request, response);
        return;
    }
    OrderConfirmationClass orderConfirmation = (OrderConfirmationClass) request.getAttribute("orderConfirmation");
    List<CartItem> confirmedItems = (List<CartItem>) request.getAttribute("confirmedItems");
    String formattedConfirmationTotal = (String) request.getAttribute("formattedConfirmationTotal");
    List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
    String formattedCartTotal = (String) request.getAttribute("formattedCartTotal");
    String savedName = (String) request.getAttribute("savedName");
    String savedPhone = (String) request.getAttribute("savedPhone");
    String savedAddress = (String) request.getAttribute("savedAddress");
    String savedAdditional = (String) request.getAttribute("savedAdditional");
    boolean detailsSaved = Boolean.TRUE.equals(request.getAttribute("detailsSaved"));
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
        <title>Checkout | Furniture Store</title>
    </head>
    <body class="checkout-screen">
        <jsp:include page="header.jsp" />
        <main class="checkout-layout">
            <% if (orderConfirmation != null) { %>
                <section class="checkout-confirmation" role="status">
                    <h1>Order confirmed</h1>
                    <p class="checkout-confirmation-number">Order reference: <strong><%= Product.escapeHtml(orderConfirmation.getOrderNumber()) %></strong></p>
                    <p>Your order has been recorded in this session. No payment is processed.</p>
                    <dl class="checkout-confirmation-details">
                        <div><dt>Name</dt><dd><%= Product.escapeHtml(orderConfirmation.getBuyerDetails().get("name")) %></dd></div>
                        <div><dt>Phone</dt><dd><%= Product.escapeHtml(orderConfirmation.getBuyerDetails().get("phone")) %></dd></div>
                        <div><dt>Address</dt><dd><%= Product.escapeHtml(orderConfirmation.getBuyerDetails().get("address")) %></dd></div>
                        <% if (!orderConfirmation.getBuyerDetails().get("additionalInformation").isEmpty()) { %>
                            <div><dt>Additional information</dt><dd><%= Product.escapeHtml(orderConfirmation.getBuyerDetails().get("additionalInformation")) %></dd></div>
                        <% } %>
                    </dl>
                    <h2>Items</h2>
                    <ul class="checkout-items">
                        <% for (CartItem item : confirmedItems) { %>
                            <li>
                                <span><%= Product.escapeHtml(item.getProduct().getName()) %> × <%= item.getQuantity() %></span>
                                <strong><%= item.getFormattedSubtotal() %></strong>
                            </li>
                        <% } %>
                    </ul>
                    <p class="checkout-total"><span>Total</span><strong><%= formattedConfirmationTotal %></strong></p>
                    <a class="cart-continue" href="./products">Continue shopping</a>
                </section>
            <% } else if (cartItems.isEmpty()) { %>
                <section class="checkout-empty">
                    <h1>Checkout</h1>
                    <p class="cart-empty">Your cart is empty.</p>
                    <a class="checkout-back" href="./products">Browse Products</a>
                </section>
            <% } else { %>
                <form class="checkout-page checkout-form" action="<%= request.getContextPath() %>/checkout" method="post">
                    <h1>Please enter your delivery details</h1>
                    <p class="checkout-intro">Delivery details will be used in the next step to find the best delivery and pickup options.</p>
                    <% if (detailsSaved) { %>
                        <p class="cart-notice" role="status">Your delivery details have been saved to your account.</p>
                    <% } %>
                    <fieldset>
                        <legend class="checkout-visually-hidden">Buyer details</legend>
                        <div class="checkout-fields">
                            <label class="checkout-field" for="buyer-name">
                                <span>Full Name</span>
                                <input id="buyer-name" name="name" type="text" autocomplete="name" value="<%= Product.escapeHtml(savedName) %>" required>
                            </label>
                            <label class="checkout-field" for="buyer-phone">
                                <span>Phone</span>
                                <input id="buyer-phone" name="phone" type="tel" autocomplete="tel" value="<%= Product.escapeHtml(savedPhone) %>" required>
                            </label>
                            <label class="checkout-field" for="buyer-address">
                                <span>Address</span>
                                <input id="buyer-address" name="address" type="text" autocomplete="street-address" value="<%= Product.escapeHtml(savedAddress) %>" required>
                            </label>
                            <label class="checkout-field" for="buyer-additional">
                                <span>Additional Details</span>
                                <textarea id="buyer-additional" name="additionalInformation" rows="4"><%= Product.escapeHtml(savedAdditional) %></textarea>
                            </label>
                        </div>
                    </fieldset>
                    <div class="checkout-actions">
                        <a class="checkout-back" href="./cart">Back to Cart</a>
                        <div class="checkout-submit-group">
                            <button class="checkout-save-details" type="submit" name="action" value="saveDetails" formnovalidate>Save Details</button>
                            <button class="checkout-place-order" type="submit" name="action" value="placeOrder">Place Order</button>
                        </div>
                    </div>
                </form>
                <aside class="checkout-order-summary" aria-label="Order summary">
                    <div class="checkout-total-price">
                        <h2>Total Price</h2>
                        <strong><%= formattedCartTotal %></strong>
                    </div>
                    <ul class="checkout-products">
                        <% for (CartItem item : cartItems) {
                            Product product = item.getProduct(); %>
                            <li class="checkout-product">
                                <img src="<%= request.getContextPath() %>/<%= Product.escapeHtml(product.getImagePath()) %>"
                                     alt="<%= Product.escapeHtml(product.getName()) %>">
                                <div class="checkout-product-details">
                                    <div class="checkout-product-heading">
                                        <h3><%= Product.escapeHtml(product.getName()) %></h3>
                                        <strong><%= product.getFormattedPrice() %></strong>
                                    </div>
                                    <p class="checkout-product-description"><%= Product.escapeHtml(product.getDescription()) %></p>
                                    <p class="checkout-product-quantity">Quantity: <%= item.getQuantity() %></p>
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
