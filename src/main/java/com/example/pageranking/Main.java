package com.example.pageranking;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PageRankingSystem system = new PageRankingSystem();

        System.out.println("===== PAGE RANKING SYSTEM =====");
        System.out.println("Loading products from CSV...");
        system.loadProductsFromCSV("products.csv");
        System.out.println("Products loaded successfully!");

        system.displayAllCategories();

        Scanner scanner = new Scanner(System.in);

        System.out.println("You can search by product name or category name.");
        System.out.println("Each search will accumulate and increase the page ranking.");
        System.out.println("Type 'exit' to finish searching and see results.\n");

        while (true) {
            System.out.print("Enter search query (or 'exit' to finish): ");
            String query = scanner.nextLine().trim();

            if (query.equalsIgnoreCase("exit")) {
                break;
            }

            if (query.isEmpty()) {
                System.out.println("Please enter a valid search query.\n");
                continue;
            }

            system.search(query);
            System.out.println("Search performed for: '" + query + "'\n");
        }

        System.out.println("\n===== SEARCH COMPLETE =====");
        System.out.println("Displaying final rankings of all pages...\n");

        system.displayAllPagesRanked();

        scanner.close();
        System.out.println("\nThank you for using the Page Ranking System!");
    }
}