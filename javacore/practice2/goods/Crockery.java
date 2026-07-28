package practice2.goods;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Crockery extends Goods {
    private String manufacturer;
    private LocalDate dateOfArrival;

    public Crockery(String productCode, String name, int inventoryQuantity, double unitPrice,
                    String manufacturer, LocalDate dateOfArrival) {
        super(productCode, name, inventoryQuantity, unitPrice);
        this.manufacturer = manufacturer;
        this.dateOfArrival = dateOfArrival;
    }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public LocalDate getDateOfArrival() { return dateOfArrival; }
    public void setDateOfArrival(LocalDate dateOfArrival) { this.dateOfArrival = dateOfArrival; }

    @Override
    public double getVAT() { return 0.10; }

    @Override
    public String evaluateConsumption() {
        long storageDays = ChronoUnit.DAYS.between(dateOfArrival, LocalDate.now());
        if (inventoryQuantity > 50 && storageDays > 10) return "Slow sale";
        return "Not evaluated";
    }

    @Override
    public void displayInfo() {
        System.out.printf("[CROCKERY] Code: %s, Name: %s, Qty: %d, Price: %.2f, MFR: %s, Arrival: %s, VAT: %.0f%%, Eval: %s%n",
                productCode, name, inventoryQuantity, unitPrice, manufacturer, dateOfArrival,
                getVAT() * 100, evaluateConsumption());
    }
}