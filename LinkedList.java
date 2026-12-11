package structures;

public class LinkedList {

    // ── Inner Node class ──────────────────────────────
    public static class Node {
        public String data;
        public Node   next;

        public Node(String data) {
            this.data = data;
            this.next = null;
        }
    }

    // ── Fields ────────────────────────────────────────
    private Node head;
    private int  size;

    public LinkedList() {
        this.head = null;
        this.size = 0;
    }

    // Add to end
    public void add(String data) {
        Node newNode = new Node(data);
        if (head == null) {
            head = newNode;
        } else {
            Node temp = head;
            while (temp.next != null)
                temp = temp.next;
            temp.next = newNode;
        }
        size++;
    }

    // Add to front
    public void addFirst(String data) {
        Node newNode = new Node(data);
        newNode.next = head;
        head         = newNode;
        size++;
    }

    // Remove by value (first match)
    public boolean remove(String data) {
        if (head == null) return false;
        if (head.data.equals(data)) {
            head = head.next;
            size--;
            return true;
        }
        Node curr = head;
        while (curr.next != null) {
            if (curr.next.data.equals(data)) {
                curr.next = curr.next.next;
                size--;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    // Search
    public boolean contains(String data) {
        Node temp = head;
        while (temp != null) {
            if (temp.data.equals(data)) return true;
            temp = temp.next;
        }
        return false;
    }

    public int size()      { return size; }
    public boolean isEmpty() { return head == null; }

    // Print all entries
    public void print() {
        if (head == null) {
            System.out.println("  (empty)");
            return;
        }
        Node temp = head;
        int  i    = 1;
        while (temp != null) {
            System.out.println("  " + i + ". " + temp.data);
            temp = temp.next;
            i++;
        }
    }
}
