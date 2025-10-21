package com.example.pageranking;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.util.*;

public class PageRankingSystem {
    // Stores all pages (key: category, value: Page object)
    private Map<String, Page> pages;
    // List to store all products loaded from CSV
    private List<Product> allProducts;

    // Constructor initializes data structures
    public PageRankingSystem() {
        pages = new LinkedHashMap<>();
        allProducts = new ArrayList<>();
    }

    /**
     * Loads product data from a CSV file in the resources folder.
     * Each record is converted into a Product object and added
     * to its respective category (Page).
     */
    public void loadProductsFromCSV(String filePath) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filePath);
             Reader reader = new InputStreamReader(is);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withIgnoreHeaderCase()
                     .withTrim())) {

            // Loop through each record (row) in the CSV
            for (CSVRecord record : csvParser) {
                String name = record.get("Product Name");
                String price = record.get("Price");
                String description = record.get("Description");
                String imageUrl = record.get("Image URL");
                String availability = record.get("Availability");
                String category = record.get("Category");

                // Create a new Product object
                Product product = new Product(name, price, description, imageUrl, availability, category);
                allProducts.add(product);

                // Create new Page (category) if not already added
                if (!pages.containsKey(category)) {
                    pages.put(category, new Page(category));
                }

                // Add product to that category page
                pages.get(category).addProduct(product);
            }
        } catch (Exception e) {
            System.err.println("Error loading CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Searches through all pages and calculates ranking
     * based on how relevant the page is to the query.
     */
    public void search(String query) {
        for (Page page : pages.values()) {
            page.calculateRank(query);
        }
    }

    /**
     * Returns all pages sorted in descending order of rank.
     * Uses a custom QuickSort implementation.
     */
    public List<Page> getAllPagesSorted() {
        List<Page> allPages = new ArrayList<>(pages.values());
        quickSort(allPages, 0, allPages.size() - 1);
        return allPages;
    }

    // QuickSort algorithm to sort pages by rank (descending)
    private void quickSort(List<Page> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }

    // Partition method for QuickSort
    private int partition(List<Page> list, int low, int high) {
        int pivot = list.get(high).getRank(); // pivot rank
        int i = low - 1;

        for (int j = low; j < high; j++) {
            // Sort in descending order
            if (list.get(j).getRank() >= pivot) {
                i++;
                Page temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }

        // Place pivot element in correct position
        Page temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);

        return i + 1;
    }

    /**
     * Displays all pages ranked by their calculated rank.
     * Includes summary of ranked and unranked pages.
     */
    public void displayAllPagesRanked() {
        List<Page> allPages = getAllPagesSorted();

        System.out.println("===== ALL PAGES RANKED =====");
        System.out.println("Total Pages: " + allPages.size());
        System.out.println("===============================\n");

        for (int i = 0; i < allPages.size(); i++) {
            Page page = allPages.get(i);
            System.out.println((i + 1) + ". " + page);
        }

        System.out.println("\n===============================");
        System.out.println("Ranking Summary:");
        int rankedPages = 0;
        for (Page page : allPages) {
            if (page.getRank() > 0) {
                rankedPages++;
            }
        }
        System.out.println("Pages with ranking > 0: " + rankedPages);
        System.out.println("Pages with ranking = 0: " + (allPages.size() - rankedPages));
    }

    /**
     * Displays all categories available in the system
     * along with the number of products in each.
     */
    public void displayAllCategories() {
        System.out.println("\n===== AVAILABLE CATEGORIES =====");
        int i = 1;
        for (String category : pages.keySet()) {
            System.out.println(i++ + ". " + category + " (" + pages.get(category).getProducts().size() + " products)");
        }
        System.out.println();
    }
}
