package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OfferService {
    // Flag-uri controlate de Manager
    public static boolean happyHourActive = true;
    public static boolean mealDealActive = true;
    public static boolean partyPackActive = true;

    public List<OrderItem> calculateDiscounts(List<OrderItem> items) {
        List<OrderItem> discounts = new ArrayList<>();

        // Extragem produsele din liniile de comanda (expandam cantitatile pentru calcul usor)
        // Daca am 2 x Cola, o sa lucrez cu o lista cu doua obiecte Cola
        List<Product> allProducts = new ArrayList<>();
        for (OrderItem item : items) {
            if (item.getProduct() != null) { // Ignoram liniile care sunt deja reduceri
                for (int i = 0; i < item.getQuantity(); i++) {
                    allProducts.add(item.getProduct());
                }
            }
        }

        // 1. HAPPY HOUR: A doua bautura la jumatate de pret
        if (happyHourActive) {
            List<Product> drinks = allProducts.stream()
                    .filter(p -> p instanceof Drink)
                    .sorted(Comparator.comparingDouble(Product::getPrice)) // Sortam crescator
                    .collect(Collectors.toList());

            // Aplicam reducere la fiecare al doilea produs (cel mai ieftin)
            for (int i = 0; i < drinks.size(); i++) {
                if (i % 2 == 1) { // 0 e intreg, 1 e redus...
                    // Din pacate logica "la fiecare a doua" se aplica de obicei la perechi.
                    // Simplificare: luam jumatate din bauturi (cele mai ieftine) si le reducem 50%
                    // Dar cerinta zice "Fiecare a doua".
                }
            }
            // Implementare robusta "Every 2nd drink":
            // Luam perechi. Sortam bauturile.
            // Strategie: Cea mai ieftina bautura din fiecare pereche de 2 primeste 50%.
            int pairs = drinks.size() / 2;
            for (int i = 0; i < pairs; i++) {
                Product target = drinks.get(i); // Luam bauturile ieftine
                float discountVal = -(target.getPrice() * 0.5f);
                discounts.add(new OrderItem("Happy Hour (" + target.getName() + ")", discountVal));
            }
        }

        // 2. PARTY PACK: 4 Pizza -> 1 Gratis (cea mai ieftina)
        if (partyPackActive) {
            List<Product> pizzas = allProducts.stream()
                    .filter(p -> p.getCategory().equalsIgnoreCase("Pizza"))
                    .sorted(Comparator.comparingDouble(Product::getPrice))
                    .collect(Collectors.toList());

            int freePizzas = pizzas.size() / 4;
            for (int i = 0; i < freePizzas; i++) {
                Product target = pizzas.get(i); // Cea mai ieftina
                discounts.add(new OrderItem("Party Pack (Free " + target.getName() + ")", -target.getPrice()));
            }
        }

        // 3. MEAL DEAL: Pizza + Desert -> Desert -25%
        if (mealDealActive) {
            boolean hasPizza = allProducts.stream().anyMatch(p -> p.getCategory().equalsIgnoreCase("Pizza"));

            if (hasPizza) {
                // Cautam cel mai ieftin desert
                Product cheapestDessert = allProducts.stream()
                        .filter(p -> p.getCategory().equalsIgnoreCase("Desert") || p.getCategory().equalsIgnoreCase("Dessert"))
                        .min(Comparator.comparingDouble(Product::getPrice))
                        .orElse(null);

                if (cheapestDessert != null) {
                    float discountVal = -(cheapestDessert.getPrice() * 0.25f);
                    discounts.add(new OrderItem("Meal Deal (" + cheapestDessert.getName() + ")", discountVal));
                }
            }
        }

        return discounts;
    }
}