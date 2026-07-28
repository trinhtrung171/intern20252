package practice2.management;

import practice2.goods.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;

public class DSHH {
    private Goods[] goodsList;
    private int count;

    public DSHH(int size) {
        goodsList = new Goods[size];
        count = 0;
    }

    public boolean addGoods(Goods g) {
        for (int i = 0; i < count; i++) {
            if (Objects.equals(goodsList[i].getProductCode(), g.getProductCode())) {
                System.out.println("Duplicate product code: " + g.getProductCode());
                return false;
            }
        }
        if (count < goodsList.length) {
            goodsList[count] = g;
            count++;
            return true;
        }
        System.out.println("List is full!");
        return false;
    }

    public void addGoodsFromInput(Scanner sc) {
        try {
            System.out.println("Choose type: 1-Food, 2-Electronics, 3-Crockery");
            int type = sc.nextInt(); sc.nextLine();
            System.out.print("Product code: ");
            String code = sc.nextLine();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Quantity: ");
            int qty = sc.nextInt();
            System.out.print("Unit price: ");
            double price = sc.nextDouble();

            switch (type) {
                case 1:
                    sc.nextLine();
                    System.out.print("Supplier: ");
                    String supplier = sc.nextLine();
                    System.out.print("Manufacture year: ");
                    int mY = sc.nextInt();
                    System.out.print("Manufacture month: ");
                    int mM = sc.nextInt();
                    System.out.print("Manufacture day: ");
                    int mD = sc.nextInt();
                    System.out.print("Expiration year: ");
                    int eY = sc.nextInt();
                    System.out.print("Expiration month: ");
                    int eM = sc.nextInt();
                    System.out.print("Expiration day: ");
                    int eD = sc.nextInt();
                    addGoods(new Food(code, name, qty, price,
                            java.time.LocalDate.of(mY, mM, mD),
                            java.time.LocalDate.of(eY, eM, eD), supplier));
                    break;
                case 2:
                    System.out.print("Warranty period (months): ");
                    int wp = sc.nextInt();
                    System.out.print("Capacity (KW): ");
                    double kw = sc.nextDouble();
                    addGoods(new Electronics(code, name, qty, price, wp, kw));
                    break;
                case 3:
                    sc.nextLine();
                    System.out.print("Manufacturer: ");
                    String mfr = sc.nextLine();
                    System.out.print("Arrival year: ");
                    int aY = sc.nextInt();
                    System.out.print("Arrival month: ");
                    int aM = sc.nextInt();
                    System.out.print("Arrival day: ");
                    int aD = sc.nextInt();
                    addGoods(new Crockery(code, name, qty, price, mfr,
                            java.time.LocalDate.of(aY, aM, aD)));
                    break;
                default:
                    System.out.println("Invalid type!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void displayAll() {
        if (count == 0) { System.out.println("No goods."); return; }
        for (int i = 0; i < count; i++) goodsList[i].displayInfo();
    }

    public void displayStatistics() {
        if (count == 0) { System.out.println("No goods."); return; }
        int foodQty = 0, elecQty = 0, crocQty = 0;
        double foodVAT = 0, elecVAT = 0, crocVAT = 0;
        for (int i = 0; i < count; i++) {
            Goods g = goodsList[i];
            double vatAmount = g.getInventoryQuantity() * g.getUnitPrice() * g.getVAT();
            if (g instanceof Food) {
                foodQty += g.getInventoryQuantity();
                foodVAT += vatAmount;
            } else if (g instanceof Electronics) {
                elecQty += g.getInventoryQuantity();
                elecVAT += vatAmount;
            } else if (g instanceof Crockery) {
                crocQty += g.getInventoryQuantity();
                crocVAT += vatAmount;
            }
        }
        System.out.println("=== INVENTORY SUMMARY ===");
        System.out.printf("Food: qty=%d, VAT amount=%.2f%n", foodQty, foodVAT);
        System.out.printf("Electronics: qty=%d, VAT amount=%.2f%n", elecQty, elecVAT);
        System.out.printf("Crockery: qty=%d, VAT amount=%.2f%n", crocQty, crocVAT);
    }

    public int getCount() { return count; }
    public Goods[] getGoodsList() { return Arrays.copyOf(goodsList, count); }
}