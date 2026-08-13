package practice2.goods;

public class Electronics extends Goods {
    private int warrantyPeriod;
    private double capacityKW;

    public Electronics(String productCode, String name, int inventoryQuantity, double unitPrice,
                       int warrantyPeriod, double capacityKW) {
        super(productCode, name, inventoryQuantity, unitPrice);
        setWarrantyPeriod(warrantyPeriod);
        setCapacityKW(capacityKW);
    }

    public int getWarrantyPeriod() { return warrantyPeriod; }
    public void setWarrantyPeriod(int warrantyPeriod) {
        if (warrantyPeriod >= 0) this.warrantyPeriod = warrantyPeriod;
        else throw new IllegalArgumentException("Warranty period must be >= 0");
    }

    public double getCapacityKW() { return capacityKW; }
    public void setCapacityKW(double capacityKW) {
        if (capacityKW >= 0) this.capacityKW = capacityKW;
        else throw new IllegalArgumentException("Capacity must be >= 0");
    }

    @Override
    public double getVAT() { return 0.10; }

    @Override
    public String evaluateConsumption() {
        if (inventoryQuantity < 3) return "Sold well";
        return "Not evaluated";
    }

    @Override
    public void displayInfo() {
        System.out.printf("[ELECTRONICS] Code: %s, Name: %s, Qty: %d, Price: %.2f, Warranty: %d months, Capacity: %.2f KW, VAT: %.0f%%, Eval: %s%n",
                productCode, name, inventoryQuantity, unitPrice, warrantyPeriod, capacityKW,
                getVAT() * 100, evaluateConsumption());
    }
}