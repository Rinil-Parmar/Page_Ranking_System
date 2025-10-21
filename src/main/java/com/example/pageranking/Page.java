package com.example.pageranking;

import java.util.*;

/**
 * The Page class represents a webpage containing multiple products.
 * It maintains keyword frequencies, calculates rank based on search queries,
 * and sorts keywords using a heap sort algorithm.
 */
public class Page {

    // Name of the webpage
    private String pageName;

    // List of products on this page
    private List<Product> products;

    // Stores each keyword and its frequency count (sorted by keyword)
    private TreeMap<String, Integer> keywordFrequency;

    // The overall rank of the page based on search relevance
    private int rank;

    /**
     * Constructor to initialize a Page with its name.
     *
     * @param pageName The name of the page
     */
    public Page(String pageName) {
        this.pageName = pageName;
        this.products = new ArrayList<>();
        this.keywordFrequency = new TreeMap<>();
        this.rank = 0;
    }

    /**
     * Adds a product to the page and updates the keyword frequency.
     *
     * @param product The product to be added
     */
    public void addProduct(Product product) {
        products.add(product);
        updateKeywordFrequency(product);
    }

    /**
     * Updates keyword frequencies for each keyword in the added product.
     *
     * @param product The product whose keywords are added to the frequency map
     */
    private void updateKeywordFrequency(Product product) {
        List<String> keywords = product.getKeywords();
        for (String keyword : keywords) {
            if (!keyword.isEmpty()) {
                keywordFrequency.put(keyword,
                        keywordFrequency.getOrDefault(keyword, 0) + 1);
            }
        }
    }

    /**
     * Calculates the rank of the page based on a given search query.
     * Each keyword in the search query contributes to the page's rank
     * according to its frequency in the keyword map.
     *
     * @param searchQuery The user's search query string
     */
    public void calculateRank(String searchQuery) {
        String[] searchTerms = searchQuery.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ") // Remove special characters
                .split("\\s+"); // Split into words

        for (String term : searchTerms) {
            if (!term.isEmpty() && term.length() > 1) {
                int frequency = keywordFrequency.getOrDefault(term, 0);
                rank += frequency;
            }
        }
    }

    /** @return The rank of this page */
    public int getRank() {
        return rank;
    }

    /** @return The name of the page */
    public String getPageName() {
        return pageName;
    }

    /** @return The list of products on this page */
    public List<Product> getProducts() {
        return products;
    }

    /** @return The keyword frequency map */
    public TreeMap<String, Integer> getKeywordFrequency() {
        return keywordFrequency;
    }

    /**
     * Returns a list of keywords sorted by their frequency in descending order
     * using the heap sort algorithm.
     *
     * @return Sorted list of keyword-frequency entries
     */
    public List<Map.Entry<String, Integer>> getSortedKeywords() {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(keywordFrequency.entrySet());
        heapSort(entries);
        return entries;
    }

    /**
     * Performs heap sort on the list of keyword-frequency entries.
     *
     * @param list List of keyword-frequency pairs to sort
     */
    private void heapSort(List<Map.Entry<String, Integer>> list) {
        int n = list.size();

        // Build max heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(list, n, i);
        }

        // Extract elements one by one from heap
        for (int i = n - 1; i > 0; i--) {
            // Swap the root (largest) element with the last
            Map.Entry<String, Integer> temp = list.get(0);
            list.set(0, list.get(i));
            list.set(i, temp);

            // Heapify the reduced heap
            heapify(list, i, 0);
        }
    }

    /**
     * Maintains the heap property for the given subtree.
     *
     * @param list The list being heapified
     * @param n    The size of the heap
     * @param i    The index of the root of the subtree
     */
    private void heapify(List<Map.Entry<String, Integer>> list, int n, int i) {
        int largest = i;        // Initialize largest as root
        int left = 2 * i + 1;   // Left child index
        int right = 2 * i + 2;  // Right child index

        // Compare left child
        if (left < n && list.get(left).getValue() > list.get(largest).getValue()) {
            largest = left;
        }

        // Compare right child
        if (right < n && list.get(right).getValue() > list.get(largest).getValue()) {
            largest = right;
        }

        // Swap and recursively heapify if root is not largest
        if (largest != i) {
            Map.Entry<String, Integer> swap = list.get(i);
            list.set(i, list.get(largest));
            list.set(largest, swap);
            heapify(list, n, largest);
        }
    }

    /**
     * Searches for a specific keyword in this page's keyword frequency map.
     * Returns the frequency of the keyword, or 0 if not found.
     *
     * @param keyword The keyword to search for
     * @return The frequency of the keyword
     */
    public int searchKeyword(String keyword) {
        String normalizedKeyword = keyword.toLowerCase().replaceAll("[^a-z0-9]", "");
        return keywordFrequency.getOrDefault(normalizedKeyword, 0);
    }

    /**
     * Returns top N keywords by frequency.
     *
     * @param n Number of top keywords to return
     * @return List of top N keyword-frequency entries
     */
    public List<Map.Entry<String, Integer>> getTopKeywords(int n) {
        List<Map.Entry<String, Integer>> sorted = getSortedKeywords();
        List<Map.Entry<String, Integer>> topN = new ArrayList<>();

        int count = Math.min(n, sorted.size());
        for (int i = sorted.size() - 1; i >= sorted.size() - count && i >= 0; i--) {
            topN.add(sorted.get(i));
        }

        return topN;
    }

    /**
     * @return A readable string with the page name and rank
     */
    @Override
    public String toString() {
        return pageName + " (Rank: " + rank + ")";
    }
}