public class BSTTest {

    static int passed = 0, failed = 0;

    // ---------- tiny test framework ----------
    static void check(String name, boolean cond, String blame) {
        if (cond) {
            passed++;
            System.out.println("  PASS: " + name);
        } else {
            failed++;
            System.out.println("  FAIL: " + name + "   <-- check work of " + blame);
        }
    }

    static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    // ---------- helpers ----------
    static Product mk(int id, int price) {
        return new Product(id, "Item" + id, "Test", price, 5);
    }

    /** Builds a tree by inserting the prices in order; IDs are 1001, 1002, ... */
    static ProductBST build(int... prices) {
        ProductBST t = new ProductBST();
        for (int i = 0; i < prices.length; i++) t.insert(mk(1001 + i, prices[i]));
        return t;
    }

    /** Walks the nodes directly (independent of P3's inorder) and checks strict (price, id) order + node count. */
    static boolean sortedOk(ProductBST t) {
        Product[] a = new Product[t.size()];
        int n = walk(t.getRoot(), a, 0);
        if (n != t.size()) return false;
        for (int i = 1; i < n; i++) {
            Product x = a[i - 1], y = a[i];
            boolean before = x.getPrice() < y.getPrice()
                    || (x.getPrice() == y.getPrice() && x.getProductId() < y.getProductId());
            if (!before) return false;
        }
        return true;
    }

    static int walk(BSTNode n, Product[] out, int i) {
        if (n == null) return i;
        i = walk(n.left, out, i);
        if (i < out.length) out[i] = n.product;
        i++;
        return walk(n.right, out, i);
    }

    static boolean idsAre(Product[] arr, int... ids) {
        if (arr == null || arr.length != ids.length) return false;
        for (int i = 0; i < ids.length; i++) if (arr[i].getProductId() != ids[i]) return false;
        return true;
    }

    static boolean pricesAre(Product[] arr, int... prices) {
        if (arr == null || arr.length != prices.length) return false;
        for (int i = 0; i < prices.length; i++) if (arr[i].getPrice() != prices[i]) return false;
        return true;
    }

    static boolean isEmptyArray(Product[] r) {
        return r != null && r.length == 0;
    }

    // ---------- tests ----------
    static void testEmpty() {
        section("1. Empty tree - everything must be safe");
        ProductBST t = new ProductBST();
        boolean safe = true;
        try {
            int emptySize = t.size();
            check("isEmpty, size 0, height 0, leaves 0",
                    t.isEmpty() && emptySize == 0 && t.height() == 0 && t.countLeaves() == 0, "P2");
            check("findMin / findMax are null", t.findMin() == null && t.findMax() == null, "P2");
            check("searchPrice -> empty array (not null)", isEmptyArray(t.searchPrice(100)), "P2");
            check("searchRange -> empty array (not null)", isEmptyArray(t.searchRange(1, 1000)), "P4");
            check("findClosest -> null", t.findClosest(500) == null, "P4");
            check("topK (both) -> empty arrays", isEmptyArray(t.topKCheapest(3)) && isEmptyArray(t.topKExpensive(3)), "P4");
            check("delete on empty returns false", !t.delete(mk(1001, 100)), "P3");
            t.inorder(); t.preorder(); t.postorder(); t.inorderDescending();
            t.display();
            t.displayStats();
        } catch (Exception e) {
            safe = false;
            System.out.println("  Exception: " + e);
        }
        check("no exception on empty tree", safe, "whoever's method threw (see message above)");
    }

    static void testShapes() {
        section("2. Skewed, random and hand-drawn trees (size / height / leaves)");
        ProductBST asc = build(100, 200, 300, 400, 500);
        check("ascending insert: height 5, leaves 1", asc.height() == 5 && asc.countLeaves() == 1, "P2");
        check("ascending insert: min 100, max 500, sorted",
                asc.findMin().getPrice() == 100 && asc.findMax().getPrice() == 500 && sortedOk(asc), "P2");

        ProductBST desc = build(500, 400, 300, 200, 100);
        check("descending insert: height 5, leaves 1", desc.height() == 5 && desc.countLeaves() == 1, "P2");
        check("descending insert: min 100, max 500, sorted",
                desc.findMin().getPrice() == 100 && desc.findMax().getPrice() == 500 && sortedOk(desc), "P2");

        ProductBST one = build(777);
        check("single node: size 1, height 1, leaves 1, min == max",
                one.size() == 1 && one.height() == 1 && one.countLeaves() == 1 && one.findMin() == one.findMax(), "P2");

        ProductBST rnd = build(450, 120, 980, 15, 300, 700, 1200, 60, 250, 5);
        check("random order: size 10, sorted, min 5, max 1200",
                rnd.size() == 10 && sortedOk(rnd) && rnd.findMin().getPrice() == 5 && rnd.findMax().getPrice() == 1200, "P2");

        ProductBST a = build(1000, 500, 1500);                 // 1000 root, 500 left, 1500 right
        check("3-node tree: height 2, leaves 2", a.height() == 2 && a.countLeaves() == 2, "P2");

        ProductBST b = build(400, 200, 600, 100, 300, 500, 700); // perfect tree of 7
        check("perfect 7-node tree: height 3, leaves 4", b.size() == 7 && b.height() == 3 && b.countLeaves() == 4, "P2");

        ProductBST c = build(50, 30, 70, 40);                  // 50 -> 30 -> 40 and 70
        check("zig-zag tree: height 3, leaves 2 (40 and 70)", c.height() == 3 && c.countLeaves() == 2, "P2");

        System.out.println("  Visual check (1500 on top, 1000 middle, 500 bottom):");
        a.display();
        a.displayStats();
    }

