package org.example;

import java.util.Map;

@FunctionalInterface
public interface DiscountStrategy {
    float applyDiscount(float subtotal, Map<Product, Integer> products);
}
