
public class ProductBST {

    private BSTNode root;
    private int size;

    /** Nodes visited by the last topKCheapest/topKExpensive call (used by tests; safe to delete). */
    int lastTopKVisits = 0;

    public ProductBST() {
        root = null;
        size = 0;
    }

    // =====================================================================
    //                           CORE
    // =====================================================================


    int compare(Product a, Product b) {
        if (a.getPrice() != b.getPrice()) {
            return a.getPrice() < b.getPrice() ? -1 : 1;
        }
        if (a.getProductId() != b.getProductId()) {
            return a.getProductId() < b.getProductId() ? -1 : 1;
        }
        return 0;
    }

    /** Iterative insert. A product with an identical key (same price AND same ID) is ignored. */
    public void insert(Product p) {
        if (p == null) return;
        BSTNode newNode = new BSTNode(p);
        if (root == null) {
            root = newNode;
            size++;
            return;
        }
        BSTNode cur = root;
        while (true) {
            int c = compare(p, cur.product);
            if (c == 0) return;                      // same key already in the tree
            if (c < 0) {
                if (cur.left == null) { cur.left = newNode; break; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = newNode; break; }
                cur = cur.right;
            }
        }
        size++;
    }


    public Product[] searchPrice(int price) {
        Product[] buffer = new Product[size];        // at most 'size' matches
        int found = collectPrice(root, price, buffer, 0);
        Product[] result = new Product[found];       // exact size, manual copy
        for (int i = 0; i < found; i++) result[i] = buffer[i];
        return result;
    }

    /** Fills buffer starting at index 'count' (ascending key order). Returns the new count. */
    private int collectPrice(BSTNode node, int price, Product[] buffer, int count) {
        if (node == null) return count;
        int nodePrice = node.product.getPrice();
        if (price < nodePrice) {
            return collectPrice(node.left, price, buffer, count);
        }
        if (price > nodePrice) {
            return collectPrice(node.right, price, buffer, count);
        }
        // price == nodePrice: matches may be in both subtrees
        count = collectPrice(node.left, price, buffer, count);
        buffer[count++] = node.product;
        count = collectPrice(node.right, price, buffer, count);
        return count;
    }

    /** Leftmost node = cheapest (lowest ID among equal prices). Null if empty. */
    public Product findMin() {
        if (root == null) return null;
        BSTNode cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.product;
    }

    /** Rightmost node = most expensive (highest ID among equal prices). Null if empty. */
    public Product findMax() {
        if (root == null) return null;
        BSTNode cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.product;
    }

    /** Number of nodes. */
    public int size() { return size; }

    public boolean isEmpty() { return root == null; }

    /** Height in levels: empty = 0, single node = 1. */
    public int height() { return height(root); }

    private int height(BSTNode node) {
        if (node == null) return 0;
        int l = height(node.left);
        int r = height(node.right);
        return 1 + (l > r ? l : r);
    }

    /** Nodes with no children. Empty tree = 0. */
    public int countLeaves() { return countLeaves(root); }

    private int countLeaves(BSTNode node) {
        if (node == null) return 0;
        if (node.left == null && node.right == null) return 1;
        return countLeaves(node.left) + countLeaves(node.right);
    }

    /** Package-visible: for display and tests. */
    BSTNode getRoot() { return root; }

    // =====================================================================
    //                    DELETE + TRAVERSALS
    // =====================================================================


    public boolean delete(Product p) {
        if (p == null || root == null) return false;
        if (!containsKey(p)) return false;
        root = deleteNode(root, p);
        size--;
        return true;
    }

    /** True if a node with exactly this key (price, id) exists. */
    private boolean containsKey(Product p) {
        BSTNode cur = root;
        while (cur != null) {
            int c = compare(p, cur.product);
            if (c == 0) return true;
            cur = (c < 0) ? cur.left : cur.right;
        }
        return false;
    }

    /** Recursive helper. Cases: leaf / one child / two children (inorder successor). */
    BSTNode deleteNode(BSTNode node, Product p) {
        if (node == null) return null;
        int c = compare(p, node.product);
        if (c < 0) {
            node.left = deleteNode(node.left, p);
        } else if (c > 0) {
            node.right = deleteNode(node.right, p);
        } else {
            if (node.left == null && node.right == null) return null;   // leaf
            if (node.left == null) return node.right;                    // one child
            if (node.right == null) return node.left;                    // one child
            // two children: min of right subtree replaces this node's product
            BSTNode succ = node.right;
            while (succ.left != null) succ = succ.left;
            node.product = succ.product;
            node.right = deleteNode(node.right, succ.product);
        }
        return node;
    }

    /** Ascending by price (then ID). */
    public void inorder() { inorder(root); }

    private void inorder(BSTNode n) {
        if (n == null) return;
        inorder(n.left);
        System.out.println(n.product);
        inorder(n.right);
    }

    /** Root, left, right. */
    public void preorder() { preorder(root); }

    private void preorder(BSTNode n) {
        if (n == null) return;
        System.out.println(n.product);
        preorder(n.left);
        preorder(n.right);
    }

    /** Left, right, root. */
    public void postorder() { postorder(root); }

    private void postorder(BSTNode n) {
        if (n == null) return;
        postorder(n.left);
        postorder(n.right);
        System.out.println(n.product);
    }

    /** Right, node, left. Used for "browse descending". */
    public void inorderDescending() { inorderDescending(root); }

