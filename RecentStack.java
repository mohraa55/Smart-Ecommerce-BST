public class RecentStack {
    private final int[] data = new int[Constants.HISTORY_CAPACITY];
    private int top = 0; // number of elements; next free index

    public boolean isFull()  { return top == Constants.HISTORY_CAPACITY; }
    public boolean isEmpty() { return top == 0; }
    public int count()       { return top; }
    public void clear()      { top = 0; }

    public void push(int productId) {
        if (isFull()) clear(); // required rule: full clear, not just removing the oldest
        data[top] = productId;
        top++;
    }

    /** Removes and returns the most recent ID; -1 if empty. */
    @SuppressWarnings("unused")   // part of the required API (spec); not called by the UI yet
    public int pop() {
        if (isEmpty()) return -1;
        top--;
        return data[top];
    }

    /** Most recent ID without removing; -1 if empty. */
    @SuppressWarnings("unused")   // part of the required API (spec); not called by the UI yet
    public int peek() {
        if (isEmpty()) return -1;
        return data[top - 1];
    }

    /** 0 = most recent. Returns -1 if out of range. */
    public int getAt(int indexFromTop) {
        if (indexFromTop < 0 || indexFromTop >= top) return -1;
        return data[top - 1 - indexFromTop];
    }

    /** Raw IDs, most recent first. */
    @SuppressWarnings("unused")   // part of the required API (spec); StoreService prints its own version
    public void display() {
        if (isEmpty()) {
            System.out.println("No recently viewed products.");
            return;
        }
        for (int i = 0; i < top; i++) {
            System.out.print(getAt(i) + (i < top - 1 ? " -> " : ""));
        }
        System.out.println();
    }
}
