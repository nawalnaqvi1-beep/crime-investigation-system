package entities;

public class ConnectionNode {
    public int entityID;
    public String entityType; // "suspect" | "crime" | "evidence" | "witness"
    public String entityName;
    public ConnectionNode next;

    public ConnectionNode(int id, String type, String name) {
        this.entityID   = id;
        this.entityType = type;
        this.entityName = name;
        this.next       = null;
    }
}
