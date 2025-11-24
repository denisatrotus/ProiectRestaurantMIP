package org.example;

public class AppConfig {
    private String restaurantName;
    private float vatRate;


    public AppConfig() {
    }

    public AppConfig(String restaurantName, float vatRate) {
        this.restaurantName = restaurantName;
        this.vatRate = vatRate;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public float getVatRate() {
        return vatRate;
    }

    public void setVatRate(float vatRate) {
        this.vatRate = vatRate;
    }
}