package controllers;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Loads and filters the product catalog and forwards to products.jsp.
 */
public class ProductsServlet extends HttpServlet {

    public static class Product {

        private final String id;
        private final String name;
        private final String category;
        private final String imagePath;
        private final String description;
        private final double price;

        public Product(String id, String name, String category, String imagePath,
                String description, double price) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.imagePath = imagePath;
            this.description = description;
            this.price = price;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public String getImagePath() {
            return imagePath;
        }

        public String getDescription() {
            return description;
        }

        public double getPrice() {
            return price;
        }

        public String getFormattedPrice() {
            return formatPrice(price);
        }

        public String getEncodedId() {
            try {
                return URLEncoder.encode(id, "UTF-8");
            } catch (UnsupportedEncodingException ex) {
                throw new IllegalStateException("UTF-8 encoding is not available.", ex);
            }
        }

        public static String formatPrice(double price) {
            if (price % 1 == 0) {
                return String.format(Locale.US, "₱%,.0f", price);
            }
            return String.format(Locale.US, "₱%,.2f", price);
        }

        public static String escapeHtml(String value) {
            if (value == null) {
                return "";
            }
            return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);

        String searchQuery = request.getParameter("q");
        if (searchQuery == null) {
            searchQuery = "";
        }
        searchQuery = searchQuery.trim();

        List<Product> products = ProductCatalogClass.getProducts(getServletContext());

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

        request.setAttribute("products", products);
        request.setAttribute("searchQuery", Product.escapeHtml(searchQuery));
        request.setAttribute("hasSearchQuery", !searchQuery.isEmpty());
        request.getRequestDispatcher("/products.jsp").forward(request, response);
    }
}