    static void testEqualPrices() {
        section("3. Equal prices + searchPrice (3+ matches)");
        ProductBST t = new ProductBST();
        t.insert(mk(1003, 300));
        t.insert(mk(1001, 300));   // smaller id -> left
        t.insert(mk(1005, 300));   // larger id  -> right
        t.insert(mk(1002, 300));
        t.insert(mk(1004, 300));
        t.insert(mk(1006, 100));
        t.insert(mk(1007, 900));

        check("size 7, sorted with duplicates", t.size() == 7 && sortedOk(t), "P2");
        check("searchPrice(300) finds all 5, ordered by id", idsAre(t.searchPrice(300), 1001, 1002, 1003, 1004, 1005), "P2");
        check("searchPrice(100) -> 1 match", t.searchPrice(100).length == 1, "P2");
        check("searchPrice(555) -> empty array (not null)", isEmptyArray(t.searchPrice(555)), "P2");
        check("spec example 500,300,700,300: two 300s found", build(500, 300, 700, 300).searchPrice(300).length == 2, "P2");
    }

    static void testDelete() {
        section("4. Delete (leaf, one child, two children, root, equal prices)");
        ProductBST t = build(500, 300, 700, 200, 400, 600, 800);

        check("delete leaf (200)", t.delete(t.searchPrice(200)[0]) && t.size() == 6
                && t.searchPrice(200).length == 0 && sortedOk(t), "P3");
        check("delete one-child node (300, keeps 400)", t.delete(t.searchPrice(300)[0]) && t.size() == 5
                && t.searchPrice(300).length == 0 && t.searchPrice(400).length == 1 && sortedOk(t), "P3");
        check("delete two-children node (700, keeps 600 & 800)", t.delete(t.searchPrice(700)[0]) && t.size() == 4
                && t.searchPrice(700).length == 0 && t.searchPrice(600).length == 1
                && t.searchPrice(800).length == 1 && sortedOk(t), "P3");

        Product oldRoot = t.getRoot().product;
        check("delete root", t.delete(oldRoot) && t.size() == 3 && sortedOk(t)
                && t.getRoot().product != oldRoot, "P3");
        check("delete non-existent -> false, size unchanged", !t.delete(mk(9999, 12345)) && t.size() == 3, "P3");

        // equal price: delete 1005 only, keep 1002
        ProductBST e = new ProductBST();
        Product p1005 = mk(1005, 300);
        e.insert(mk(1001, 500));
        e.insert(mk(1002, 300));
        e.insert(p1005);
        e.insert(mk(1003, 700));
        check("delete equal-price node 1005: only 1002 remains at 300",
                e.delete(p1005) && idsAre(e.searchPrice(300), 1002) && e.size() == 3 && sortedOk(e), "P3");

        // delete the root again and again until empty
        ProductBST all = build(40, 20, 60, 10, 30, 50, 70, 30, 30);
        int expected = all.size();
        boolean ok = true;
        while (all.getRoot() != null && ok) {
            ok = all.delete(all.getRoot().product);
            expected--;
            ok = ok && all.size() == expected && sortedOk(all);
        }
        check("delete root repeatedly until empty (size & order OK every step)",
                ok && all.isEmpty() && all.height() == 0, "P3");
    }

    static void testTraversals() {
        section("5. Traversals (visual check)");
        ProductBST t = build(400, 200, 600, 100, 300);
        System.out.println("  inorder (ascending):");
        t.inorder();
        System.out.println("  inorderDescending:");
        t.inorderDescending();
        System.out.println("  preorder (root 400 first):");
        t.preorder();
        System.out.println("  postorder (root 400 last):");
        t.postorder();
    }

