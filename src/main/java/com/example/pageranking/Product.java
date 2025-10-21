package com.example.pageranking;

import java.util.*;

/**
 * The Product class represents an individual product with details such as
 * name, price, description, image, availability, and category.
 * It also provides functionality to extract meaningful keywords
 * for search and ranking purposes.
 */
public class Product {

    // Basic details of the product
    private String name;
    private String price;
    private String description;
    private String imageUrl;
    private String availability;
    private String category;

    /**
     * Constructor to initialize all product details.
     *
     * @param name          Product name
     * @param price         Product price
     * @param description   Product description
     * @param imageUrl      Product image URL
     * @param availability  Product availability status
     * @param category      Product category
     */
    public Product(String name, String price, String description, String imageUrl,
                   String availability, String category) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.availability = availability;
        this.category = category;
    }

    // Getter methods for all product attributes
    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getAvailability() {
        return availability;
    }

    public String getCategory() {
        return category;
    }

    /**
     * Extracts keywords from the product's name, description, and category.
     * - Converts text to lowercase
     * - Removes punctuation
     * - Splits text into words
     * - Excludes common stop words (like "the", "and", "of")
     * - Only includes words with more than one character
     *
     * @return List of meaningful keywords for the product
     */
    public List<String> getKeywords() {
        List<String> keywords = new ArrayList<>();

        // Common stop words to exclude from keyword list
        Set<String> stopWords = new HashSet<>(Arrays.asList(
                "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
                "of", "with", "by", "from", "as", "is", "was", "are", "been", "be",
                "have", "has", "had", "do", "does", "did", "will", "would", "should",
                "could", "may", "might", "must", "can", "no", "not", "only", "own",
                "same", "so", "than", "too", "very", "s", "t", "just", "don", "now",
                "d", "ll", "m", "o", "re", "ve", "y", "ain", "aren", "couldn", "didn",
                "doesn", "hadn", "hasn", "haven", "isn", "ma", "mightn", "mustn",
                "needn", "shan", "shouldn", "wasn", "weren", "won", "wouldn"
        ));

        // Extract keywords from product name
        if (name != null && !name.isEmpty()) {
            String[] words = name.toLowerCase()
                    .replaceAll("[^a-z0-9\\s]", " ") // Remove punctuation
                    .split("\\s+"); // Split by spaces
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        // Extract keywords from product description (if valid)
        if (description != null && !description.isEmpty()
                && !description.equals("No Description Available")) {
            String[] words = description.toLowerCase()
                    .replaceAll("[^a-z0-9\\s]", " ")
                    .split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        // Extract keywords from product category
        if (category != null && !category.isEmpty()) {
            String[] words = category.toLowerCase()
                    .replaceAll("[^a-z0-9\\s]", " ")
                    .split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        return keywords;
    }

    /**
     * Returns a simple string representation of the product.
     *
     * @return Product details in a readable format
     */
    @Override
    public String toString() {
        return "Product: " + name + " | Category: " + category + " | Price: " + price;
    }
}
