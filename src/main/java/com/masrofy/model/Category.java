package com.masrofy.model;

/**
 * Represents a spending category for transactions.
 * Present in SDS Class Diagram linked to Transaction (0..* to 1).
 * @author Team Coders
 * @version 1.0
 */
public class Category {

    private String categoryId;
    private String name;

    /**
     * Constructor for Category.
     * @param categoryId unique identifier
     * @param name category display name
     */
    public Category(String categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }

    // Getters
    public String getCategoryId() { return categoryId; }
    public String getName() { return name; }

    // Setter
    public void setName(String name) { this.name = name; }

    /**
     * Returns the emoji icon associated with this category.
     * Consistent with all screen emoji mappings.
     * @return emoji string
     */
    public String getEmoji() {
        if (name == null) return "💰";
        return switch (name.toLowerCase()) {
            case "food"          -> "🍕";
            case "transport"     -> "🚗";
            case "shopping"      -> "🛍️";
            case "health"        -> "💊";
            case "entertainment" -> "🎬";
            case "education"     -> "📚";
            case "housing"       -> "🏠";
            default              -> "💰";
        };
    }

    /**
     * Returns all default categories used across the application.
     * @return array of Category objects
     */
    public static Category[] getDefaultCategories() {
        return new Category[]{
                new Category("cat-1", "Food"),
                new Category("cat-2", "Transport"),
                new Category("cat-3", "Shopping"),
                new Category("cat-4", "Health"),
                new Category("cat-5", "Entertainment"),
                new Category("cat-6", "Education"),
                new Category("cat-7", "Housing"),
                new Category("cat-8", "Other")
        };
    }

    @Override
    public String toString() {
        return "Category{id=" + categoryId + ", name=" + name + "}";
    }
}