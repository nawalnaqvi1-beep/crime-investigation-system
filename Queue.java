package structures;

public class Queue {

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
    private Node front;
    private Node rear;
    private int  size;

    public Queue() {
        this.front = null;
        this.rear  = null;
        this.size  = 0;
    }

    // Enqueue at rear
    public void enqueue(String data) {
        Node newNode = new Node(data);
        if (rear == null) {
            front = newNode;
            rear  = newNode;
        } else {
            rear.next = newNode;
            rear      = newNode;
        }
        size++;
    }

    // Dequeue from front
    public String dequeue() {
        if (isEmpty()) {
            System.out.println("  [Queue] Queue is empty.");
            return null;
        }
        String data = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return data;
    }

    // Peek front
    public String peek() {
        if (isEmpty()) return null;
        return front.data;
    }

    public boolean isEmpty() { return front == null; }
    public int size()        { return size; }

    // Print all items
    public void print() {
        if (isEmpty()) {
            System.out.println("  [Queue] Empty.");
            return;
        }
        System.out.println("  -- Queue (front to rear) --");
        Node temp = front;
        int  i    = 1;
        while (temp != null) {
            System.out.println("  " + i + ". " + temp.data);
            temp = temp.next;
            i++;
        }
    }
}
