package org.example;

public sealed class Food extends Product permits Pizza{
    final float weight;

    public Food(String category, String name, float price, float weight, boolean isVegetarian) {
        super(category, name, price, isVegetarian);
        this.weight = weight;
    }

    public float getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return String.format("%s [%.0fg] - %.2f RON", name, weight, price);
    }
}
