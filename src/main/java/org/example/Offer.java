package org.example;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Offer {
    String offerName;
    float discountPercentage;
    List<String> applicableProductName;

    public Offer(String offerName, float discountPercentage, List<String> applicableProductName) {
        this.offerName = offerName;
        this.discountPercentage = discountPercentage;
        this.applicableProductName = applicableProductName;
    }

    public static void readOffersFromFile(String filename, List<Offer> offers) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filename));
            for (int i = 0; i < lines.size(); i += 3) {
                String name = lines.get(i);
                float discount = Float.parseFloat(lines.get(i + 1));
                List<String> products = new ArrayList<>(Arrays.asList(lines.get(i + 2).split(",")));
                offers.add(new Offer(name, discount, products));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading offers from file: " + e.getMessage());
        }
    }

    public static void writeOfferToFile(String filename, Offer offer) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, true))) {
            writer.println(offer.offerName);
            writer.println(offer.discountPercentage);
            writer.println(String.join(",", offer.applicableProductName));
        } catch (IOException e) {
            System.err.println("Error writing offer to file: " + e.getMessage());
        }
    }

    public static Offer createNewOffer(List<Product> menu, Scanner scanner) {
       // System.out.println("--- Create New Offer ---");
        System.out.println("Enter offer name:");
        String offerName = scanner.nextLine();

        System.out.println("Enter discount percentage (e.g., 10 for 10%):");
        float discountPercentage;
        try {
            discountPercentage = Float.parseFloat(scanner.nextLine()) / 100.0f;
            if (discountPercentage < 0 || discountPercentage > 1) {
                System.out.println("Invalid discount percentage. Offer creation aborted.");
                return null;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Offer creation aborted.");
            return null;
        }

        System.out.println("Enter applicable products from the menu (type 'done' when finished):");
        List<String> selectedProducts = new ArrayList<>();
        while (true) {
            String productName = scanner.nextLine();
            if (productName.equalsIgnoreCase("done")) {
                break;
            }

            boolean found = menu.stream()
                    .anyMatch(p -> p.name.equalsIgnoreCase(productName));

            if (found) {
                selectedProducts.add(productName);
                System.out.println("Added: " + productName);
            } else {
                System.out.println("Product not found in menu. Please try again.");
            }
        }

        if (selectedProducts.isEmpty()) {
            System.out.println("No products selected. Offer creation aborted.");
            return null;
        }

        System.out.println("Offer '" + offerName + "' created successfully.");
        return new Offer(offerName, discountPercentage, selectedProducts);
    }

    public void printOfferDetails() {
        System.out.println("Offer: " + offerName + " (" + (discountPercentage * 100) + "% off on " + String.join(", ", applicableProductName) + ")");
    }
}
