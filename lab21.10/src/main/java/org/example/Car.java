package org.example;

public class Car extends Vehicle{

    private final String vin;


    public Car(String vin) {
        this.vin = vin;
    }

    public Car(String model, String color, int year, String fuelType, String vin) {
        super(model, color, year);
        this.vin = vin;
    }

    public String getVin() {
        return vin;
    }

    /// throws exception because vin is final
    ///public void setVin(String vin) {
    ///    this.vin = vin;
    ///}

    @Override
    public void start(){
        System.out.println("Starting Vehicle");
    }

    @Override
    public void stop(){
        System.out.println("Stopping Vehicle");
    }
}
