package org.example;

import java.util.*;
import java.util.stream.Collectors;

public class Menu {
    private final Map<String, List<Product>> productsByCategory;

    public Menu() {
        this.productsByCategory = new HashMap<>();
    }

    public void addProduct(Product product) {
        productsByCategory.computeIfAbsent(product.getCategory(), k -> new ArrayList<>()).add(product);
    }

    public List<Product> getProductsByCategory(String category) {
        return productsByCategory.getOrDefault(category, new ArrayList<>());
    }

    public List<Product> getAllProducts() {
        return productsByCategory.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    public void printMenu() {
        productsByCategory.forEach((category, products) -> {
            System.out.println("\n--- " + category.toUpperCase() + " ---");
            products.forEach(System.out::println);
        });
    }

    public Optional<Product> findProductByName(String name) {
        return getAllProducts().stream()
                .filter(product -> product.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Product> getVegetarianDishesSorted() {
        return getAllProducts().stream()
                .filter(Product::isVegetarian)
                .sorted(Comparator.comparing(Product::getName))
                .collect(Collectors.toList());
    }

    public OptionalDouble getAveragePriceForCategory(String category) {
        return productsByCategory.getOrDefault(category, Collections.emptyList()).stream()
                .mapToDouble(Product::getPrice)
                .average();
    }

    public boolean hasDishPricierThan(float price) {
        return getAllProducts().stream()
                .anyMatch(product -> product.getPrice() > price);
    }

    public List<Product> getDishesPricierThan(float price) {
        return getAllProducts().stream()
                .filter(product -> product.getPrice() > price)
                .collect(Collectors.toList());
    }
}
