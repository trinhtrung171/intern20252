package practice1;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter rectangle width and height: ");
        Rectangle rect = new Rectangle(sc.nextDouble(), sc.nextDouble());

        System.out.print("Enter circle radius: ");
        Circle circle = new Circle(sc.nextDouble());

        System.out.print("Enter square side: ");
        Square square = new Square(sc.nextDouble());

        System.out.println("\n=== Shape Information ===");
        rect.displayInfo();
        circle.displayInfo();
        square.displayInfo();

        sc.close();
    }
}