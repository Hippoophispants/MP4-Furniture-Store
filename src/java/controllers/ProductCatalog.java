package controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletContext;

public final class ProductCatalog {

    private static final String CATALOG_RESOURCE = "/assets/productdatabase/catalog.csv";
    private static final String EXPECTED_HEADER = "id,name,category,image,description,price";

    private ProductCatalog() {
    }

    public static List<ProductsServlet.Product> load(ServletContext context) throws IOException {
        InputStream input = context.getResourceAsStream(CATALOG_RESOURCE);

        List<ProductsServlet.Product> products = new ArrayList<ProductsServlet.Product>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String header = reader.readLine();

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() != 6) {
                        throw new IllegalArgumentException("Expected 6 columns but found " + fields.size());
                    }

                    String id = fields.get(0);
                    String name = fields.get(1);
                    String category = fields.get(2);
                    String imagePath = fields.get(3);
                    String description = fields.get(4);

                    long priceCents = new BigDecimal(fields.get(5))
                            .movePointRight(2)
                            .longValueExact();
                    products.add(new ProductsServlet.Product(id, name, category, imagePath, description, priceCents));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Invalid product catalog data on line " + lineNumber + ".", ex);
                }
            }
        }
        return products;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (character == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                fields.add(field.toString().trim());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted CSV field.");
        }
        fields.add(field.toString().trim());
        return fields;
    }
}
