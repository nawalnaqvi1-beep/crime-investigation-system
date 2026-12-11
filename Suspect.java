package entities;

public class Suspect {
    public int            id;
    public String         name;
    public int            age;
    public String         address;
    public String         status;      // "Wanted" | "Under Watch" | "Arrested" | "Cleared"
    public int            crimeCount;
    public ConnectionList connections;
    public HistoryNode    historyHead; // criminal history linked list

    public Suspect() {
        this.id          = 0;
        this.age         = 0;
        this.crimeCount  = 0;
        this.status      = "Under Watch";
        this.connections = new ConnectionList();
        this.historyHead = null;
    }

    public Suspect(int id, String name, int age, String address, String status) {
        this.id          = id;
        this.name        = name;
        this.age         = age;
        this.address     = address;
        this.status      = status;
        this.crimeCount  = 0;
        this.connections = new ConnectionList();
        this.historyHead = null;
    }

    public void addHistory(int year, String crimeType, int caseID, String verdict) {
        HistoryNode newNode = new HistoryNode(year, crimeType, caseID, verdict);
        if (historyHead == null) {
            historyHead = newNode;
        } else {
            HistoryNode temp = historyHead;
            while (temp.next != null)
                temp = temp.next;
            temp.next = newNode;
        }
    }

    public void printHistory() {
        if (historyHead == null) {
            System.out.println("     No criminal history.");
            return;
        }
        HistoryNode temp = historyHead;
        while (temp != null) {
            System.out.println("     " + temp.year + " | " + temp.crimeType
                    + " | Case #" + temp.caseID + " | " + temp.verdict);
            temp = temp.next;
        }
    }

    public void print() {
        System.out.println("+---------------------------------+");
        System.out.println("  SUSPECT #" + id);
        System.out.println("  Name    : " + name);
        System.out.println("  Age     : " + age);
        System.out.println("  Address : " + address);
        System.out.println("  Status  : " + status);
        System.out.println("  Crimes  : " + crimeCount);
        System.out.println("  Connections:");
        connections.print();
        System.out.println("  Criminal History:");
        printHistory();
        System.out.println("+---------------------------------+");
    }
}