    private void inorderDescending(BSTNode n) {
        if (n == null) return;
        inorderDescending(n.right);
        System.out.println(n.product);
        inorderDescending(n.left);
    }

    // =====================================================================
    //                    ADVANCED QUERIES
    // =====================================================================


    public Product[] searchRange(int min, int max) {
        if (min > max || root == null) return new Product[0];
        Product[] buffer = new Product[size];
        int found = collectRange(root, min, max, buffer, 0);
        Product[] result = new Product[found];
        for (int i = 0; i < found; i++) result[i] = buffer[i];
        return result;
    }

    private int collectRange(BSTNode node, int min, int max, Product[] buffer, int count) {
        if (node == null) return count;
        int price = node.product.getPrice();
        if (price >= min) {
            count = collectRange(node.left, min, max, buffer, count);
        }
        if (price >= min && price <= max) {
            buffer[count++] = node.product;
        }
        if (price <= max) {
            count = collectRange(node.right, min, max, buffer, count);
        }
        return count;
    }

    /**
     * Product whose price is closest to budget.
     * Tie on distance: lower price wins; tie on price: lower ID wins. Null if empty.
     * Walks down once to find the best PRICE, then returns the lowest-ID product with that price.
     */
    public Product findClosest(int budget) {
        if (root == null) return null;
        int bestPrice = root.product.getPrice();
        BSTNode cur = root;
        while (cur != null) {
            int price = cur.product.getPrice();
            if (isBetterPrice(price, bestPrice, budget)) bestPrice = price;
            if (budget < price) {
                cur = cur.left;
            } else if (budget > price) {
                cur = cur.right;
            } else {
                break;                                   // exact price found: distance 0
            }
        }
        return lowestIdWithPrice(bestPrice);
    }

    /** True if 'candidate' is closer to budget than 'best' (tie: the lower price is better). */
    private boolean isBetterPrice(int candidate, int best, int budget) {
        int dc = candidate > budget ? candidate - budget : budget - candidate;
        int db = best > budget ? best - budget : budget - best;
        if (dc != db) return dc < db;
        return candidate < best;
    }

    /** Leftmost node with this exact price (= lowest ID). Null if none. */
    private Product lowestIdWithPrice(int price) {
        BSTNode cur = root;
        Product found = null;
        while (cur != null) {
            int p = cur.product.getPrice();
            if (price < p) {
                cur = cur.left;
            } else if (price > p) {
                cur = cur.right;
            } else {
                found = cur.product;                     // equal price: a smaller ID may still be on the left
                cur = cur.left;
            }
        }
        return found;
    }

    /** First K in inorder; stops as soon as K are collected. k <= 0 -> empty array. */
    public Product[] topKCheapest(int k) {
        lastTopKVisits = 0;
        if (k <= 0 || root == null) return new Product[0];
        int limit = k < size ? k : size;
        Product[] buffer = new Product[limit];
        int found = collectCheapest(root, buffer, 0, limit);
        return exactCopy(buffer, found);
    }

    private int collectCheapest(BSTNode node, Product[] buffer, int count, int limit) {
        if (node == null || count >= limit) return count;
        lastTopKVisits++;
        count = collectCheapest(node.left, buffer, count, limit);
        if (count < limit) {
            buffer[count++] = node.product;
            count = collectCheapest(node.right, buffer, count, limit);
        }
        return count;
    }

    /** First K in reverse inorder (most expensive first); stops as soon as K are collected. */
    public Product[] topKExpensive(int k) {
        lastTopKVisits = 0;
        if (k <= 0 || root == null) return new Product[0];
        int limit = k < size ? k : size;
        Product[] buffer = new Product[limit];
        int found = collectExpensive(root, buffer, 0, limit);
        return exactCopy(buffer, found);
    }

    private int collectExpensive(BSTNode node, Product[] buffer, int count, int limit) {
        if (node == null || count >= limit) return count;
        lastTopKVisits++;
        count = collectExpensive(node.right, buffer, count, limit);
        if (count < limit) {
            buffer[count++] = node.product;
            count = collectExpensive(node.left, buffer, count, limit);
        }
        return count;
    }

    private Product[] exactCopy(Product[] buffer, int count) {
        Product[] result = new Product[count];
        for (int i = 0; i < count; i++) result[i] = buffer[i];
        return result;
    }

    // =====================================================================
    //                  DISPLAY + STATS
    // =====================================================================

    /**
     * Prints the tree sideways (reverse inorder, indented by depth):
     * right child on top, root on the left, left child at the bottom. Line format: price (ID).
     */
    public void display() {
        if (root == null) {
            System.out.println("Tree is empty.");
            return;
        }
        displayNode(root, 0);
    }

    private void displayNode(BSTNode node, int depth) {
        if (node == null) return;
        displayNode(node.right, depth + 1);
        for (int i = 0; i < depth; i++) System.out.print("      ");
        System.out.println(node.product.getPrice() + " (" + node.product.getProductId() + ")");
        displayNode(node.left, depth + 1);
    }

    /** Prints size, height (levels), leaves, min price, max price ("N/A" when empty). */
    public void displayStats() {
        System.out.println("Size: " + size);
        System.out.println("Height (levels): " + height());
        System.out.println("Leaves: " + countLeaves());
        Product min = findMin();
        Product max = findMax();
        System.out.println("Min price: " + (min == null ? "N/A" : String.valueOf(min.getPrice())));
        System.out.println("Max price: " + (max == null ? "N/A" : String.valueOf(max.getPrice())));
    }
}
