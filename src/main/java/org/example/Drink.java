package org.example;

public final class Drink extends Product {
    private final float volume;

    public Drink(String category, String name, float price, float volume) {
        super(category, name, price, false); // Drinks are not vegetarian
        this.volume = volume;
    }

    public float getVolume() {
        return volume;
    }

    @Override
    public String toString() {
        return String.format("%s [%.0fml] - %.2f RON", name, volume, price);
    }
}
