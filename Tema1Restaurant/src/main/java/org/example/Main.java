package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {

        String restaurantName = "Restaurant Default";

        try {
            File configFile = new File("config.json");
            if (!configFile.exists()) {
                throw new FileNotFoundException("Fișierul config.json nu a fost găsit.");
            }

            AppConfig config = objectMapper.readValue(configFile, AppConfig.class);

            restaurantName = config.getRestaurantName();
            Order.globalVatRate = config.getVatRate() / 100.0f;

            System.out.println("Configurare încărcată cu succes pentru: " + restaurantName);
            System.out.println("Cota TVA setată la: " + (config.getVatRate()) + "%");

        } catch (FileNotFoundException e) {
            System.err.println("⚠ ATENȚIE: Fișierul de configurare lipsește. Se folosesc setările implicite.");
        } catch (IOException e) {
            System.err.println("⚠ EROARE CRITICĂ: Fișierul config.json este corupt sau are un format invalid.");
        } catch (Exception e) {
            System.err.println("⚠ A apărut o eroare neașteptată la pornire: " + e.getMessage());
        }


        Menu meniu = new Menu();
        readProductsFromFile("products.txt", meniu);


        Pizza margherita = new Pizza.Builder("Margherita", 35.0f, 500f, true, "Thin", "Tomato")
                .addTopping("Extra Mozzarella")
                .build();
        meniu.addProduct(margherita);

        Pizza controversialPizza = new Pizza.Builder("Hawaiian Special", 45.0f, 550f, false, "Thick", "BBQ")
                .addTopping("Salami")
                .addTopping("Pineapple")
                .addTopping("Corn")
                .build();
        meniu.addProduct(controversialPizza);

        Scanner scanner = new Scanner(System.in);
        List<Offer> existingOffers = new ArrayList<>();
        Offer.readOffersFromFile("offers.txt", existingOffers);

        while (true) {
            printMenuOptions(restaurantName);
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("close")) {
                System.out.println("Closing the application.");
                break;
            }

            try {
                int choice = Integer.parseInt(input);
                switch (choice) {
                    case 1:
                        System.out.println("\n--- MENIU " + restaurantName.toUpperCase() + " ---");
                        meniu.printMenu();
                        break;
                    case 2:
                        System.out.println("\n--- OFERTE RESTAURANT ---");
                        if (existingOffers.isEmpty()) {
                            System.out.println("No offers available at the moment.");
                        } else {
                            existingOffers.forEach(Offer::printOfferDetails);
                        }
                        break;
                    case 3:
                        System.out.println("\n--- CREATE NEW OFFER ---");
                        Offer newOffer = Offer.createNewOffer(meniu.getAllProducts(), scanner);
                        if (newOffer != null) {
                            Offer.writeOfferToFile("offers.txt", newOffer);
                            existingOffers.add(newOffer);
                            System.out.println("New offer created successfully!");
                        }
                        break;
                    case 4:
                        handleOrder(meniu, existingOffers, scanner);
                        break;
                    case 5:
                        System.out.println("\n--- VEGETARIAN DISHES (SORTED) ---");
                        List<Product> vegetarianDishes = meniu.getVegetarianDishesSorted();
                        if (vegetarianDishes.isEmpty()) {
                            System.out.println("No vegetarian dishes available.");
                        } else {
                            vegetarianDishes.forEach(System.out::println);
                        }
                        break;
                    case 6:
                        System.out.println("\nEnter category to get average price (e.g., Desert, Pizza, Drink):");
                        String category = scanner.nextLine();
                        meniu.getAveragePriceForCategory(category).ifPresentOrElse(
                                avg -> System.out.printf("The average price for %s is %.2f RON%n", category, avg),
                                () -> System.out.printf("No products found for category '%s'.%n", category)
                        );
                        break;
                    case 7:
                        System.out.println("\n--- DISHES OVER 100 RON ---");
                        List<Product> expensiveDishes = meniu.getDishesPricierThan(100);
                        if (!expensiveDishes.isEmpty()) {
                            System.out.println("The following dishes are more expensive than 100 RON:");
                            expensiveDishes.forEach(System.out::println);
                        } else {
                            System.out.println("No dish is more expensive than 100 RON.");
                        }
                        break;

                    case 8:
                        exportMenuToJson(meniu);
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number or 'close'.");
            }
        }
        scanner.close();
    }


    private static void exportMenuToJson(Menu meniu) {
        System.out.println("Se exportă meniul în 'menu_export.json'...");


        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            objectMapper.writeValue(new File("menu_export.json"), meniu.getAllProducts());
            System.out.println("✅ Export realizat cu succes! Verificați fișierul 'menu_export.json'.");
        } catch (IOException e) {
            System.err.println("❌ Eroare la scrierea fișierului JSON: " + e.getMessage());
        }
    }

    private static void printMenuOptions(String restaurantName) {
        System.out.println("\n--- " + restaurantName.toUpperCase() + " MANAGEMENT ---");
        System.out.println("Please choose an option:");
        System.out.println("1. Display the entire menu");
        System.out.println("2. Display existing offers");
        System.out.println("3. Create a new offer");
        System.out.println("4. Take an order");
        System.out.println("5. Display vegetarian dishes (sorted)");
        System.out.println("6. Display average price for a category");
        System.out.println("7. Display dishes over 100 RON");
        System.out.println("8. EXPORT MENU TO JSON (NEW)");
        System.out.println("Type 'close' to exit.");
        System.out.print("Your choice: ");
    }

    private static void handleOrder(Menu meniu, List<Offer> existingOffers, Scanner scanner) {
        Order myOrder = Order.takeOrder(meniu.getAllProducts(), scanner);

        if (myOrder.orderProducts.isEmpty()) {
            System.out.println("Order is empty.");
            return;
        }

        DiscountStrategy discountStrategy = (subtotal, products) -> subtotal;

        List<Offer> applicableOffers = existingOffers.stream()
                .filter(offer -> myOrder.orderProducts.keySet().stream()
                        .anyMatch(p -> offer.applicableProductName.contains(p.name)))
                .collect(Collectors.toList());

        if (!applicableOffers.isEmpty()) {
            System.out.println("\nApplicable offers for your order:");
            applicableOffers.forEach(offer -> System.out.println("- " + offer.offerName));
            System.out.println("Enter the name of the offer to apply, or type 'none' for no discount:");

            String chosenOfferName = scanner.nextLine();
            Offer chosenOffer = applicableOffers.stream()
                    .filter(o -> o.offerName.equalsIgnoreCase(chosenOfferName))
                    .findFirst()
                    .orElse(null);

            if (chosenOffer != null) {
                System.out.println("\nApplying offer: " + chosenOffer.offerName);
                discountStrategy = (subtotal, products) -> {
                    float nonDiscountedValue = 0f;
                    float discountedValue = 0f;

                    for (Map.Entry<Product, Integer> entry : products.entrySet()) {
                        if (chosenOffer.applicableProductName.contains(entry.getKey().name)) {
                            discountedValue += entry.getKey().price * entry.getValue();
                        } else {
                            nonDiscountedValue += entry.getKey().price * entry.getValue();
                        }
                    }
                    return nonDiscountedValue + (discountedValue * (1 - chosenOffer.discountPercentage));
                };
            } else if (!"none".equalsIgnoreCase(chosenOfferName)) {
                System.out.println("\nInvalid offer name. Proceeding without discount.");
            } else {
                System.out.println("\nProceeding without discount.");
            }
        }

        myOrder.printOrderDetails(discountStrategy);
    }

    private static void readProductsFromFile(String filename, Menu meniu) {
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