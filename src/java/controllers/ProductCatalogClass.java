package controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletContext;

public class ProductCatalogClass {

    public static final String CATALOG_ATTR = "productCatalog";
    private static final String CATALOG_RESOURCE = "/assets/productdatabase/catalog.csv";

    public static List<ProductsServlet.Product> load(ServletContext context) throws IOException {
        InputStream input = context.getResourceAsStream(CATALOG_RESOURCE);
        if (input == null) {
            throw new IOException("Product catalog not found: " + CATALOG_RESOURCE);
        }
        List<ProductsServlet.Product> products = new ArrayList<ProductsServlet.Product>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            reader.readLine(); // skip CSV header row

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split(",");
                if (fields.length != 6) {
                    continue;
                }

                String id = fields[0].trim();
                String name = fields[1].trim();
                String category = fields[2].trim();
                String imagePath = fields[3].trim();
                String description = fields[4].replace("\"", "").trim();
                double price = Double.parseDouble(fields[5].trim());

                products.add(new ProductsServlet.Product(id, name, category, imagePath, description, price));
            }
        }
        context.setAttribute(CATALOG_ATTR, products);
        return products;
    }

    @SuppressWarnings("unchecked")
    public static List<ProductsServlet.Product> getProducts(ServletContext context) {
        List<ProductsServlet.Product> products = (List<ProductsServlet.Product>) context.getAttribute(CATALOG_ATTR);
        if (products == null) {
            try {
                products = load(context);
            } catch (IOException ex) {
                return new ArrayList<ProductsServlet.Product>();
            }
        }
        return products;
    }

    public static ProductsServlet.Product findById(ServletContext context, String productId) {
        if (productId == null) {
            return null;
        }
        for (ProductsServlet.Product product : getProducts(context)) {
            if (product.getId().equals(productId)) {
                return product;
            }
        }
        return null;
    }
}
