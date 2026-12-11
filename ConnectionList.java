package entities;

public class ConnectionList {
    public ConnectionNode head;
    public int size;

    public ConnectionList() {
        this.head = null;
        this.size = 0;
    }

    public void addConnection(int id, String type, String name) {
        ConnectionNode newNode = new ConnectionNode(id, type, name);
        if (head == null) {
            head = newNode;
        } else {
            ConnectionNode temp = head;
            while (temp.next != null)
                temp = temp.next;
            temp.next = newNode;
        }
        size++;
    }

    public boolean removeConnection(int id) {
        if (head == null) return false;
        if (head.entityID == id) {
            head = head.next;
            size--;
            return true;
        }
        ConnectionNode curr = head;
        while (curr.next != null) {
            if (curr.next.entityID == id) {
                curr.next = curr.next.next;
                size--;
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    public boolean exists(int id) {
        ConnectionNode temp = head;
        while (temp != null) {
            if (temp.entityID == id) return true;
            temp = temp.next;
        }
        return false;
    }

    public void print() {
        if (head == null) {
            System.out.println("     No connections.");
            return;
        }
        ConnectionNode temp = head;
        while (temp != null) {
            System.out.println("     -> [" + temp.entityType + "] "
                    + temp.entityName + " (ID: " + temp.entityID + ")");
            temp = temp.next;
        }
    }
}
