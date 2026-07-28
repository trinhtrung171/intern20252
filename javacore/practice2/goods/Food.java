package practice2.goods;

import java.time.LocalDate;

public class Food extends Goods {
    private LocalDate dateOfManufacture;
    private LocalDate expirationDate;
    private String supplier;

    public Food(String productCode, String name, int inventoryQuantity, double unitPrice,
                LocalDate dateOfManufacture, LocalDate expirationDate, String supplier) {
        super(productCode, name, inventoryQuantity, unitPrice);
        if (expirationDate.isBefore(dateOfManufacture))
            throw new IllegalArgumentException("Expiration date must be after manufacture date");
        this.dateOfManufacture = dateOfManufacture;
        this.expirationDate = expirationDate;
        this.supplier = supplier;
    }

    public LocalDate getDateOfManufacture() { return dateOfManufacture; }
    public void setDateOfManufacture(LocalDate dateOfManufacture) { this.dateOfManufacture = dateOfManufacture; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) {
        if (expirationDate.isBefore(dateOfManufacture))
            throw new IllegalArgumentException("Expiration date must be after manufacture date");
        this.expirationDate = expirationDate;
    }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    @Override
    public double getVAT() { return 0.05; }

    @Override
    public String evaluateConsumption() {
        if (inventoryQuantity > 0 && expirationDate.isBefore(LocalDate.now()))
            return "Hard to sell";
        return "Not evaluated";
    }

    @Override
    public void displayInfo() {
        System.out.printf("[FOOD] Code: %s, Name: %s, Qty: %d, Price: %.2f, MFR: %s, EXP: %s, Supplier: %s, VAT: %.0f%%, Eval: %s%n",
                productCode, name, inventoryQuantity, unitPrice, dateOfManufacture, expirationDate,
                supplier, getVAT() * 100, evaluateConsumption());
    }
}