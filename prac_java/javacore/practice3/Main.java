package practice3;

import practice3.vehicles.*;
import practice3.management.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TransportManager tm = new TransportManager(100);
        int choice;

        do {
            System.out.println("\n=== TRANSPORT MANAGEMENT ===");
            System.out.println("1. Add vehicle");
            System.out.println("2. Search by vehicle number");
            System.out.println("3. Find vehicles by owner CMND");
            System.out.println("4. Delete vehicles by manufacturer");
            System.out.println("5. Show manufacturer with most vehicles");
            System.out.println("6. Sort vehicles by number (desc)");
            System.out.println("7. Statistics by type");
            System.out.println("8. Display all vehicles");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: addVehicleMenu(sc, tm); break;
                case 2: searchMenu(sc, tm); break;
                case 3: findByCMNDMenu(sc, tm); break;
                case 4: deleteByMfrMenu(sc, tm); break;
                case 5:
                    String top = tm.findManufacturerWithMostVehicles();
                    System.out.println(top != null ? "Top: " + top : "No vehicles.");
                    break;
                case 6: tm.sortByVehicleNumberDesc(); System.out.println("Sorted."); break;
                case 7: tm.statisticsByType(); break;
                case 8: tm.displayAll(); break;
                case 0: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
        sc.close();
    }

    static Owner inputOwner(Scanner sc) {
        System.out.println("Owner CMND (12 digits): ");
        String cmnd = sc.nextLine();
        System.out.println("Owner full name: ");
        String name = sc.nextLine();
        System.out.println("Owner email: ");
        String email = sc.nextLine();
        return new Owner(cmnd, name, email);
    }

    static void addVehicleMenu(Scanner sc, TransportManager tm) {
        System.out.println("Type: 1-Car, 2-Motorcycle, 3-Truck");
        int type = sc.nextInt();
        sc.nextLine();
        System.out.print("Vehicle number (5 chars): ");
        String vn = sc.nextLine();
        System.out.print("Manufacturer (Honda/Yamaha/Toyota/Suzuki): ");
        String mfr = sc.nextLine();
        System.out.print("Year of manufacture: ");
        int year = sc.nextInt();
        sc.nextLine();
        System.out.print("Color: ");
        String color = sc.nextLine();

        Owner owner = inputOwner(sc);

        try {
            switch (type) {
                case 1:
                    System.out.print("Number of seats: ");
                    int seats = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Engine type: ");
                    String eng = sc.nextLine();
                    if (tm.addVehicle(new Car(vn, mfr, year, color, owner, seats, eng)))
                        System.out.println("Car added.");
                    else System.out.println("Duplicate or full!");
                    break;
                case 2:
                    System.out.print("Capacity (cc): ");
                    int cap = sc.nextInt();
                    if (tm.addVehicle(new Motorcycle(vn, mfr, year, color, owner, cap)))
                        System.out.println("Motorcycle added.");
                    else System.out.println("Duplicate or full!");
                    break;
                case 3:
                    System.out.print("Tonnage: ");
                    double ton = sc.nextDouble();
                    if (tm.addVehicle(new Truck(vn, mfr, year, color, owner, ton)))
                        System.out.println("Truck added.");
                    else System.out.println("Duplicate or full!");
                    break;
                default: System.out.println("Invalid type!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void searchMenu(Scanner sc, TransportManager tm) {
        sc.nextLine();
        System.out.print("Enter vehicle number: ");
        String vn = sc.nextLine();
        Vehicle v = tm.searchByVehicleNumber(vn);
        if (v != null) v.displayInfo();
        else System.out.println("Not found.");
    }

    static void findByCMNDMenu(Scanner sc, TransportManager tm) {
        sc.nextLine();
        System.out.print("Enter owner CMND: ");
        String cmnd = sc.nextLine();
        tm.findVehiclesByOwnerCMND(cmnd);
    }

    static void deleteByMfrMenu(Scanner sc, TransportManager tm) {
        sc.nextLine();
        System.out.print("Enter manufacturer: ");
        String mfr = sc.nextLine();
        tm.deleteVehiclesByManufacturer(mfr);
    }
}