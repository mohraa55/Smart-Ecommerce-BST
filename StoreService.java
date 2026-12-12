public class StoreService {

    private final ProductBST bst;
    private final ProductHashTable hash;
    private final ShoppingCart cart;
    private final OrderQueue orders;
    private final RecentStack history;
    private final IdGenerator ids;

    /** ID of the last successfully placed order (0 = none yet). Read it with getLastOrderId(). */
    private int lastOrderId;

    public StoreService() {
        bst = new ProductBST();
        hash = new ProductHashTable();
        cart = new ShoppingCart();
        orders = new OrderQueue();
        history = new RecentStack();
        ids = new IdGenerator();
        lastOrderId = 0;
    }



    /**
     * Adds a product. Returns the new Product, or null if the input is invalid
     * (price must be > 0, stock must be >= 0, name/category must not be empty).
     * One Product object is created and inserted into BOTH structures.
     */
    public Product addProduct(String name, String category, int price, int stock) {
        if (price <= 0 || stock < 0) return null;
        if (name == null || name.trim().isEmpty()) return null;
        if (category == null || category.trim().isEmpty()) return null;

        // The ID is generated only after validation, so invalid input never consumes an ID.
        Product p = new Product(ids.nextProductId(), name.trim(), category.trim(), price, stock);
        bst.insert(p);
        hash.insert(p);
        return p;
    }

    /**
     * Removes a product from both structures.
     * Both rejections are checked BEFORE anything is deleted.
     */
    public int removeProduct(int productId) {
        Product p = hash.search(productId);
        if (p == null) return Constants.ERR_NOT_FOUND;
        if (cart.contains(productId)) return Constants.ERR_IN_CART;
        if (orders.containsProduct(productId)) return Constants.ERR_IN_PENDING_ORDER;

        bst.delete(p);              // by key (price, id) - the price is still the current one
        hash.remove(productId);
        return Constants.OK;
    }


    public int updatePrice(int productId, int newPrice) {
        if (newPrice <= 0) return Constants.ERR_INVALID_VALUE;
        Product p = hash.search(productId);
        if (p == null) return Constants.ERR_NOT_FOUND;

        if (!bst.delete(p)) return Constants.ERR_NOT_FOUND;   // should never happen while in sync
        p.setPrice(newPrice);
        bst.insert(p);
        return Constants.OK;
    }

    /** Changes stock. Negative values are rejected. Stock does not affect BST order. */
    public int updateStock(int productId, int newStock) {
        if (newStock < 0) return Constants.ERR_INVALID_VALUE;
        Product p = hash.search(productId);
        if (p == null) return Constants.ERR_NOT_FOUND;
        p.setStock(newStock);
        return Constants.OK;
    }


    //                    CUSTOMER: BROWSING AND SEARCHING

    public void browseAscending() {
        bst.inorder();
    }

    public void browseDescending() {
        bst.inorderDescending();
    }

    /** Lookup by ID through the hash table. A successful lookup is pushed on the history stack. */
    public Product searchById(int productId) {
        Product p = hash.search(productId);
        if (p != null) {
            history.push(productId);
        }
        return p;
    }

    /** Exact price search (all matches). Does NOT touch the history. */
    public Product[] searchByPrice(int price) {
        return bst.searchPrice(price);
    }

    public Product[] filterByRange(int min, int max) {
        return bst.searchRange(min, max);
    }

    public Product recommendClosest(int budget) {
        return bst.findClosest(budget);
    }

    public Product[] recommendCheapest(int k) {
        return bst.topKCheapest(k);
    }

    public Product[] recommendExpensive(int k) {
        return bst.topKExpensive(k);
    }

    /** Walks the stack most-recent first; IDs of products that no longer exist are skipped. */
    public void displayRecentlyViewed() {
        int shown = 0;
        for (int i = 0; i < history.count(); i++) {
            Product p = hash.search(history.getAt(i));
            if (p != null) {
                System.out.println(p);
                shown++;
            }
        }
        if (shown == 0) {
            System.out.println("No recently viewed products.");
        }
    }


    public int addToCart(int productId, int qty) {
        if (qty <= 0) return Constants.ERR_INVALID_VALUE;
        Product p = hash.search(productId);
        if (p == null) return Constants.ERR_NOT_FOUND;
        if ((long) cart.getQuantity(productId) + qty > p.getStock()) {
            return Constants.ERR_INSUFFICIENT_STOCK;
        }
        cart.addItem(productId, qty);
        return Constants.OK;
    }

    public int removeFromCart(int productId) {
        if (!cart.removeItem(productId)) return Constants.ERR_NOT_FOUND;
        return Constants.OK;
    }

    public void displayCart() {
        cart.display(hash);
    }

    // =====================================================================
    //                       CHECKOUT (ALL OR NOTHING)
    // =====================================================================

    /**
     * Step 1: validate EVERYTHING, change NOTHING.
     * Step 2: only if all checks pass, build the order, take an order ID, reduce stock,
     *         enqueue the order and clear the cart.
     * A failed checkout leaves cart, stock, queue and the order counter unchanged.
     */
    public int checkout() {
        // ---- Step 1: validation only ----
        if (cart.isEmpty()) return Constants.ERR_CART_EMPTY;
        if (orders.isFull()) return Constants.ERR_QUEUE_FULL;

        int lines = cart.count();
        for (int i = 0; i < lines; i++) {
            CartItem line = cart.getItemAt(i);
            Product p = hash.search(line.getProductId());
            if (p == null) return Constants.ERR_NOT_FOUND;
            if (line.getQuantity() > p.getStock()) return Constants.ERR_INSUFFICIENT_STOCK;
        }

        // ---- Step 2: everything is valid, now we may change state ----
        OrderItem[] items = new OrderItem[lines];
        for (int i = 0; i < lines; i++) {
            CartItem line = cart.getItemAt(i);
            Product p = hash.search(line.getProductId());
            items[i] = new OrderItem(p.getProductId(), p.getName(), line.getQuantity(), p.getPrice());
        }

        int orderId = ids.nextOrderId();   // only now: a failed checkout never consumes an ID

        for (int i = 0; i < lines; i++) {
            CartItem line = cart.getItemAt(i);
            hash.search(line.getProductId()).reduceStock(line.getQuantity());
        }

        orders.enqueue(new Order(orderId, items));
        cart.clear();
        lastOrderId = orderId;
        return Constants.OK;
    }

    /** ID of the last successful order (0 if none), so the UI can print it. */
    public int getLastOrderId() {
        return lastOrderId;
    }

    //                       PROCESS ORDERS (ADMIN)


    /**
     * Removes the oldest pending order (FIFO) and returns it; null if there is none.
     * Stock is NOT touched here (it was reserved at checkout). The UI prints the receipt.
     */
    public Order processNextOrder() {
        return orders.dequeue();
    }

    //                          DASHBOARD / STATS


    public void dashboard() {
        Product min = bst.findMin();
        Product max = bst.findMax();
        System.out.println("========== DASHBOARD ==========");
        System.out.println("Products (BST / Hash): " + bst.size() + " / " + hash.count()
                + (bst.size() == hash.count() ? "  [in sync]" : "  [** OUT OF SYNC **]"));
        System.out.println("Tree height (levels): " + bst.height());
        System.out.println("Tree leaves: " + bst.countLeaves());
        System.out.println("Min price: " + (min == null ? "N/A" : min.getPrice() + " EGP"));
        System.out.println("Max price: " + (max == null ? "N/A" : max.getPrice() + " EGP"));
        System.out.println("Cart lines: " + cart.count());
        System.out.println("Pending orders: " + orders.count());
        System.out.println("Recently viewed: " + history.count());
        System.out.println("Next product ID: " + ids.peekNextProductId());
        System.out.println("Next order ID: " + ids.peekNextOrderId());
        System.out.println("===============================");
    }

    public void displayTree() {
        bst.display();
    }

    public void displayStats() {
        bst.displayStats();
    }

    // =====================================================================
    //          Small read-only helpers / delegations (so the UI never
    //          touches the data structures directly)
    // =====================================================================

    public int getProductCount() {
        return bst.size();
    }

    @SuppressWarnings("unused")   // helper for the UI (Main); not called yet
    public int getCartLineCount() {
        return cart.count();
    }

    @SuppressWarnings("unused")   // helper for the UI (Main); not called yet
    public int getPendingOrderCount() {
        return orders.count();
    }

    @SuppressWarnings("unused")   // helper for the UI (Main); not called yet
    public int getHistoryCount() {
        return history.count();
    }

    public int getNextProductId() {
        return ids.peekNextProductId();
    }

    public int getNextOrderId() {
        return ids.peekNextOrderId();
    }

    public void displayHashTable() {
        hash.display();
    }

    public void displayOrderQueue() {
        orders.display();
    }

    // ---- package-private accessors: for StoreTest only ----
    ProductBST getBst()          { return bst; }
    ProductHashTable getHash()   { return hash; }
    ShoppingCart getCart()       { return cart; }
    OrderQueue getOrders()       { return orders; }
    RecentStack getHistory()     { return history; }

}
