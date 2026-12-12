public class ShoppingCart {
    private CartNode head;
    private int count;

    // Constructor
    public ShoppingCart() {
        head = null;
        count = 0;
    }

    // 1. Add item to cart
    public void addItem(int productId, int quantity) {

        if (quantity <= 0) {
            return;
        }

        CartNode current = head;

        // Check if product already exists
        while (current != null) {

            if (current.item.getProductId() == productId) {

                current.item.addQuantity(quantity);
                return;
            }

            current = current.next;
        }

        // Product does not exist: create new node
        CartItem newItem = new CartItem(productId, quantity);

        CartNode newNode = new CartNode(newItem);

        // If cart is empty
        if (head == null) {

            head = newNode;

        } else {

            // Go to last node
            current = head;

            while (current.next != null) {
                current = current.next;
            }

            current.next = newNode;
        }

        count++;
    }

    // 2. Remove item from cart
    public boolean removeItem(int productId) {

        if (head == null) {
            return false;
        }

        // If the first node contains the product
        if (head.item.getProductId() == productId) {

            head = head.next;
            count--;

            return true;
        }

        CartNode current = head;

        // Search for the product
        while (current.next != null) {

            if (current.next.item.getProductId() == productId) {

                current.next = current.next.next;

                count--;

                return true;
            }

            current = current.next;
        }

        return false;
    }

    // 3. Check if product exists
    public boolean contains(int productId) {

        CartNode current = head;

        while (current != null) {

            if (current.item.getProductId() == productId) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // 4. Get product quantity
    public int getQuantity(int productId) {

        CartNode current = head;

        while (current != null) {

            if (current.item.getProductId() == productId) {

                return current.item.getQuantity();
            }

            current = current.next;
        }

        return 0;
    }

    // 5. Get item using index
    public CartItem getItemAt(int index) {

        if (index < 0 || index >= count) {
            return null;
        }

        CartNode current = head;

        int position = 0;

        while (current != null) {

            if (position == index) {
                return current.item;
            }

            current = current.next;
            position++;
        }

        return null;
    }

    // 6. Check if cart is empty
    public boolean isEmpty() {

        return head == null;
    }

    // 7. Clear the cart
    public void clear() {

        head = null;
        count = 0;
    }

    // 8. Get number of different products
    public int count() {

        return count;
    }

    // 9. Display shopping cart
    public void display(ProductHashTable products) {

        if (isEmpty()) {

            System.out.println("Cart is empty.");
            return;
        }

        CartNode current = head;

        int cartTotal = 0;

        System.out.println("\n========== SHOPPING CART ==========");

        while (current != null) {

            CartItem item = current.item;

            Product product = products.search(item.getProductId());

            if (product != null) {

                int quantity = item.getQuantity();

                int price = product.getPrice();

                int lineTotal = quantity * price;

                cartTotal += lineTotal;

                System.out.println(
                        "Product: " + product.getName()
                                + " | ID: " + item.getProductId()
                                + " | Quantity: " + quantity
                                + " | Price: " + price + " EGP"
                                + " | Total: " + lineTotal + " EGP"
                );
            }

            current = current.next;
        }

        System.out.println("-----------------------------------");

        System.out.println("Cart Total: " + cartTotal + " EGP");

        System.out.println("Number of different products: " + count);

        System.out.println("===================================");
    }
}
