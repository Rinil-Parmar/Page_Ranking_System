package com.example.pageranking;

import java.util.*;

public class Product {
    private String name;
    private String price;
    private String description;
    private String imageUrl;
    private String availability;
    private String category;

    public Product(String name, String price, String description, String imageUrl, String availability, String category) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.availability = availability;
        this.category = category;
    }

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

    public List<String> getKeywords() {
        List<String> keywords = new ArrayList<>();
        Set<String> stopWords = new HashSet<>(Arrays.asList("a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with", "by", "from", "as", "is", "was", "are", "been", "be", "have", "has", "had", "do", "does", "did", "will", "would", "should", "could", "may", "might", "must", "can", "no", "not", "only", "own", "same", "so", "than", "too", "very", "s", "t", "just", "don", "now", "d", "ll", "m", "o", "re", "ve", "y", "ain", "aren", "couldn", "didn", "doesn", "hadn", "hasn", "haven", "isn", "ma", "mightn", "mustn", "needn", "shan", "shouldn", "wasn", "weren", "won", "wouldn"));

        if (name != null && !name.isEmpty()) {
            String[] words = name.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        if (description != null && !description.isEmpty() && !description.equals("No Description Available")) {
            String[] words = description.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        if (category != null && !category.isEmpty()) {
            String[] words = category.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 1) {
                    keywords.add(word);
                }
            }
        }

        return keywords;
    }

    @Override
    public String toString() {
        return "Product: " + name + " | Category: " + category + " | Price: " + price;
    }
}