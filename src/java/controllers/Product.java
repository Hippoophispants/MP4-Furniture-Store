package controllers;

public class Product {

    private final String id;
    private final String name;
    private final String category;
    private final String imagePath;
    private final String description;
    private final long priceCents;

    public Product(String id, String name, String category, String imagePath,
            String description, long priceCents) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.imagePath = imagePath;
        this.description = description;
        this.priceCents = priceCents;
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

    public long getPriceCents() {
        return priceCents;
    }
}
