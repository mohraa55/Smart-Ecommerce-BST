public class CartNode {
    CartItem item;
    CartNode next;

    public CartNode(CartItem item) {
        this.item = item;
        this.next = null;
    }
}
