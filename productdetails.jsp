<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.io.IOException,java.util.List,java.util.Locale,controllers.LoginServlet,controllers.ProductCatalog,controllers.Product"%>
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
    String productId = request.getParameter("id");
    if (productId == null || productId.trim().isEmpty()) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A product ID is required.");
        return;
    }

    List<Product> products;
    try {
        products = ProductCatalog.load(application);
    } catch (IOException ex) {
        throw new ServletException("Unable to load the product catalog.", ex);
    }

    Product selectedProduct = null;
    for (Product product : products) {
        if (product.getId().equals(productId)) {
            selectedProduct = product;
            break;
        }
    }
    if (selectedProduct == null) {
        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
        return;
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
        <title><%= escapeHtml(selectedProduct.getName()) %> | Furniture Store</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />
        <main class="product-detail-page">
            <a class="product-detail-back" href="./products.jsp">Back to Products</a>
            <article class="product-detail">
                <img class="product-detail-image"
                     src="<%= request.getContextPath() %>/<%= escapeHtml(selectedProduct.getImagePath()) %>"
                     alt="<%= escapeHtml(selectedProduct.getName()) %>">
                <div class="product-detail-information">
                    <span class="product-detail-category"><%= escapeHtml(selectedProduct.getCategory()) %></span>
                    <h1><%= escapeHtml(selectedProduct.getName()) %></h1>
                    <p class="product-detail-description"><%= escapeHtml(selectedProduct.getDescription()) %></p>
                    <div class="product-detail-purchase">
                        <p class="product-detail-price"><%= formatPrice(selectedProduct.getPriceCents()) %></p>
                        <form class="add-to-cart-form" action="<%= request.getContextPath() %>/cart.jsp" method="post">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="id" value="<%= escapeHtml(selectedProduct.getId()) %>">
                            <label class="quantity-label" for="product-quantity">Quantity</label>
                            <input class="quantity-input" id="product-quantity" type="number" name="quantity" min="1" value="1" required>
                            <button class="add-to-cart-button" type="submit">Add to Cart</button>
                        </form>
                    </div>
                </div>
            </article>
        </main>
        <jsp:include page="footer.jsp" />
    </body>
</html>
