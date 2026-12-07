<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,controllers.ProductsServlet.Product"%>
<%
    if (request.getAttribute("products") == null) {
        request.getRequestDispatcher("/products").forward(request, response);
        return;
    }
    List<Product> products = (List<Product>) request.getAttribute("products");
    boolean hasSearchQuery = Boolean.TRUE.equals(request.getAttribute("hasSearchQuery"));
    String searchQuery = (String) request.getAttribute("searchQuery");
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
        <title>Products | Furniture Store</title>
    </head>
    <body class="products-list-page">
        <jsp:include page="header.jsp" />
        <main class="products-page">
            <% if (hasSearchQuery) { %>
                <div class="search-results" aria-live="polite">
                    <p>Search results for <strong><%= searchQuery %></strong> (<%= products.size() %> found)</p>
                    <a href="./products">Clear search</a>
                </div>
            <% } %>
            <% if (products.isEmpty()) { %>
                <p class="search-empty">No products found. Try a different search.</p>
            <% } else { %>
                <section class="product-grid" aria-label="Products">
                    <% for (Product product : products) { %>
                        <article class="product-card">
                            <a class="product-card-link" href="./product-details?id=<%= Product.escapeHtml(product.getEncodedId()) %>" aria-label="View details for <%= Product.escapeHtml(product.getName()) %>">
                                <img src="<%= request.getContextPath() %>/<%= Product.escapeHtml(product.getImagePath()) %>" alt="<%= Product.escapeHtml(product.getName()) %>">
                                <div class="product-details">
                                    <h2><%= Product.escapeHtml(product.getName()) %></h2>
                                    <p><%= Product.escapeHtml(product.getDescription()) %></p>
                                    <span class="product-price"><%= product.getFormattedPrice() %></span>
                                </div>
                            </a>
                        </article>
                    <% } %>
                </section>
            <% } %>
        </main>
        <jsp:include page="footer.jsp" />
    </body>
</html>
