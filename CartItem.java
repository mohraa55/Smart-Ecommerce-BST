public class CartItem {
    private final int productId;
    private int quantity;

    public CartItem(int productId, int quantity) {
        this.productId = productId;
        this.quantity = Math.max(0, quantity);
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    @SuppressWarnings("unused")
    public void setQuantity(int quantity) {
        if (quantity >= 0) {
            this.quantity = quantity;
        }
    }

    public void addQuantity(int qty) {
        if (qty > 0) {
            this.quantity += qty;
        }
    }
}
