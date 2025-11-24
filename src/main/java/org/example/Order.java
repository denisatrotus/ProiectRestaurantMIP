package org.example;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Order {
    public final Map<Product, Integer> orderProducts = new HashMap<>();
    public static float globalVatRate = 0.09f;

    public void printOrderDetails(DiscountStrategy discountStrategy) {
        System.out.println("\n--- YOUR ORDER ---");
        float subtotal = 0f;
        for (Map.Entry<Product, Integer> entry : orderProducts.entrySet()) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();
            System.out.printf("%d x %s - %.2f RON%n", quantity, product.name, product.price * quantity);
            subtotal += product.price * quantity;
        }
        System.out.printf("%nSubtotal: %.2f RON%n", subtotal);

        float finalPrice = subtotal * (1 + globalVatRate);
        if (finalPrice != subtotal) {
            System.out.printf("Discounted Total: %.2f RON%n", finalPrice);
        }
    }

    public static Order takeOrder(List<Product> allProducts, Scanner scanner) {
        Order order = new Order();
        System.out.println("\n--- TAKE ORDER ---");
        System.out.println("Enter product name to add to order (or type 'Custom Pizza' to build one). Type 'done' to finish.");

        while (true) {
            System.out.print("Product name: ");
            String productName = scanner.nextLine();

            if (productName.equalsIgnoreCase("done")) {
                break;
            }

            if (productName.equalsIgnoreCase("Custom Pizza")) {
                Pizza customPizza = createCustomPizza(scanner);
                System.out.println("Your custom pizza has been created!");
                System.out.println(customPizza);

                System.out.print("Quantity for your custom pizza: ");
                try {
                    int quantity = Integer.parseInt(scanner.nextLine());
                    if (quantity > 0) {
                        order.orderProducts.put(customPizza, order.orderProducts.getOrDefault(customPizza, 0) + quantity);
                        System.out.println(quantity + " x " + customPizza.name + " added to order.");
                    } else {
                        System.out.println("Quantity must be positive. Custom pizza not added.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity. Custom pizza not added.");
                }
                continue;
            }

            Product chosenProduct = allProducts.stream()
                    .filter(p -> p.name.equalsIgnoreCase(productName))
                    .findFirst()
                    .orElse(null);

            if (chosenProduct != null) {
                System.out.print("Quantity: ");
                try {
                    int quantity = Integer.parseInt(scanner.nextLine());
                    if (quantity > 0) {
                        order.orderProducts.put(chosenProduct, order.orderProducts.getOrDefault(chosenProduct, 0) + quantity);
                        System.out.println(quantity + " x " + chosenProduct.name + " added to order.");
                    } else {
                        System.out.println("Quantity must be positive.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity. Please enter a number.");
                }
            } else {
                System.out.println("Product not found. Please try again.");
            }
        }
        return order;
    }

    private static Pizza createCustomPizza(Scanner scanner) {
        System.out.println("\nLet's build your custom pizza! What would you like to name it?");
        String name = scanner.nextLine();

        List<String> allowedCrusts = Arrays.asList("thin", "thick", "medium");
        List<String> allowedSauces = Arrays.asList("tomato", "pesto", "bbq");
        List<String> allowedToppings = Arrays.asList("mozzarella", "mushrooms", "salami", "corn", "ananas", "chicken");

        String crust;
        while (true) {
            System.out.println("Choose your crust (" + String.join(", ", allowedCrusts) + "):");
            crust = scanner.nextLine().toLowerCase().trim();
            if (allowedCrusts.contains(crust)) {
                break;
            }
            System.out.println("Invalid crust choice. Please choose from the list.");
        }

        String sauce;
        while (true) {
            System.out.println("Choose your sauce (" + String.join(", ", allowedSauces) + "):");
            sauce = scanner.nextLine().toLowerCase().trim();
            if (allowedSauces.contains(sauce)) {
                break;
            }
            System.out.println("Invalid sauce choice. Please choose from the list.");
        }

        float price = 25.0f; // Base price
        float weight = 400f; // Base weight
        boolean isVegetarian = true;

        Pizza.Builder pizzaBuilder = new Pizza.Builder(name, price, weight, isVegetarian, crust, sauce);

        while (true) {
            System.out.println("Add a topping (" + String.join(", ", allowedToppings) + ") or type 'done' to finish:");
            String topping = scanner.nextLine().toLowerCase().trim();
            if (topping.equalsIgnoreCase("done")) {
                break;
            }

            if (allowedToppings.contains(topping)) {
                pizzaBuilder.addTopping(topping);
                price += 5.0f; // Each topping adds 5 RON
                weight += 50f; // Each topping adds 50g
                if (isNonVegetarian(topping)) {
                    isVegetarian = false;
                }
                System.out.println("Added " + topping + ".");
            } else {
                System.out.println("Invalid topping. Please choose from the list or type 'done'.");
            }
        }

        float finalPrice = price * (1 + globalVatRate);

        return new Pizza.Builder(name, finalPrice, weight, isVegetarian, crust, sauce)
                .addToppings(pizzaBuilder.getToppings())
                .build();
    }

    private static boolean isNonVegetarian(String topping) {
        List<String> nonVegToppings = Arrays.asList("salami", "pepperoni", "ham", "bacon", "prosciutto", "chicken");
        return nonVegToppings.contains(topping.toLowerCase().trim());
    }
}
