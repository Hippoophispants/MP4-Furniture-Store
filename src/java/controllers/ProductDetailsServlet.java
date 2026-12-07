package controllers;

import java.io.IOException;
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

        ProductsServlet.Product selectedProduct = ProductCatalogClass.findById(getServletContext(), productId);
        if (selectedProduct == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
            return;
        }

        request.setAttribute("product", selectedProduct);
        request.getRequestDispatcher("/productdetails.jsp").forward(request, response);
    }
}
