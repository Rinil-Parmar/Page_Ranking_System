package com.example.pageranking;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.util.*;

/**
 * The PageRankingSystem manages all pages (categories) and implements
 * the page ranking algorithm using heaps and sorting algorithms.
 */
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
     * Displays detailed search process and results.
     */
    public void search(String query) {
        System.out.println("Searching for: '" + query + "'");
        System.out.println("Processing search across all pages...");

        boolean foundAnyMatch = false;

        for (Page page : pages.values()) {
            int rankBefore = page.getRank();
            page.calculateRank(query);
            int rankAfter = page.getRank();
            int rankIncrease = rankAfter - rankBefore;

            if (rankIncrease > 0) {
                System.out.println("✓ " + page.getPageName() + ": " + rankIncrease + " matches found (Rank increased by " + rankIncrease + ")");
                foundAnyMatch = true;
            }
        }

        if (!foundAnyMatch) {
            System.out.println("No matches found for '" + query + "' in any page.");
        }

        System.out.println("Search completed!\n");
    }

    /**
     * Searches for a specific keyword across all pages.
     * Displays which pages contain the keyword and their frequencies.
     */
    public void searchKeyword(String keyword) {
        System.out.println("\n===== KEYWORD SEARCH RESULTS =====");
        System.out.println("Searching for keyword: '" + keyword + "'\n");

        boolean found = false;
        for (Page page : pages.values()) {
            int frequency = page.searchKeyword(keyword);
            if (frequency > 0) {
                System.out.println("- " + page.getPageName() + ": " + frequency + " occurrences");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No pages contain the keyword '" + keyword + "'");
        }
        System.out.println();
    }

    /**
     * Returns all pages sorted in descending order of rank.
     * Uses a custom QuickSort implementation (Requirement B).
     */
    public List<Page> getAllPagesSorted() {
        List<Page> allPages = new ArrayList<>(pages.values());
        quickSort(allPages, 0, allPages.size() - 1);
        return allPages;
    }

    /**
     * QuickSort algorithm to sort pages by rank (descending).
     * Time Complexity: O(n log n) average case
     */
    private void quickSort(List<Page> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }

    /**
     * Partition method for QuickSort.
     * Places pivot element in correct position.
     */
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
     * Returns top N ranked pages using a Max-Heap (Priority Queue).
     * This fulfills requirement: "Use a max-heap to keep track of highest-ranked pages"
     */
    public List<Page> getTopRankedPages(int count) {
        // PriorityQueue acts as a Max-Heap with custom comparator
        PriorityQueue<Page> maxHeap = new PriorityQueue<>((p1, p2) ->
                Integer.compare(p2.getRank(), p1.getRank()));

        // Add all pages to max-heap
        maxHeap.addAll(pages.values());

        List<Page> topPages = new ArrayList<>();
        for (int i = 0; i < count && !maxHeap.isEmpty(); i++) {
            Page page = maxHeap.poll();
            if (page.getRank() > 0) {
                topPages.add(page);
            }
        }
        return topPages;
    }

    /**
     * Displays top N highest-ranked pages with their keyword information.
     * Uses Max-Heap to retrieve top pages efficiently.
     */
    public void displayTopRankedPages(int count) {
        List<Page> topPages = getTopRankedPages(count);

        if (topPages.isEmpty()) {
            System.out.println("No pages have been ranked yet.\n");
            return;
        }

        System.out.println("===== TOP " + count + " RANKED PAGES =====");
        for (int i = 0; i < topPages.size(); i++) {
            Page page = topPages.get(i);
            System.out.println((i + 1) + ". " + page);
            System.out.println("   Top 5 Keywords:");
            List<Map.Entry<String, Integer>> topKeywords = page.getTopKeywords(5);
            for (Map.Entry<String, Integer> entry : topKeywords) {
                System.out.println("      - " + entry.getKey() + ": " + entry.getValue());
            }
            System.out.println();
        }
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

    /**
     * Displays all keywords across all pages sorted by total frequency.
     */
    public void displayAllKeywordsSorted() {
        Map<String, Integer> globalKeywords = new TreeMap<>();

        // Aggregate all keywords from all pages
        for (Page page : pages.values()) {
            for (Map.Entry<String, Integer> entry : page.getKeywordFrequency().entrySet()) {
                globalKeywords.put(entry.getKey(),
                        globalKeywords.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }

        // Sort using heap sort
        List<Map.Entry<String, Integer>> sortedKeywords = new ArrayList<>(globalKeywords.entrySet());
        heapSortGlobal(sortedKeywords);

        System.out.println("\n===== TOP 20 GLOBAL KEYWORDS =====");
        int count = Math.min(20, sortedKeywords.size());
        for (int i = sortedKeywords.size() - 1; i >= sortedKeywords.size() - count && i >= 0; i--) {
            Map.Entry<String, Integer> entry = sortedKeywords.get(i);
            System.out.println((sortedKeywords.size() - i) + ". " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();
    }

    private void heapSortGlobal(List<Map.Entry<String, Integer>> list) {
        int n = list.size();
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapifyGlobal(list, n, i);
        }
        for (int i = n - 1; i > 0; i--) {
            Map.Entry<String, Integer> temp = list.get(0);
            list.set(0, list.get(i));
            list.set(i, temp);
            heapifyGlobal(list, i, 0);
        }
    }

    private void heapifyGlobal(List<Map.Entry<String, Integer>> list, int n, int i) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < n && list.get(left).getValue() > list.get(largest).getValue()) {
            largest = left;
        }
        if (right < n && list.get(right).getValue() > list.get(largest).getValue()) {
            largest = right;
        }
        if (largest != i) {
            Map.Entry<String, Integer> swap = list.get(i);
            list.set(i, list.get(largest));
            list.set(largest, swap);
            heapifyGlobal(list, n, largest);
        }
    }
}