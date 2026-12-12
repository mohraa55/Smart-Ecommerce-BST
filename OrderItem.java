public class OrderItem {
    private final int productId;
    private final String name;
    private final int quantity;
    private final int unitPrice;
    private final int subtotal;

    public OrderItem(int productId, String name, int quantity, int unitPrice) {
        this.productId = productId;
        this.name = name;
        this.quantity = Math.max(0, quantity);
        this.unitPrice = Math.max(0, unitPrice);
        this.subtotal = this.quantity * this.unitPrice;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int getSubtotal() {
        return subtotal;
    }
}
