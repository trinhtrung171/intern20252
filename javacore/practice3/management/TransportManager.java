package practice3.management;

import practice3.vehicles.*;

public class TransportManager {
    private Vehicle[] vehicles;
    private int count;

    public TransportManager(int size) {
        vehicles = new Vehicle[size];
        count = 0;
    }

    public boolean addVehicle(Vehicle v) {
        for (int i = 0; i < count; i++)
            if (vehicles[i].getVehicleNumber().equals(v.getVehicleNumber()))
                return false;
        if (count >= vehicles.length) return false;
        vehicles[count++] = v;
        return true;
    }

    public Vehicle searchByVehicleNumber(String vehicleNumber) {
        for (int i = 0; i < count; i++)
            if (vehicles[i].getVehicleNumber().equals(vehicleNumber))
                return vehicles[i];
        return null;
    }

    public void findVehiclesByOwnerCMND(String cmnd) {
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (vehicles[i].getOwner().getCmndNumber().equals(cmnd)) {
                vehicles[i].displayInfo();
                found = true;
            }
        }
        if (!found) System.out.println("No vehicles found for CMND: " + cmnd);
    }

    public void deleteVehiclesByManufacturer(String manufacturer) {
        int deleted = 0;
        for (int i = 0; i < count; i++) {
            if (vehicles[i].getManufacturer().equalsIgnoreCase(manufacturer)) {
                for (int j = i; j < count - 1; j++) vehicles[j] = vehicles[j + 1];
                count--;
                deleted++;
                i--;
            }
        }
        System.out.println("Deleted " + deleted + " vehicles from " + manufacturer);
    }

    public String findManufacturerWithMostVehicles() {
        if (count == 0) return null;
        String[] mfrs = {"Honda", "Yamaha", "Toyota", "Suzuki"};
        int max = 0;
        String topMfr = "";
        for (String m : mfrs) {
            int c = 0;
            for (int i = 0; i < count; i++)
                if (vehicles[i].getManufacturer().equals(m)) c++;
            if (c > max) { max = c; topMfr = m; }
        }
        return topMfr + " (" + max + " vehicles)";
    }

    public void sortByVehicleNumberDesc() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = i + 1; j < count; j++) {
                if (vehicles[i].getVehicleNumber().compareTo(vehicles[j].getVehicleNumber()) < 0) {
                    Vehicle temp = vehicles[i];
                    vehicles[i] = vehicles[j];
                    vehicles[j] = temp;
                }
            }
        }
    }

    public void statisticsByType() {
        int cars = 0, bikes = 0, trucks = 0;
        for (int i = 0; i < count; i++) {
            if (vehicles[i] instanceof Car) cars++;
            else if (vehicles[i] instanceof Motorcycle) bikes++;
            else if (vehicles[i] instanceof Truck) trucks++;
        }
        System.out.println("Cars: " + cars + ", Motorcycles: " + bikes + ", Trucks: " + trucks);
    }

    public void displayAll() {
        if (count == 0) { System.out.println("No vehicles."); return; }
        for (int i = 0; i < count; i++) vehicles[i].displayInfo();
    }

    public int getCount() { return count; }
}