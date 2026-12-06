<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.io.IOException,java.util.ArrayList,java.util.List,java.util.Locale,controllers.LoginServlet,controllers.ProductCatalog,controllers.Product"%>
<%@page import="javax.servlet.ServletException"%>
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

    private String encodeQueryParameter(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new IllegalStateException("UTF-8 encoding is not available.", ex);
        }
    }
%>
<%
    LoginServlet.preventBackCache(response);
    List<Product> products;
    String searchQuery = request.getParameter("q");
    if (searchQuery == null) {
        searchQuery = "";
    }
    searchQuery = searchQuery.trim();
    request.setAttribute("searchQuery", escapeHtml(searchQuery));

    try {
        products = ProductCatalog.load(application);
    } catch (IOException ex) {
        throw new ServletException("Unable to load the product catalog.", ex);
    }

    if (!searchQuery.isEmpty()) {
        String normalizedQuery = searchQuery.toLowerCase(Locale.ROOT);
        List<Product> matchingProducts = new ArrayList<Product>();
        for (Product product : products) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getCategory().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getDescription().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || product.getId().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                matchingProducts.add(product);
            }
        }
        products = matchingProducts;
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
        <title>Products | Furniture Store</title>
    </head>
    <body class="products-list-page">
        <jsp:include page="header.jsp" />
        <main class="products-page">
            <% if (!searchQuery.isEmpty()) { %>
                <div class="search-results" aria-live="polite">
                    <p>Search results for <strong><%= escapeHtml(searchQuery) %></strong> (<%= products.size() %> found)</p>
                    <a href="products.jsp">Clear search</a>
                </div>
            <% } %>
            <% if (products.isEmpty()) { %>
                <p class="search-empty">No products found. Try a different search.</p>
            <% } else { %>
                <section class="product-grid" aria-label="Products">
                    <% for (Product product : products) { %>
                        <article class="product-card">
                            <a class="product-card-link" href="productdetails.jsp?id=<%= escapeHtml(encodeQueryParameter(product.getId())) %>" aria-label="View details for <%= escapeHtml(product.getName()) %>">
                                <img src="<%= request.getContextPath() %>/<%= escapeHtml(product.getImagePath()) %>" alt="<%= escapeHtml(product.getName()) %>">
                                <div class="product-details">
                                    <h2><%= escapeHtml(product.getName()) %></h2>
                                    <p><%= escapeHtml(product.getDescription()) %></p>
                                    <span class="product-price"><%= formatPrice(product.getPriceCents()) %></span>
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