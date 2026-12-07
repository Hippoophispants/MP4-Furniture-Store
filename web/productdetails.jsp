<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="controllers.ProductsServlet.Product"%>
<%
    Product selectedProduct = (Product) request.getAttribute("product");
    if (selectedProduct == null) {
        request.getRequestDispatcher("/product-details").forward(request, response);
        return;
    }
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
        <title><%= Product.escapeHtml(selectedProduct.getName()) %> | Furniture Store</title>
    </head>
    <body class="product-detail-screen">
        <jsp:include page="header.jsp" />
        <main class="product-detail-page">
            <a class="product-detail-back" href="./products">Back to Products</a>
            <article class="product-detail">
                <img class="product-detail-image"
                     src="<%= request.getContextPath() %>/<%= Product.escapeHtml(selectedProduct.getImagePath()) %>"
                     alt="<%= Product.escapeHtml(selectedProduct.getName()) %>">
                <div class="product-detail-information">
                    <span class="product-detail-category"><%= Product.escapeHtml(selectedProduct.getCategory()) %></span>
                    <h1><%= Product.escapeHtml(selectedProduct.getName()) %></h1>
                    <p class="product-detail-description"><%= Product.escapeHtml(selectedProduct.getDescription()) %></p>
                    <div class="product-detail-purchase">
                        <p class="product-detail-price"><%= selectedProduct.getFormattedPrice() %></p>
                        <form class="add-to-cart-form" action="<%= request.getContextPath() %>/cart" method="post">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="id" value="<%= Product.escapeHtml(selectedProduct.getId()) %>">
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
