package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        RestaurantApp.main(args);
    }

    public static AppConfig loadConfiguration() {
        try {
            File configFile = new File("config.json");
            if (configFile.exists()) {
                return objectMapper.readValue(configFile, AppConfig.class);
            }
        } catch (Exception e) {
            System.err.println("Error loading config: " + e.getMessage());
        }
        return new AppConfig("Restaurant Default", 9.0f);
    }

    public static void loadProductsFromFile(String filename, Menu meniu) {
        try (Scanner fileScanner = new Scanner(new File(filename))) {
            while (fileScanner.hasNextLine()) {
                String name = fileScanner.nextLine();
                if (!fileScanner.hasNextLine()) break;
                String priceLine = fileScanner.nextLine();
                if (!fileScanner.hasNextLine()) break;
                String quantityLine = fileScanner.nextLine();
                if (!fileScanner.hasNextLine()) break;
                String category = fileScanner.nextLine();

                try {
                    float price = Float.parseFloat(priceLine.trim());
                    String cleanedQuantity = quantityLine.trim().toLowerCase();

                    if (cleanedQuantity.endsWith("ml")) {
                        String numberPart = cleanedQuantity.substring(0, cleanedQuantity.length() - 2).trim();
                        meniu.addProduct(new Drink(category, name, price, Float.parseFloat(numberPart)));
                    } else if (cleanedQuantity.endsWith("g")) {
                        if (!fileScanner.hasNextLine()) break;
                        boolean isVegetarian = Boolean.parseBoolean(fileScanner.nextLine().trim());
                        String numberPart = cleanedQuantity.substring(0, cleanedQuantity.length() - 1).trim();
                        meniu.addProduct(new Food(category, name, price, Float.parseFloat(numberPart), isVegetarian));
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing data for product: " + name);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Products file not found: " + filename);
        }
    }
}