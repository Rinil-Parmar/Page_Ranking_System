package com.example.pageranking;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.util.*;

public class PageRankingSystem {
    private Map<String, Page> pages;
    private List<Product> allProducts;

    public PageRankingSystem() {
        pages = new LinkedHashMap<>();
        allProducts = new ArrayList<>();
    }

    public void loadProductsFromCSV(String filePath) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filePath);
             Reader reader = new InputStreamReader(is);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim())) {

            for (CSVRecord record : csvParser) {
                String name = record.get("Product Name");
                String price = record.get("Price");
                String description = record.get("Description");
                String imageUrl = record.get("Image URL");
                String availability = record.get("Availability");
                String category = record.get("Category");

                Product product = new Product(name, price, description, imageUrl, availability, category);
                allProducts.add(product);

                if (!pages.containsKey(category)) {
                    pages.put(category, new Page(category));
                }
                pages.get(category).addProduct(product);
            }
        } catch (Exception e) {
            System.err.println("Error loading CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void search(String query) {
        for (Page page : pages.values()) {
            page.calculateRank(query);
        }
    }

    public List<Page> getAllPagesSorted() {
        List<Page> allPages = new ArrayList<>(pages.values());
        quickSort(allPages, 0, allPages.size() - 1);
        return allPages;
    }

    private void quickSort(List<Page> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }

    private int partition(List<Page> list, int low, int high) {
        int pivot = list.get(high).getRank();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (list.get(j).getRank() >= pivot) {
                i++;
                Page temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }

        Page temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);

        return i + 1;
    }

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

    public void displayAllCategories() {
        System.out.println("\n===== AVAILABLE CATEGORIES =====");
        int i = 1;
        for (String category : pages.keySet()) {
            System.out.println(i++ + ". " + category + " (" + pages.get(category).getProducts().size() + " products)");
        }
        System.out.println();
    }
}