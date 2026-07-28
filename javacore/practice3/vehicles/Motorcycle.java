package practice3.vehicles;

import practice3.management.Owner;

public class Motorcycle extends Vehicle {
    private int capacity;

    public Motorcycle(String vehicleNumber, String manufacturer, int yearOfManufacture, String color,
                      Owner owner, int capacity) {
        super(vehicleNumber, manufacturer, yearOfManufacture, color, owner);
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be > 0");
        this.capacity = capacity;
    }

    public int getCapacity() { return capacity; }

    @Override
    public void displayInfo() {
        System.out.printf("[MOTORCYCLE] %s | Capacity: %dcc | ", vehicleNumber, capacity);
        super.displayInfo();
    }
}