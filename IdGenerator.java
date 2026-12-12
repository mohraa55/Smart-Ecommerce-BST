public class IdGenerator {
    private int nextProductId;
    private int nextOrderId;

    public IdGenerator() {
        this.nextProductId = Constants.FIRST_PRODUCT_ID;
        this.nextOrderId = Constants.FIRST_ORDER_ID;
    }

    public int nextProductId() {
        return nextProductId++;
    }

    public int nextOrderId() {
        return nextOrderId++;
    }

    public int peekNextProductId() {
        return nextProductId;
    }

    public int peekNextOrderId() {
        return nextOrderId;
    }
}
