package practice3.vehicles;

import practice3.management.Owner;

public class Car extends Vehicle {
    private int numberOfSeats;
    private String engineType;

    public Car(String vehicleNumber, String manufacturer, int yearOfManufacture, String color,
               Owner owner, int numberOfSeats, String engineType) {
        super(vehicleNumber, manufacturer, yearOfManufacture, color, owner);
        if (numberOfSeats <= 0) throw new IllegalArgumentException("Seats must be > 0");
        if (engineType == null || engineType.isBlank()) throw new IllegalArgumentException("Engine type must not be empty");
        this.numberOfSeats = numberOfSeats;
        this.engineType = engineType;
    }

    public int getNumberOfSeats() { return numberOfSeats; }
    public String getEngineType() { return engineType; }

    @Override
    public void displayInfo() {
        System.out.printf("[CAR] %s | Seats: %d | Engine: %s | ",
                vehicleNumber, numberOfSeats, engineType);
        super.displayInfo();
    }
}