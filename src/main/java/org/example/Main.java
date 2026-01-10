package org.example;


/* SA DAU DELETE INAINTE DE FIECARE IMPORT*/

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import javafx.application.Application; // Necesar pentru referinta la GUI

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        // --- PASUL 0: Încărcare Configurare (Comun pentru ambele moduri) ---
        String restaurantName = "Restaurant Default";
        try {
            File configFile = new File("config.json");
            if (configFile.exists()) {
                AppConfig config = objectMapper.readValue(configFile, AppConfig.class);
                restaurantName = config.getRestaurantName();
                Order.globalVatRate = config.getVatRate() / 100.0f;
                System.out.println("Configurare încărcată: " + restaurantName + " (TVA: " + config.getVatRate() + "%)");
            }
        } catch (Exception e) {
            System.err.println("Atentie: Se folosește configurarea default.");
        }

        // --- PASUL 1: Selector Mod Rulare ---
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n==========================================");
        System.out.println("   BINE AI VENIT LA " + restaurantName.toUpperCase());
        System.out.println("==========================================");
        System.out.println("1. Mod CONSOLA");
        System.out.println("2. Mod GRAFIC");
        System.out.print("Alege modul de rulare (1 sau 2): ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            // Lansam Interfata Grafica
            System.out.println("Se porneste interfata grafica...");
            RestaurantApp.main(args);
        } else {
            // Lansam Modul Consola (Logica ta originala)
            runConsoleMode(restaurantName);
        }
    }

    // --- LOGICA ORIGINALA DIN ITERATIILE 1-4 ---
    public static void runConsoleMode(String restaurantName) {
        Scanner scanner = new Scanner(System.in);
        Menu meniu = new Menu();
        List<Offer> offers = new ArrayList<>();

        // Încărcare produse
        loadProductsFromFile("products.txt", meniu);

        // Încărcare oferte
        Offer.readOffersFromFile("offers.txt", offers);

        boolean running = true;
        while (running) {
            System.out.println("\n--- Meniul Restaurantului \"" + restaurantName + "\" ---");
            System.out.println("1. Afiseaza meniul");
            System.out.println("2. Preia o comanda");
            System.out.println("3. Creeaza o oferta speciala");
            System.out.println("4. Verifica daca exista produse mai scumpe de 100 RON");
            System.out.println("5. Afiseaza preparatele vegetariene (sortate alfabetic)");
            System.out.println("6. Calculeaza pretul mediu pentru categoria 'Desert'");
            System.out.println("7. Exporta meniul in JSON");
            System.out.println("8. Iesire");
            System.out.print("Alege o optiune: ");

            String opt = scanner.nextLine();

            switch (opt) {
                case "1":
                    meniu.printMenu();
                    System.out.println("\n--- Oferte Speciale ---");
                    for (Offer offer : offers) {
                        offer.printOfferDetails();
                    }
                    break;
                case "2":
                    Order currentOrder = Order.takeOrder(meniu.getAllProducts(), scanner);

                    // Selectarea strategiei de discount
                    DiscountStrategy strategy = (total, products) -> 0; // Implicit: niciun discount

                    System.out.println("Alege o oferta (sau apasa Enter pentru niciuna):");
                    for (int i = 0; i < offers.size(); i++) {
                        System.out.println((i + 1) + ". " + offers.get(i).offerName);
                    }
                    String offerChoice = scanner.nextLine();
                    try {
                        int offerIndex = Integer.parseInt(offerChoice) - 1;
                        if (offerIndex >= 0 && offerIndex < offers.size()) {
                            Offer selectedOffer = offers.get(offerIndex);
                            // Aici transformăm oferta ta într-o strategie
                            strategy = (total, products) -> {
                                float discountAmount = 0;
                                for (Map.Entry<Product, Integer> entry : products.entrySet()) {
                                    if (selectedOffer.applicableProductName.contains(entry.getKey().getName())) {
                                        discountAmount += entry.getKey().getPrice() * entry.getValue() * selectedOffer.discountPercentage;
                                    }
                                }
                                return discountAmount;
                            };
                            System.out.println("Oferta aplicata: " + selectedOffer.offerName);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Nicio oferta selectata.");
                    }

                    currentOrder.printOrderDetails(strategy);
                    break;
                case "3":
                    Offer newOffer = Offer.createNewOffer(meniu.getAllProducts(), scanner);
                    if (newOffer != null) {
                        offers.add(newOffer);
                    }
                    break;
                case "4":
                    boolean hasExpensive = meniu.hasDishPricierThan(100);
                    System.out.println(hasExpensive ? "DA, exista produse > 100 RON." : "NU, nu exista produse > 100 RON.");
                    if (hasExpensive) {
                        meniu.getDishesPricierThan(100).forEach(System.out::println);
                    }
                    break;
                case "5":
                    System.out.println("Produse vegetariene:");
                    meniu.getVegetarianDishesSorted().forEach(System.out::println);
                    break;
                case "6":
                    OptionalDouble avgPrice = meniu.getAveragePriceForCategory("Desert");
                    if (avgPrice.isPresent()) {
                        System.out.printf("Pretul mediu la Desert: %.2f RON%n", avgPrice.getAsDouble());
                    } else {
                        System.out.println("Nu exista produse in categoria Desert.");
                    }
                    break;
                case "7":
                    exportMenuToJson(meniu, "menu_export.json");
                    break;
                case "8":
                    running = false;
                    System.out.println("La revedere!");
                    break;
                default:
                    System.out.println("Optiune invalida!");
            }
        }
    }

    // --- METODE AUXILIARE (Păstrate exact cum erau) ---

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

    public static void exportMenuToJson(Menu menu, String filename) {
        try {
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

            // --- SCHIMBAREA ESTE AICI ---
            // În loc de simplul writeValue, folosim "writerFor" cu TypeReference.
            // Asta forțează Jackson să respecte adnotările @JsonTypeInfo din clasa Product
            // chiar și pentru o listă polimorfică.
            objectMapper.writerFor(new com.fasterxml.jackson.core.type.TypeReference<List<Product>>(){})
                    .writeValue(new File(filename), menu.getAllProducts());

            System.out.println("Meniul a fost exportat cu succes in: " + filename);
        } catch (IOException e) {
            System.err.println("Eroare la exportul meniului: " + e.getMessage());
        }
    }

}