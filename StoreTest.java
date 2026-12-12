public class StoreTest {

    static int passed = 0;
    static int failed = 0;

    /** Upper bound that means "every price" (own constant, no library value). */
    static final int ANY_MAX_PRICE = 1000000000;

    static final int SCENARIO_COUNT = 12;

    // ------------------------------------------------------------------
    // Tiny test helpers
    // ------------------------------------------------------------------

    static void check(String name, boolean cond, String blame) {
        if (cond) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name + "   <-- check: " + blame);
        }
    }

    static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    /** True if the array is in strictly ascending (price, id) order. */
    static boolean isAscending(Product[] a) {
        for (int i = 1; i < a.length; i++) {
            Product x = a[i - 1];
            Product y = a[i];
            if (x.getPrice() > y.getPrice()) return false;
            if (x.getPrice() == y.getPrice() && x.getProductId() >= y.getProductId()) return false;
        }
        return true;
    }

    /** BST and hash have the same count, and every BST product is the SAME object in the hash. */
    static boolean inSync(StoreService s) {
        Product[] all = s.getBst().searchRange(0, ANY_MAX_PRICE);
        if (all.length != s.getBst().size()) return false;
        if (s.getBst().size() != s.getHash().count()) return false;
        for (Product product : all) {
            if (s.getHash().search(product.getProductId()) != product) return false;
        }
        return true;
    }

    /** True if the array holds this exact object (same reference). */
    static boolean contains(Product[] arr, Product p) {
        for (Product item : arr) {
            if (item == p) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Scenarios
    // ------------------------------------------------------------------

    /** 1. Start empty: everything is safe; first IDs are 1001 and 5001. */
    static void scenario1() {
        section("1. Empty store");
        StoreService s = new StoreService();
        boolean safe = true;
        try {
            s.browseAscending();
            s.browseDescending();
            s.displayTree();
            s.displayStats();
            s.dashboard();
            s.displayCart();
            s.displayHashTable();
            s.displayOrderQueue();
            s.displayRecentlyViewed();
        } catch (RuntimeException e) {
            safe = false;
        }
        check("all displays are safe on an empty store", safe, "P2-P8 (some display() throws on empty)");
        check("searchByPrice -> empty array", s.searchByPrice(100).length == 0, "P2 searchPrice");
        check("filterByRange -> empty array", s.filterByRange(0, 1000).length == 0, "P4 searchRange");
        check("recommendClosest -> null", s.recommendClosest(100) == null, "P4 findClosest");
        check("recommendCheapest/Expensive -> empty",
                s.recommendCheapest(3).length == 0 && s.recommendExpensive(3).length == 0, "P4 topK");
        check("searchById -> null and no history push",
                s.searchById(Constants.FIRST_PRODUCT_ID) == null && s.getHistory().count() == 0,
                "P9 searchById");
        check("processNextOrder -> null", s.processNextOrder() == null, "P8 dequeue");
        check("checkout on empty cart -> ERR_CART_EMPTY", s.checkout() == Constants.ERR_CART_EMPTY, "P9 checkout");

        Product p = s.addProduct("Pen", "Office", 10, 5);
        check("first product ID is 1001", p != null && p.getProductId() == Constants.FIRST_PRODUCT_ID,
                "P1 IdGenerator / P9");
        if (p == null) return;   // the rest of this scenario needs a valid product
        s.addToCart(p.getProductId(), 1);
        check("first checkout succeeds", s.checkout() == Constants.OK, "P9 checkout");
        check("first order ID is 5001", s.getLastOrderId() == Constants.FIRST_ORDER_ID, "P1 IdGenerator / P9");
    }

    /** 2. Duplicate prices: searchByPrice returns all of them. */
    static void scenario2() {
        section("2. Duplicate prices");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 300, 1);
        Product b = s.addProduct("B", "Cat", 500, 1);
        Product c = s.addProduct("C", "Cat", 300, 1);
        Product d = s.addProduct("D", "Cat", 300, 1);
        Product[] r = s.searchByPrice(300);
        check("3 products with price 300 are found", r.length == 3, "P2 searchPrice");
        check("they are the same objects",
                contains(r, a) && contains(r, c) && contains(r, d) && !contains(r, b),
                "P2 searchPrice / P9 addProduct");
        check("full range is sorted by (price, id)", isAscending(s.filterByRange(0, ANY_MAX_PRICE)), "P2 compare");
        check("BST and hash in sync", inSync(s), "P9 addProduct");
        check("invalid price rejected (null)", s.addProduct("X", "Cat", 0, 1) == null, "P9 addProduct");
        check("negative stock rejected (null)", s.addProduct("X", "Cat", 10, -1) == null, "P9 addProduct");
        check("rejected products consume no ID",
                s.getNextProductId() == Constants.FIRST_PRODUCT_ID + 4, "P9 addProduct");
    }

    /** 3. IDs are never reused. */
    static void scenario3() {
        section("3. Delete then add: no ID reuse");
        StoreService s = new StoreService();
        s.addProduct("A", "Cat", 100, 1);
        Product b = s.addProduct("B", "Cat", 200, 1);
        s.addProduct("C", "Cat", 300, 1);
        check("remove 1002 -> OK", s.removeProduct(b.getProductId()) == Constants.OK, "P9 removeProduct");
        Product d = s.addProduct("D", "Cat", 400, 1);
        check("new product gets 1004, not 1002", d.getProductId() == Constants.FIRST_PRODUCT_ID + 3,
                "P1 IdGenerator");
        check("removed product is gone from hash", s.getHash().search(b.getProductId()) == null,
                "P9 / P6 remove");
        check("removed product is gone from BST", s.searchByPrice(200).length == 0, "P9 / P3 delete");
        check("removing a missing ID -> ERR_NOT_FOUND", s.removeProduct(9999) == Constants.ERR_NOT_FOUND,
                "P9 removeProduct");
        check("BST and hash in sync", inSync(s), "P9 removeProduct");
    }

    /** 4. Price update keeps BST order, hash keeps the same object. */
    static void scenario4() {
        section("4. Update price");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 1);
        Product b = s.addProduct("B", "Cat", 200, 1);
        Product c = s.addProduct("C", "Cat", 300, 1);
        check("update 100 -> 250 returns OK", s.updatePrice(a.getProductId(), 250) == Constants.OK,
                "P9 updatePrice");
        Product[] all = s.filterByRange(0, ANY_MAX_PRICE);
        check("inorder is still sorted", isAscending(all), "P9 updatePrice order / P3 delete");
        check("expected order is B(200), A(250), C(300)",
                all.length == 3 && all[0] == b && all[1] == a && all[2] == c, "P9 updatePrice");
        check("hash returns the SAME object", s.getHash().search(a.getProductId()) == a, "P9 (must not copy)");
        check("old price no longer found in BST", s.searchByPrice(100).length == 0,
                "P9 updatePrice (delete with old price)");
        check("new price found in BST", contains(s.searchByPrice(250), a), "P9 updatePrice (re-insert)");
        check("size unchanged", s.getBst().size() == 3, "P3 delete / P2 insert");
        check("price 0 rejected", s.updatePrice(a.getProductId(), 0) == Constants.ERR_INVALID_VALUE,
                "P9 updatePrice");
        check("price stays 250 after rejection", a.getPrice() == 250, "P9 updatePrice");
        check("unknown ID -> ERR_NOT_FOUND", s.updatePrice(9999, 10) == Constants.ERR_NOT_FOUND,
                "P9 updatePrice");
        check("negative stock rejected", s.updateStock(a.getProductId(), -1) == Constants.ERR_INVALID_VALUE,
                "P9 updateStock");
        check("valid stock update works",
                s.updateStock(a.getProductId(), 7) == Constants.OK && a.getStock() == 7, "P9 updateStock");
        check("BST and hash in sync", inSync(s), "P9");
    }

    /** 5. Removal is refused for items in the cart or in a pending order. */
    static void scenario5() {
        section("5. Reject removal (cart / pending order)");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 10);
        s.addToCart(a.getProductId(), 2);
        check("product in cart -> ERR_IN_CART", s.removeProduct(a.getProductId()) == Constants.ERR_IN_CART,
                "P7 contains / P9");
        check("nothing was deleted", s.getBst().size() == 1 && s.getHash().count() == 1,
                "P9 (check before delete)");
        s.removeFromCart(a.getProductId());
        s.addToCart(a.getProductId(), 2);
        check("checkout OK", s.checkout() == Constants.OK, "P9 checkout");
        check("product in pending order -> ERR_IN_PENDING_ORDER",
                s.removeProduct(a.getProductId()) == Constants.ERR_IN_PENDING_ORDER,
                "P8 containsProduct / P9");
        check("nothing was deleted", s.getBst().size() == 1 && s.getHash().count() == 1,
                "P9 (check before delete)");
        s.processNextOrder();
        check("after the order is processed, removal works",
                s.removeProduct(a.getProductId()) == Constants.OK, "P9");
        check("BST and hash in sync", inSync(s), "P9");
    }

    /** 6. Cart merging and stock limit. */
    static void scenario6() {
        section("6. Cart: merge quantities and stock limit");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 6);
        check("add 2 -> OK", s.addToCart(a.getProductId(), 2) == Constants.OK, "P9 addToCart");
        check("add 3 more -> OK", s.addToCart(a.getProductId(), 3) == Constants.OK, "P9 addToCart");
        check("cart has ONE line", s.getCart().count() == 1, "P7 addItem (must merge)");
        check("quantity is 5", s.getCart().getQuantity(a.getProductId()) == 5, "P7 addItem");
        check("5 + 2 > stock 6 -> ERR_INSUFFICIENT_STOCK",
                s.addToCart(a.getProductId(), 2) == Constants.ERR_INSUFFICIENT_STOCK, "P9 addToCart");
        check("quantity still 5 after rejection", s.getCart().getQuantity(a.getProductId()) == 5,
                "P9 addToCart");
        check("5 + 1 = stock -> OK", s.addToCart(a.getProductId(), 1) == Constants.OK, "P9 addToCart");
        check("qty 0 -> ERR_INVALID_VALUE", s.addToCart(a.getProductId(), 0) == Constants.ERR_INVALID_VALUE,
                "P9 addToCart");
        check("negative qty -> ERR_INVALID_VALUE",
                s.addToCart(a.getProductId(), -3) == Constants.ERR_INVALID_VALUE, "P9 addToCart");
        check("unknown product -> ERR_NOT_FOUND", s.addToCart(9999, 1) == Constants.ERR_NOT_FOUND,
                "P9 addToCart");
        check("remove from cart -> OK", s.removeFromCart(a.getProductId()) == Constants.OK,
                "P9 / P7 removeItem");
        check("remove again -> ERR_NOT_FOUND", s.removeFromCart(a.getProductId()) == Constants.ERR_NOT_FOUND,
                "P9 / P7 removeItem");
        Product out = s.addProduct("Empty", "Cat", 50, 0);
        check("out-of-stock product cannot be added to cart",
                s.addToCart(out.getProductId(), 1) == Constants.ERR_INSUFFICIENT_STOCK, "P9 addToCart");
    }

    /** 7. Successful checkout. */
    static void scenario7() {
        section("7. Checkout success");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 10);
        Product b = s.addProduct("B", "Cat", 250, 4);
        s.addToCart(a.getProductId(), 3);
        s.addToCart(b.getProductId(), 1);
        check("checkout -> OK", s.checkout() == Constants.OK, "P9 checkout");
        check("stock of A reduced 10 -> 7", a.getStock() == 7, "P9 checkout");
        check("stock of B reduced 4 -> 3", b.getStock() == 3, "P9 checkout");
        check("cart cleared", s.getCart().isEmpty() && s.getCart().count() == 0, "P9 / P7 clear");
        check("one pending order", s.getOrders().count() == 1, "P8 enqueue");
        Order o = s.getOrders().peek();
        check("order ID is 5001", o != null && o.getOrderId() == Constants.FIRST_ORDER_ID, "P9 / P1");
        check("lastOrderId is readable", s.getLastOrderId() == Constants.FIRST_ORDER_ID, "P9");
        check("order has 2 lines and total 3*100 + 250 = 550",
                o != null && o.getItemCount() == 2 && o.getTotal() == 550, "P9 checkout / P1 Order");
        check("order items keep names and prices",
                o != null && o.getItem(0).getName().equals("A") && o.getItem(0).getUnitPrice() == 100,
                "P9 checkout");
    }

    /** 8. Failed checkout changes nothing. */
    static void scenario8() {
        section("8. Checkout failure changes nothing");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 5);
        Product b = s.addProduct("B", "Cat", 200, 2);
        s.addToCart(a.getProductId(), 2);
        s.addToCart(b.getProductId(), 2);
        s.updateStock(b.getProductId(), 1);   // admin lowers stock after the cart was filled
        check("checkout -> ERR_INSUFFICIENT_STOCK", s.checkout() == Constants.ERR_INSUFFICIENT_STOCK,
                "P9 checkout");
        check("stock of A unchanged (5)", a.getStock() == 5, "P9 (validate before changing)");
        check("stock of B unchanged (1)", b.getStock() == 1, "P9 (validate before changing)");
        check("cart unchanged (2 lines)", s.getCart().count() == 2, "P9 (do not clear on failure)");
        check("no order queued", s.getOrders().count() == 0, "P9");
        check("order ID not consumed", s.getNextOrderId() == Constants.FIRST_ORDER_ID,
                "P9 (call nextOrderId only after validation)");

        // queue full
        StoreService q = new StoreService();
        Product p = q.addProduct("P", "Cat", 10, 100);
        for (int i = 0; i < Constants.ORDER_QUEUE_CAPACITY; i++) {
            q.addToCart(p.getProductId(), 1);
            q.checkout();
        }
        check("queue is full", q.getOrders().isFull(), "P8 / P9");
        int nextId = q.getNextOrderId();
        int stockBefore = p.getStock();
        q.addToCart(p.getProductId(), 2);
        check("checkout -> ERR_QUEUE_FULL", q.checkout() == Constants.ERR_QUEUE_FULL, "P9 checkout");
        check("stock unchanged", p.getStock() == stockBefore, "P9");
        check("cart unchanged", q.getCart().getQuantity(p.getProductId()) == 2, "P9");
        check("order ID not consumed", q.getNextOrderId() == nextId, "P9");
        check("queue still holds " + Constants.ORDER_QUEUE_CAPACITY + " orders",
                q.getOrders().count() == Constants.ORDER_QUEUE_CAPACITY, "P8 / P9");
    }

    /** 9. Pending orders keep the old price. */
    static void scenario9() {
        section("9. Price change after checkout");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 10);
        s.addToCart(a.getProductId(), 2);
        s.checkout();
        s.updatePrice(a.getProductId(), 150);
        Order o = s.getOrders().peek();
        check("pending order still shows old unit price 100", o.getItem(0).getUnitPrice() == 100,
                "P1 OrderItem snapshot / P9");
        check("pending order line subtotal is still 200", o.getItem(0).getSubtotal() == 200,
                "P1 OrderItem getSubtotal");
        check("pending order total is still 200", o.getTotal() == 200, "P9 checkout");
        check("product itself now costs 150", a.getPrice() == 150, "P9 updatePrice");

        boolean printed = true;
        System.out.println("  (visual) receipt below must show price 100, not 150:");
        try {
            o.printReceipt();
        } catch (RuntimeException e) {
            printed = false;
        }
        check("printReceipt does not crash", printed, "P1 printReceipt");
    }

    /** 10. FIFO processing; stock is not reduced again. */
    static void scenario10() {
        section("10. Process orders in FIFO order");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 10);
        s.addToCart(a.getProductId(), 1);
        s.checkout();
        s.addToCart(a.getProductId(), 2);
        s.checkout();
        s.addToCart(a.getProductId(), 3);
        s.checkout();
        check("stock reduced at checkout: 10 - 6 = 4", a.getStock() == 4, "P9 checkout");
        Order o1 = s.processNextOrder();
        Order o2 = s.processNextOrder();
        Order o3 = s.processNextOrder();
        check("1st processed is 5001", o1 != null && o1.getOrderId() == 5001, "P8 dequeue (FIFO)");
        check("2nd processed is 5002", o2 != null && o2.getOrderId() == 5002, "P8 dequeue (FIFO)");
        check("3rd processed is 5003", o3 != null && o3.getOrderId() == 5003, "P8 dequeue (FIFO)");
        check("4th -> null (no pending orders)", s.processNextOrder() == null, "P8 dequeue");
        check("stock NOT reduced again (still 4)", a.getStock() == 4, "P9 processNextOrder");

        // wrap-around: fill, process 2, add 2 more
        StoreService w = new StoreService();
        Product p = w.addProduct("P", "Cat", 10, 100);
        for (int i = 0; i < Constants.ORDER_QUEUE_CAPACITY; i++) {
            w.addToCart(p.getProductId(), 1);
            w.checkout();
        }
        w.processNextOrder();
        w.processNextOrder();
        w.addToCart(p.getProductId(), 1);
        boolean ok1 = w.checkout() == Constants.OK;
        w.addToCart(p.getProductId(), 1);
        boolean ok2 = w.checkout() == Constants.OK;
        check("queue wraps around and accepts 2 more orders", ok1 && ok2 && w.getOrders().isFull(),
                "P8 enqueue (wrap-around)");
        Order next = w.processNextOrder();
        check("order after wrap-around is still FIFO (5003 first)",
                next != null && next.getOrderId() == Constants.FIRST_ORDER_ID + 2, "P8 dequeue");
    }

    /** 11. History stack. */
    static void scenario11() {
        section("11. Recently viewed (stack)");
        StoreService s = new StoreService();
        Product p = s.addProduct("P", "Cat", 10, 1);
        for (int i = 0; i < Constants.HISTORY_CAPACITY; i++) {
            s.searchById(p.getProductId());
        }
        check("after " + Constants.HISTORY_CAPACITY + " lookups the stack is full",
                s.getHistory().count() == Constants.HISTORY_CAPACITY, "P8 push");
        s.searchById(p.getProductId());
        check("11th lookup clears the stack and leaves exactly 1", s.getHistory().count() == 1,
                "P8 push (full clear)");

        s.searchById(9999);
        check("failed lookup does not push", s.getHistory().count() == 1, "P9 searchById");
        s.searchByPrice(10);
        s.recommendClosest(10);
        s.recommendCheapest(1);
        check("price search / recommendations do not push", s.getHistory().count() == 1, "P9");

        StoreService t = new StoreService();
        Product alpha = t.addProduct("Alpha", "Cat", 10, 1);
        Product beta = t.addProduct("Beta", "Cat", 20, 1);
        t.searchById(alpha.getProductId());
        t.searchById(beta.getProductId());
        check("stack holds the most recent first (Beta, then Alpha)",
                t.getHistory().count() == 2
                        && t.getHistory().getAt(0) == beta.getProductId()
                        && t.getHistory().getAt(1) == alpha.getProductId(),
                "P8 getAt / P9 searchById");

        t.removeProduct(alpha.getProductId());
        check("deleted product is gone from the hash (so display must skip it)",
                t.getHash().search(alpha.getProductId()) == null, "P9 removeProduct");

        boolean safe = true;
        System.out.println("  (visual) only Beta must be listed below, Alpha must be skipped:");
        try {
            t.displayRecentlyViewed();
        } catch (RuntimeException e) {
            safe = false;
        }
        check("displayRecentlyViewed works with a deleted product in history", safe,
                "P9 displayRecentlyViewed (null from hash)");

        t.removeProduct(beta.getProductId());
        safe = true;
        System.out.println("  (visual) every viewed product is deleted, a friendly message must appear:");
        try {
            t.displayRecentlyViewed();
        } catch (RuntimeException e) {
            safe = false;
        }
        check("displayRecentlyViewed works when all viewed products are deleted", safe,
                "P9 displayRecentlyViewed");
    }

    /** 12. Recommendations. */
    static void scenario12() {
        section("12. Recommendations");
        StoreService s = new StoreService();
        Product a = s.addProduct("A", "Cat", 100, 0);   // out of stock
        Product b = s.addProduct("B", "Cat", 100, 5);   // same price, higher ID
        Product c = s.addProduct("C", "Cat", 200, 5);
        Product d = s.addProduct("D", "Cat", 400, 5);
        check("closest to 150 (tie 100 vs 200) -> price 100",
                s.recommendClosest(150).getPrice() == 100, "P4 findClosest tie-break");
        check("tie on price -> lower ID (A)", s.recommendClosest(150) == a, "P4 findClosest tie-break");
        check("closest to 190 -> 200", s.recommendClosest(190) == c, "P4 findClosest");
        check("closest to 10000 -> 400", s.recommendClosest(10000) == d, "P4 findClosest");
        Product[] cheap = s.recommendCheapest(2);
        check("2 cheapest = A, B (out-of-stock included)",
                cheap.length == 2 && cheap[0] == a && cheap[1] == b, "P4 topKCheapest");
        check("out-of-stock product is marked", cheap[0].toString().contains("OUT OF STOCK"),
                "P1 Product.toString");
        check("in-stock product is not marked", !b.toString().contains("OUT OF STOCK"),
                "P1 Product.toString");
        Product[] exp = s.recommendExpensive(2);
        check("2 most expensive = D, C", exp.length == 2 && exp[0] == d && exp[1] == c, "P4 topKExpensive");
        check("K larger than catalog -> all products", s.recommendCheapest(50).length == 4, "P4 topK");
        check("K = 0 -> empty array", s.recommendCheapest(0).length == 0 && s.recommendExpensive(0).length == 0,
                "P4 topK");
        check("range [100,200] is inclusive -> 3 products", s.filterByRange(100, 200).length == 3,
                "P4 searchRange");
        check("range with min > max -> empty array", s.filterByRange(500, 100).length == 0, "P4 searchRange");
        check("recommendations never change the history", s.getHistory().count() == 0, "P9");
    }

    // ------------------------------------------------------------------
    // Runner: one crash (null pointer, bad index...) does not stop the others
    // ------------------------------------------------------------------

    static void runScenario(int n) {
        switch (n) {
            case 1:  scenario1();  break;
            case 2:  scenario2();  break;
            case 3:  scenario3();  break;
            case 4:  scenario4();  break;
            case 5:  scenario5();  break;
            case 6:  scenario6();  break;
            case 7:  scenario7();  break;
            case 8:  scenario8();  break;
            case 9:  scenario9();  break;
            case 10: scenario10(); break;
            case 11: scenario11(); break;
            case 12: scenario12(); break;
            default: break;
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= SCENARIO_COUNT; n++) {
            try {
                runScenario(n);
            } catch (RuntimeException e) {
                failed++;
                System.out.println("  FAIL  scenario " + n + " crashed with " + e
                        + "   <-- the exception shows which class to check");
            }
        }

        System.out.println();
        System.out.println("=====================================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println(failed == 0 ? "ALL SCENARIOS PASSED" : "SOME CHECKS FAILED - see FAIL lines above");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