    static void testRange() {
        section("6. searchRange");
        ProductBST t = new ProductBST();      // duplicates on both boundaries, on both sides of nodes
        t.insert(mk(1003, 200)); t.insert(mk(1001, 200)); t.insert(mk(1005, 200));
        t.insert(mk(1002, 100));
        t.insert(mk(1004, 300)); t.insert(mk(1007, 300)); t.insert(mk(1006, 300));
        t.insert(mk(1008, 50));
        t.insert(mk(1009, 400));

        check("[200,300] inclusive on both edges, ascending by price then id",
                idsAre(t.searchRange(200, 300), 1001, 1003, 1005, 1004, 1006, 1007), "P4");
        check("[200,200] -> all three 200s", idsAre(t.searchRange(200, 200), 1001, 1003, 1005), "P4");
        check("[300,300] -> all three 300s", idsAre(t.searchRange(300, 300), 1004, 1006, 1007), "P4");
        check("wide range -> all 9, ascending",
                pricesAre(t.searchRange(0, 10000), 50, 100, 200, 200, 200, 300, 300, 300, 400), "P4");
        check("range with no products -> empty array (not null)", isEmptyArray(t.searchRange(101, 199)), "P4");
        check("min > max -> empty array (not null)", isEmptyArray(t.searchRange(300, 200)), "P4");
        check("edges only: [400,9999] -> 1009, [1,50] -> 1008",
                idsAre(t.searchRange(400, 9999), 1009) && idsAre(t.searchRange(1, 50), 1008), "P4");
    }

    static void testClosest() {
        section("7. findClosest");
        ProductBST t = build(100, 200, 400);
        check("budget 150: tie 100 vs 200 -> lower price (100)", t.findClosest(150).getPrice() == 100, "P4");
        check("budget 300: tie 200 vs 400 -> 200", t.findClosest(300).getPrice() == 200, "P4");
        check("budget 200: exact match", t.findClosest(200).getPrice() == 200, "P4");
        check("budget 0 -> 100, budget 99999 -> 400, budget 390 -> 400",
                t.findClosest(0).getPrice() == 100 && t.findClosest(99999).getPrice() == 400
                        && t.findClosest(390).getPrice() == 400, "P4");

        ProductBST d = new ProductBST();      // equal prices: lowest ID wins
        d.insert(mk(1005, 200)); d.insert(mk(1002, 200)); d.insert(mk(1009, 200)); d.insert(mk(1001, 500));
        check("exact price with duplicates -> lowest ID (1002)", d.findClosest(200).getProductId() == 1002, "P4");
        check("closest price with duplicates -> lowest ID (1002)", d.findClosest(210).getProductId() == 1002, "P4");

        ProductBST e = new ProductBST();      // tie in distance, duplicates on the lower price
        e.insert(mk(1004, 100)); e.insert(mk(1003, 100)); e.insert(mk(1001, 200));
        Product c = e.findClosest(150);
        check("tie in distance with duplicate lower prices -> price 100, id 1003",
                c != null && c.getPrice() == 100 && c.getProductId() == 1003, "P4");
    }

    static void testTopK() {
        section("8. topKCheapest / topKExpensive");
        ProductBST t = build(500, 300, 700, 100, 400, 600, 900);
        check("cheapest 3 -> 100, 300, 400", pricesAre(t.topKCheapest(3), 100, 300, 400), "P4");
        check("expensive 3 -> 900, 700, 600", pricesAre(t.topKExpensive(3), 900, 700, 600), "P4");
        check("K > size -> all 7 ascending",
                pricesAre(t.topKCheapest(100), 100, 300, 400, 500, 600, 700, 900), "P4");
        check("K > size -> all 7 descending",
                pricesAre(t.topKExpensive(100), 900, 700, 600, 500, 400, 300, 100), "P4");
        check("K = 0 -> empty arrays", isEmptyArray(t.topKCheapest(0)) && isEmptyArray(t.topKExpensive(0)), "P4");
        check("K < 0 -> empty arrays", isEmptyArray(t.topKCheapest(-2)) && isEmptyArray(t.topKExpensive(-2)), "P4");

        ProductBST d = new ProductBST();      // duplicates: ordered by id inside an equal price
        d.insert(mk(1003, 200)); d.insert(mk(1001, 200)); d.insert(mk(1002, 200)); d.insert(mk(1004, 50));
        check("cheapest 3 with duplicates -> 1004, 1001, 1002", idsAre(d.topKCheapest(3), 1004, 1001, 1002), "P4");
        check("expensive 2 with duplicates -> 1003, 1002", idsAre(d.topKExpensive(2), 1003, 1002), "P4");
    }

    // ---------- main ----------
    public static void main(String[] args) {
        System.out.println("##### BSTTest #####");
        testEmpty();
        testShapes();
        testEqualPrices();
        testDelete();
        testTraversals();
        testRange();
        testClosest();
        testTopK();

        System.out.println();
        System.out.println("===================================");
        System.out.println("PASSED: " + passed + "   FAILED: " + failed);
        System.out.println(failed == 0 ? "ALL TESTS PASSED"
                : "SOME TESTS FAILED - see the 'check work of Px' hints above");
    }
}
