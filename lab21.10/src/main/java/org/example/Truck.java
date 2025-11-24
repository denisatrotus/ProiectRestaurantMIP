package org.example;

public class Truck extends Vehicle {

    private double cargoCapacity;

    public Truck() {
    }

    public Truck(String model, String color, int year, FuelType fuelType, double cargoCapacity) {
        super(model, color, year);
        setFuelType(fuelType);
        this.cargoCapacity = cargoCapacity;
    }

    public double getCargoCapacity() {
        return cargoCapacity;
    }

    public void setCargoCapacity(double cargoCapacity) {
        this.cargoCapacity = cargoCapacity;
    }

    @Override
    public void start() {
        System.out.println("Starting truck");
    }

    @Override
    public void stop() {
        System.out.println("Stopping truck");
    }
}
