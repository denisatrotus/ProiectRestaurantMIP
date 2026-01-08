package org.example;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DRINK")
// AM SCOS "final" -> Hibernate trebuie sa poata extinde clasa
public class Drink extends Product {

    private float volume;

    protected Drink() { super(); }

    public Drink(String category, String name, float price, float volume) {
        super(category, name, price, false);
        this.volume = volume;
    }

    public float getVolume() { return volume; }

    @Override
    public String toString() {
        return String.format("%s [%.0fml] - %.2f RON", name, volume, price);
    }
}