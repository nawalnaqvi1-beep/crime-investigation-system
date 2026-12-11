package entities;

public class Crime {
    public int            id;
    public String         type;       // "Murder" | "Robbery" | "Fraud" | "Assault" etc.
    public String         date;
    public String         location;
    public String         severity;   // "Low" | "Medium" | "High"
    public String         status;     // "Open" | "Closed" | "Cold"
    public int            urgencyScore;
    public int            assignedOfficerID;
    public int            daysOpen;
    public ConnectionList connections;

    public Crime() {
        this.id               = 0;
        this.urgencyScore     = 0;
        this.assignedOfficerID = -1;
        this.daysOpen         = 0;
        this.severity         = "Medium";
        this.status           = "Open";
        this.connections      = new ConnectionList();
    }

    public Crime(int id, String type, String date, String location, String severity) {
        this.id               = id;
        this.type             = type;
        this.date             = date;
        this.location         = location;
        this.severity         = severity;
        this.status           = "Open";
        this.urgencyScore     = 0;
        this.assignedOfficerID = -1;
        this.daysOpen         = 0;
        this.connections      = new ConnectionList();
    }

    public void calculateScore(int suspectCount, int evidenceCount) {
        int severityWeight;
        switch (severity) {
            case "High":   severityWeight = 15; break;
            case "Medium": severityWeight = 8;  break;
            default:       severityWeight = 3;  break;
        }
        urgencyScore = (suspectCount * 3) + (evidenceCount * 2) + severityWeight - (daysOpen / 10);
        if (urgencyScore < 0) urgencyScore = 0;
    }

    public void print() {
        System.out.println("+---------------------------------+");
        System.out.println("  CRIME #" + id);
        System.out.println("  Type     : " + type);
        System.out.println("  Date     : " + date);
        System.out.println("  Location : " + location);
        System.out.println("  Severity : " + severity);
        System.out.println("  Status   : " + status);
        System.out.println("  Score    : " + urgencyScore);
        System.out.println("  Days Open: " + daysOpen);
        if (assignedOfficerID != -1)
            System.out.println("  Officer  : #" + assignedOfficerID);
        else
            System.out.println("  Officer  : Unassigned");
        System.out.println("  Connections:");
        connections.print();
        System.out.println("+---------------------------------+");
    }
}
