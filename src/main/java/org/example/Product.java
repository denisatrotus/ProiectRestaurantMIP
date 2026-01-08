package org.example;

public abstract sealed class Product permits Food, Drink{
    protected String category;
    protected String name;
    protected float price;
    protected boolean isVegetarian;

    public Product(String category, String name, float price, boolean isVegetarian) {
        this.category = category;
        this.name = name;
        this.price = price;
        this.isVegetarian = isVegetarian;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public float getPrice() {
        return price;
    }

    public boolean isVegetarian() {
        return isVegetarian;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %.2f RON", name, category, price);
    }
}
