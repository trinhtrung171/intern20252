package practice3.vehicles;

import practice3.management.Owner;

public abstract class Vehicle {
    protected String vehicleNumber;
    protected String manufacturer;
    protected int yearOfManufacture;
    protected String color;
    protected Owner owner;

    public Vehicle(String vehicleNumber, String manufacturer, int yearOfManufacture,
                   String color, Owner owner) {
        if (vehicleNumber == null || vehicleNumber.length() != 5)
            throw new IllegalArgumentException("Vehicle number must be exactly 5 characters");
        if (owner == null)
            throw new IllegalArgumentException("Owner must not be null");
        String[] validMfrs = {"Honda", "Yamaha", "Toyota", "Suzuki"};
        boolean valid = false;
        for (String m : validMfrs) if (m.equalsIgnoreCase(manufacturer)) { valid = true; break; }
        if (!valid) throw new IllegalArgumentException("Manufacturer must be Honda, Yamaha, Toyota, or Suzuki");
        if (yearOfManufacture <= 2000 || yearOfManufacture > java.time.Year.now().getValue())
            throw new IllegalArgumentException("Year must be > 2000 and <= current year");

        this.vehicleNumber = vehicleNumber;
        this.manufacturer = manufacturer;
        this.yearOfManufacture = yearOfManufacture;
        this.color = color;
        this.owner = owner;
    }

    public String getVehicleNumber() { return vehicleNumber; }
    public String getManufacturer() { return manufacturer; }
    public int getYearOfManufacture() { return yearOfManufacture; }
    public String getColor() { return color; }
    public Owner getOwner() { return owner; }

    public void displayInfo() {
        System.out.printf("%s | MFR: %s | Year: %d | Color: %s | Owner: %s%n",
                vehicleNumber, manufacturer, yearOfManufacture, color, owner.getFullName());
    }
}