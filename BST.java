package structures;

public class BST {

    // ── Inner Node class ──────────────────────────────
    public static class BSTNode {
        public int    id;
        public String label; // display name of entity
        public String type;  // "suspect" | "crime" | "evidence" | "officer"
        public BSTNode left;
        public BSTNode right;

        public BSTNode(int id, String label, String type) {
            this.id    = id;
            this.label = label;
            this.type  = type;
            this.left  = null;
            this.right = null;
        }
    }

    // ── Fields ────────────────────────────────────────
    private BSTNode root;
    private int     size;

    public BST() {
        this.root = null;
        this.size = 0;
    }

    // ── Insert ────────────────────────────────────────
    public void insert(int id, String label, String type) {
        root = insertRec(root, id, label, type);
        size++;
    }

    private BSTNode insertRec(BSTNode node, int id, String label, String type) {
        if (node == null) return new BSTNode(id, label, type);
        if (id < node.id)
            node.left  = insertRec(node.left,  id, label, type);
        else if (id > node.id)
            node.right = insertRec(node.right, id, label, type);
        else
            node.label = label; // update if same id
        return node;
    }

    // ── Search ────────────────────────────────────────
    public BSTNode search(int id) {
        return searchRec(root, id);
    }

    private BSTNode searchRec(BSTNode node, int id) {
        if (node == null)    return null;
        if (id == node.id)   return node;
        if (id < node.id)    return searchRec(node.left, id);
        return searchRec(node.right, id);
    }

    public boolean contains(int id) {
        return search(id) != null;
    }

    // ── Delete ────────────────────────────────────────
    public boolean delete(int id) {
        if (!contains(id)) return false;
        root = deleteRec(root, id);
        size--;
        return true;
    }

    private BSTNode deleteRec(BSTNode node, int id) {
        if (node == null) return null;

        if (id < node.id) {
            node.left  = deleteRec(node.left, id);
        } else if (id > node.id) {
            node.right = deleteRec(node.right, id);
        } else {
            // Node found — handle 3 cases
            if (node.left == null)  return node.right;
            if (node.right == null) return node.left;

            // Two children: replace with inorder successor (min of right subtree)
            BSTNode successor = findMin(node.right);
            node.id    = successor.id;
            node.label = successor.label;
            node.type  = successor.type;
            node.right = deleteRec(node.right, successor.id);
        }
        return node;
    }

    // ── Find Min / Max ────────────────────────────────
    public BSTNode findMin() { return findMin(root); }

    private BSTNode findMin(BSTNode node) {
        if (node == null)       return null;
        if (node.left == null)  return node;
        return findMin(node.left);
    }

    public BSTNode findMax() { return findMax(root); }

    private BSTNode findMax(BSTNode node) {
        if (node == null)       return null;
        if (node.right == null) return node;
        return findMax(node.right);
    }

    // ── Inorder Traversal (sorted output) ─────────────
    public void inorder() {
        if (root == null) {
            System.out.println("  (empty BST)");
            return;
        }
        inorderRec(root);
    }

    private void inorderRec(BSTNode node) {
        if (node == null) return;
        inorderRec(node.left);
        System.out.println("  [" + node.type + "] ID: " + node.id + " | " + node.label);
        inorderRec(node.right);
    }

    public int size()        { return size; }
    public boolean isEmpty() { return root == null; }
}
