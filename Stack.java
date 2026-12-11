package structures;

public class Stack {

    // ── Inner Node class ──────────────────────────────
    private static class Node {
        String data;
        Node   next;

        Node(String data) {
            this.data = data;
            this.next = null;
        }
    }

    // ── Fields ────────────────────────────────────────
    private Node top;
    private int  size;

    public Stack() {
        this.top  = null;
        this.size = 0;
    }

    // Push action onto stack
    public void push(String action) {
        Node newNode = new Node(action);
        newNode.next = top;
        top          = newNode;
        size++;
    }

    // Pop top action
    public String pop() {
        if (isEmpty()) {
            System.out.println("  [Stack] Nothing to undo.");
            return null;
        }
        String data = top.data;
        top  = top.next;
        size--;
        return data;
    }

    // Peek without removing
    public String peek() {
        if (isEmpty()) return null;
        return top.data;
    }

    public boolean isEmpty() { return top == null; }
    public int size()        { return size; }

    // Print entire trail
    public void printTrail() {
        if (isEmpty()) {
            System.out.println("  [Stack] No actions recorded.");
            return;
        }
        System.out.println("  -- Action Trail (top to bottom) --");
        Node temp = top;
        int  i    = 1;
        while (temp != null) {
            System.out.println("  " + i + ". " + temp.data);
            temp = temp.next;
            i++;
        }
    }
}
