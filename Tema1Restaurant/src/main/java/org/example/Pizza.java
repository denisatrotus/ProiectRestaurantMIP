package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Pizza extends Food {

    private final String crust;
    private final String sauce;
    private final List<String> toppings;

    private Pizza(Builder builder) {
        super("Pizza", builder.name, builder.price, builder.weight, builder.isVegetarian);
        this.crust = builder.crust;
        this.sauce = builder.sauce;
        this.toppings = builder.toppings;
    }

    public String getCrust() { return crust; }
    public String getSauce() { return sauce; }
    public List<String> getToppings() { return toppings; }

    @Override
    public String toString() {
        String toppingsStr = toppings.isEmpty() ? "no extra toppings" : "toppings: " + String.join(", ", toppings);
        return String.format("%s (%s crust, %s sauce) [%.0fg] with %s - %.2f RON",
                name, crust, sauce, weight, toppingsStr, price);
    }

    public static class Builder {

        private final String name;
        private final float price;
        private final float weight;
        private final boolean isVegetarian;


        private final String crust;
        private final String sauce;


        private final List<String> toppings = new ArrayList<>();

        public Builder(String name, float price, float weight, boolean isVegetarian, String crust, String sauce) {
            this.name = name;
            this.price = price;
            this.weight = weight;
            this.isVegetarian = isVegetarian;
            this.crust = crust;
            this.sauce = sauce;
        }

        public Builder addTopping(String topping) {
            this.toppings.add(topping);
            return this;
        }

        public Builder addToppings(List<String> toppings) {
            this.toppings.addAll(toppings);
            return this;
        }

        public List<String> getToppings() {
            return Collections.unmodifiableList(toppings);
        }

        public Pizza build() {
            return new Pizza(this);
        }
    }
}
