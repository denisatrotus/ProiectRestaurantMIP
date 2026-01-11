package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OfferService {

    public static boolean happyHourActive = true;
    public static boolean mealDealActive = true;
    public static boolean partyPackActive = true;

    public List<OrderItem> calculateDiscounts(List<OrderItem> items) {
        List<OrderItem> discounts = new ArrayList<>();


        List<Product> allProducts = new ArrayList<>();
        for (OrderItem item : items) {
            if (item.getProduct() != null) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    allProducts.add(item.getProduct());
                }
            }
        }

        //  STRATEGIA 1: HAPPY HOUR (Fiecare a 2-a băutură redusă 50%)
        if (happyHourActive) {
            List<Product> drinks = allProducts.stream()
                    .filter(p -> p instanceof Drink)
                    .sorted(Comparator.comparingDouble(Product::getPrice))
                    .collect(Collectors.toList());


            int discountCount = drinks.size() / 2;

            for (int i = 0; i < discountCount; i++) {
                Product target = drinks.get(i);
                float discountVal = -(target.getPrice() * 0.5f);
                discounts.add(new OrderItem("Happy Hour (-50% " + target.getName() + ")", discountVal));
            }
        }

        //  STRATEGIA 2: PARTY PACK (La 4 Pizza -> 1 Gratis)
        if (partyPackActive) {
            List<Product> pizzas = allProducts.stream()
                    .filter(p -> p.getCategory().equalsIgnoreCase("Pizza"))
                    .sorted(Comparator.comparingDouble(Product::getPrice))
                    .collect(Collectors.toList());


            int freePizzasCount = pizzas.size() / 4;

            for (int i = 0; i < freePizzasCount; i++) {
                Product target = pizzas.get(i);
                float discountVal = -target.getPrice(); // Reducere 100%
                discounts.add(new OrderItem("Party Pack (GRATIS " + target.getName() + ")", discountVal));
            }
        }

        //  STRATEGIA 3: MEAL DEAL (1 Pizza + 1 Desert -> Desert redus 25%)
        if (mealDealActive) {
            List<Product> pizzas = allProducts.stream()
                    .filter(p -> p.getCategory().equalsIgnoreCase("Pizza"))
                    .collect(Collectors.toList());

            List<Product> desserts = allProducts.stream()
                    .filter(p -> p.getCategory().equalsIgnoreCase("Desert") || p.getCategory().equalsIgnoreCase("Dessert"))
                    .sorted(Comparator.comparingDouble(Product::getPrice))
                    .collect(Collectors.toList());

            int pairsCount = Math.min(pizzas.size(), desserts.size());

            for (int i = 0; i < pairsCount; i++) {
                Product target = desserts.get(i);
                float discountVal = -(target.getPrice() * 0.25f);
                discounts.add(new OrderItem("Meal Deal (-25% " + target.getName() + ")", discountVal));
            }
        }

        return discounts;
    }
}