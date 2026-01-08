package org.example;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FOOD")
// AM SCOS "sealed", "final" si "permits"
public class Food extends Product {

    protected float weight;

    protected Food() { super(); }

    public Food(String category, String name, float price, float weight, boolean isVegetarian) {
        super(category, name, price, isVegetarian);
        this.weight = weight;
    }

    public float getWeight() { return weight; }

    @Override
    public String toString() {
        return String.format("%s [%.0fg] - %.2f RON", name, weight, price);
    }
}