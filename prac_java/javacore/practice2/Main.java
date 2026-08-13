package practice2;

import practice2.management.DSHH;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DSHH dshh = new DSHH(100);
        int choice;

        do {
            System.out.println("\n=== SUPERMARKET INVENTORY MANAGEMENT ===");
            System.out.println("1. Add goods");
            System.out.println("2. Display all goods");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: dshh.addGoodsFromInput(sc); break;
                case 2: dshh.displayAll(); break;
                case 0: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);

        sc.close();
    }
}