package entities;

public class Evidence {
    public int            id;
    public String         type;               // "Fingerprint" | "Weapon" | "CCTV" | "Document"
    public String         description;
    public int            caseID;
    public String         verificationStatus; // "Pending" | "Verified" | "Rejected"
    public String         collectedDate;
    public ConnectionList connections;

    public Evidence() {
        this.id                 = 0;
        this.caseID             = -1;
        this.verificationStatus = "Pending";
        this.connections        = new ConnectionList();
    }

    public Evidence(int id, String type, String description, int caseID, String collectedDate) {
        this.id                 = id;
        this.type               = type;
        this.description        = description;
        this.caseID             = caseID;
        this.collectedDate      = collectedDate;
        this.verificationStatus = "Pending";
        this.connections        = new ConnectionList();
    }

    public void verify() { this.verificationStatus = "Verified"; }
    public void reject() { this.verificationStatus = "Rejected"; }

    public void print() {
        System.out.println("+---------------------------------+");
        System.out.println("  EVIDENCE #" + id);
        System.out.println("  Type       : " + type);
        System.out.println("  Description: " + description);
        System.out.println("  Case ID    : " + caseID);
        System.out.println("  Collected  : " + collectedDate);
        System.out.println("  Status     : " + verificationStatus);
        System.out.println("  Connections:");
        connections.print();
        System.out.println("+---------------------------------+");
    }
}
