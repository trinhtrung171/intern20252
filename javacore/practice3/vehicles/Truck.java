package practice3.vehicles;

import practice3.management.Owner;

public class Truck extends Vehicle {
    private double tonnage;

    public Truck(String vehicleNumber, String manufacturer, int yearOfManufacture, String color,
                 Owner owner, double tonnage) {
        super(vehicleNumber, manufacturer, yearOfManufacture, color, owner);
        if (tonnage <= 0) throw new IllegalArgumentException("Tonnage must be > 0");
        this.tonnage = tonnage;
    }

    public double getTonnage() { return tonnage; }

    @Override
    public void displayInfo() {
        System.out.printf("[TRUCK] %s | Tonnage: %.1f tons | ", vehicleNumber, tonnage);
        super.displayInfo();
    }
}