package com.example.pageranking;

import java.util.*;

public class Page {
    private String pageName;
    private List<Product> products;
    private TreeMap<String, Integer> keywordFrequency;
    private int rank;

    public Page(String pageName) {
        this.pageName = pageName;
        this.products = new ArrayList<>();
        this.keywordFrequency = new TreeMap<>();
        this.rank = 0;
    }

    public void addProduct(Product product) {
        products.add(product);
        updateKeywordFrequency(product);
    }

    private void updateKeywordFrequency(Product product) {
        List<String> keywords = product.getKeywords();
        for (String keyword : keywords) {
            if (!keyword.isEmpty()) {
                keywordFrequency.put(keyword, keywordFrequency.getOrDefault(keyword, 0) + 1);
            }
        }
    }

    public void calculateRank(String searchQuery) {
        String[] searchTerms = searchQuery.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
        for (String term : searchTerms) {
            if (!term.isEmpty() && term.length() > 1) {
                int frequency = keywordFrequency.getOrDefault(term, 0);
                rank += frequency;
            }
        }
    }

    public int getRank() {
        return rank;
    }

    public String getPageName() {
        return pageName;
    }

    public List<Product> getProducts() {
        return products;
    }

    public TreeMap<String, Integer> getKeywordFrequency() {
        return keywordFrequency;
    }

    public List<Map.Entry<String, Integer>> getSortedKeywords() {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(keywordFrequency.entrySet());
        heapSort(entries);
        return entries;
    }

    private void heapSort(List<Map.Entry<String, Integer>> list) {
        int n = list.size();
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(list, n, i);
        }
        for (int i = n - 1; i > 0; i--) {
            Map.Entry<String, Integer> temp = list.get(0);
            list.set(0, list.get(i));
            list.set(i, temp);
            heapify(list, i, 0);
        }
    }

    private void heapify(List<Map.Entry<String, Integer>> list, int n, int i) {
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
            heapify(list, n, largest);
        }
    }

    @Override
    public String toString() {
        return pageName + " (Rank: " + rank + ")";
    }
}