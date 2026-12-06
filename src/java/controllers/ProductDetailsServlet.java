package controllers;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Loads a single product by ID and forwards to productdetails.jsp.
 */
public class ProductDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        String productId = request.getParameter("id");
        if (productId == null || productId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A product ID is required.");
            return;
        }

        List<ProductsServlet.Product> products;
        try {
            products = ProductCatalog.load(getServletContext());
        } catch (IOException ex) {
            throw new ServletException("Unable to load the product catalog.", ex);
        }

        ProductsServlet.Product selectedProduct = null;
        for (ProductsServlet.Product product : products) {
            if (product.getId().equals(productId)) {
                selectedProduct = product;
                break;
            }
        }
        if (selectedProduct == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
            return;
        }

        request.setAttribute("product", selectedProduct);
        request.getRequestDispatcher("/productdetails.jsp").forward(request, response);
    }
}
