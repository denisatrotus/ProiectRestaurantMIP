package org.example;

public enum FuelType {
    GASOLINE("Gasoline", false),
    DIESEL("Diesel", false),
    ELECTRIC("Electric", true),
    BIO_DIESEL("Bio Diesel", true);

    private final String fuelName;
    private final boolean isRenewable;

    FuelType(String fuelName, boolean isRenewable) {
        this.fuelName = fuelName;
        this.isRenewable = isRenewable;
    }

    public String getFuelName() {
        return fuelName;
    }

    public boolean isRenewable() {
        return isRenewable;
    }
}
