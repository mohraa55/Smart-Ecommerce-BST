public class Order {
    private int orderId;
    private OrderItem[] items;
    private int itemCount;

    public Order(int orderId, OrderItem[] items) {
        this.orderId = orderId;
        if (items == null) {
            this.items = new OrderItem[0];
            this.itemCount = 0;
        } else {
            this.itemCount = items.length;
            this.items = new OrderItem[this.itemCount];
            for (int i = 0; i < this.itemCount; i++) {
                this.items[i] = items[i];
            }
        }
    }

    public int getOrderId() {
        return orderId;
    }

    public OrderItem getItem(int index) {
        if (index < 0 || index >= itemCount) {
            return null;
        }
        return items[index];
    }

    public int getItemCount() {
        return itemCount;
    }

    public int getTotal() {
        int total = 0;
        for (int i = 0; i < itemCount; i++) {
            if (items[i] != null) {
                total += items[i].getSubtotal();
            }
        }
        return total;
    }

    public boolean containsProduct(int productId) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i] != null && items[i].getProductId() == productId) {
                return true;
            }
        }
        return false;
    }

    public void printReceipt() {
        System.out.println("=== Order #" + orderId + " Receipt ===");
        for (int i = 0; i < itemCount; i++) {
            OrderItem item = items[i];
            if (item != null) {
                System.out.println(
                        item.getName()
                                + " x "
                                + item.getQuantity()
                                + " @ "
                                + item.getUnitPrice()
                                + " = "
                                + item.getSubtotal()
                );
            }
        }
        System.out.println("Total: " + getTotal());
    }
}
