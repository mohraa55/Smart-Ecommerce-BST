public class OrderQueue {
    private final Order[]  data = new Order[Constants.ORDER_QUEUE_CAPACITY];
    private int front;   // index of the oldest order
    private int rear;    // index of the newest order
    private int count;   // number of orders currently stored

    public OrderQueue() {
        front = 0;
        rear = Constants.ORDER_QUEUE_CAPACITY - 1; // so first enqueue lands at index 0
        count = 0;
    }

    public boolean isFull()  { return count == Constants.ORDER_QUEUE_CAPACITY; }
    public boolean isEmpty() { return count == 0; }
    public int count()       { return count; }

    /** Returns false if the queue is full. */
    @SuppressWarnings("UnusedReturnValue")
    public boolean enqueue(Order o) {
        if (isFull()) return false;
        rear = (rear + 1) % Constants.ORDER_QUEUE_CAPACITY;
        data[rear] = o;
        count++;
        return true;
    }

    /** Removes and returns the oldest order, or null if empty. */
    public Order dequeue() {
        if (isEmpty()) return null;
        Order o = data[front];
        data[front] = null; // clear the old slot
        front = (front + 1) % Constants.ORDER_QUEUE_CAPACITY;
        count--;
        return o;
    }

    /** Oldest order without removing it, or null if empty. */
    public Order peek() {
        if (isEmpty()) return null;
        return data[front];
    }

    /** True if any pending order contains this product (used to reject product deletion). */
    public boolean containsProduct(int productId) {
        for (int i = 0; i < count; i++) {
            int index = (front + i) % Constants.ORDER_QUEUE_CAPACITY;
            if (data[index].containsProduct(productId)) return true;
        }
        return false;
    }

    /** Prints pending orders from front to rear. */
    public void display() {
        if (isEmpty()) {
            System.out.println("No pending orders.");
            return;
        }
        for (int i = 0; i < count; i++) {
            int index = (front + i) % Constants.ORDER_QUEUE_CAPACITY;
            Order o = data[index];
            System.out.println("Order " + o.getOrderId() + " | items: " + o.getItemCount()
                    + " | total: " + o.getTotal() + " EGP");
        }
    }
}
