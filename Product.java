public class Product {
    private final int productId;
    private final String name;
    private final String category;
    private int price;
    private int stock;

    public Product(int productId, String name, String category, int price, int stock) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = Math.max(0, price);
        this.stock = Math.max(0, stock);
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    @SuppressWarnings("unused")
    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    /**
     * Caution: Changing price while this product is inside the BST breaks BST ordering.
     * Only StoreService.updatePrice may call it, after removing the product from the BST.
     */
    public void setPrice(int price) {
        if (price > 0) {
            this.price = price;
        }
    }

    public void setStock(int stock) {
        if (stock >= 0) {
            this.stock = stock;
        }
    }

    @SuppressWarnings("UnusedReturnValue")
    public boolean reduceStock(int qty) {
        if (qty <= 0 || qty > this.stock) {
            return false;
        }
        this.stock -= qty;
        return true;
    }

    public boolean isOutOfStock() {
        return this.stock == 0;
    }

    @Override
    public String toString() {
        String base = "[" + productId + "] " + name + " | " + category + " | " + price + " EGP | stock: " + stock;
        if (isOutOfStock()) {
            return base + " | OUT OF STOCK";
        }
        return base;
    }
}
