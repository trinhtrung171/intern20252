package practice2.goods;

public abstract class Goods {
    protected String productCode;
    protected String name;
    protected int inventoryQuantity;
    protected double unitPrice;

    public Goods(String productCode, String name, int inventoryQuantity, double unitPrice) {
        if (productCode == null) throw new IllegalArgumentException("Product code must not be null");
        this.productCode = productCode;
        this.name = name;
        setInventoryQuantity(inventoryQuantity);
        setUnitPrice(unitPrice);
    }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getInventoryQuantity() { return inventoryQuantity; }
    public void setInventoryQuantity(int inventoryQuantity) {
        if (inventoryQuantity >= 0) this.inventoryQuantity = inventoryQuantity;
        else throw new IllegalArgumentException("Inventory quantity must be >= 0");
    }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) throw new IllegalArgumentException("Unit price must be >= 0");
        this.unitPrice = unitPrice;
    }

    public abstract double getVAT();
    public abstract String evaluateConsumption();

    public void displayInfo() {
        System.out.printf("Code: %s, Name: %s, Quantity: %d, Price: %.2f, VAT: %.2f, Eval: %s%n",
                productCode, name, inventoryQuantity, unitPrice, getVAT(), evaluateConsumption());
    }
}