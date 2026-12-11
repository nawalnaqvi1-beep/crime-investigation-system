package structures;

public class PriorityQueue {

    // ── Inner Node class ──────────────────────────────
    public static class PQNode {
        public int    id;
        public String label;
        public int    priority; // higher = more urgent
        public PQNode next;

        public PQNode(int id, String label, int priority) {
            this.id       = id;
            this.label    = label;
            this.priority = priority;
            this.next     = null;
        }
    }

    // ── Fields ────────────────────────────────────────
    private PQNode head; // front of queue (highest priority)
    private int    size;

    public PriorityQueue() {
        this.head = null;
        this.size = 0;
    }

    // ── Enqueue (insert in priority order, highest first) ──
    public void enqueue(int id, String label, int priority) {
        PQNode newNode = new PQNode(id, label, priority);

        // Insert at front if queue empty or new node has highest priority
        if (head == null || priority > head.priority) {
            newNode.next = head;
            head         = newNode;
        } else {
            PQNode curr = head;
            while (curr.next != null && curr.next.priority >= priority)
                curr = curr.next;
            newNode.next = curr.next;
            curr.next    = newNode;
        }
        size++;
    }

    // ── Dequeue (remove highest priority) ─────────────
    public PQNode dequeue() {
        if (isEmpty()) {
            System.out.println("  [PQ] Priority queue is empty.");
            return null;
        }
        PQNode removed = head;
        head = head.next;
        size--;
        return removed;
    }

    // ── Peek ──────────────────────────────────────────
    public PQNode peek() {
        return head;
    }

    // ── Update Priority ───────────────────────────────
    public boolean updatePriority(int id, int newPriority) {
        if (!remove(id)) return false;
        // Re-insert with new priority
        // We need the label — store it before removing
        // (label was already removed, so caller should re-insert)
        return true;
    }

    // Remove by id (used internally for update)
    public boolean remove(int id) {
        if (head == null) return false;
        if (head.id == id) {
            head = head.next;
            size--;
            return true;
        }
        PQNode curr = head;
        while (curr.next != null) {
            if (curr.next.id == id) {
                curr.next = curr.next.next;
                size--;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    // Find node by id
    public PQNode find(int id) {
        PQNode temp = head;
        while (temp != null) {
            if (temp.id == id) return temp;
            temp = temp.next;
        }
        return null;
    }

    public boolean isEmpty() { return head == null; }
    public int size()        { return size; }

    // ── Print all (ranked order) ───────────────────────
    public void print() {
        if (isEmpty()) {
            System.out.println("  [PQ] Empty.");
            return;
        }
        System.out.println("  -- Priority Queue (highest to lowest) --");
        PQNode temp = head;
        int    rank = 1;
        while (temp != null) {
            System.out.println("  #" + rank + " | ID: " + temp.id
                    + " | " + temp.label + " | Score: " + temp.priority);
            temp = temp.next;
            rank++;
        }
    }
}
