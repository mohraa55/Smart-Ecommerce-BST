public class ProductHashTable {
    private HashNode[] table;
    private int count;

    public ProductHashTable() {
        this.table = new HashNode[Constants.HASH_BUCKETS];
        this.count = 0;
    }

    public int hash(int productId) {
        int rem = productId % Constants.HASH_BUCKETS;
        return rem < 0 ? rem + Constants.HASH_BUCKETS : rem;
    }

    public void insert(Product p) {
        if (p == null) {
            return;
        }
        int idx = hash(p.getProductId());
        HashNode node = new HashNode(p);
        node.next = table[idx];
        table[idx] = node;
        count++;
    }

    public Product search(int productId) {
        int idx = hash(productId);
        HashNode curr = table[idx];
        while (curr != null) {
            if (curr.product.getProductId() == productId) {
                return curr.product;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean contains(int productId) {
        return search(productId) != null;
    }

    public boolean remove(int productId) {
        int idx = hash(productId);
        HashNode curr = table[idx];
        HashNode prev = null;

        while (curr != null) {
            if (curr.product.getProductId() == productId) {
                if (prev == null) {
                    table[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                count--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public int count() {
        return count;
    }

    public void display() {
        for (int i = 0; i < Constants.HASH_BUCKETS; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append("Bucket ").append(i).append(": ");
            HashNode curr = table[i];
            while (curr != null) {
                sb.append("[").append(curr.product.getProductId()).append("] -> ");
                curr = curr.next;
            }
            sb.append("null");
            System.out.println(sb.toString());
        }
    }
}
