package managers;

import entities.*;
import structures.Stack;
import structures.LinkedList;

public class InvestigationManager {

    private RecordManager rm;
    private Stack         undoStack;
    private LinkedList    detectiveLog;
    private LinkedList    warrantList;
    private int           warrantThreshold = 2;

    public InvestigationManager(RecordManager rm, Stack undoStack, LinkedList detectiveLog) {
        this.rm           = rm;
        this.undoStack    = undoStack;
        this.detectiveLog = detectiveLog;
        this.warrantList  = new LinkedList();
    }

    public boolean linkSuspectToCrime(int suspectID, int crimeID) {
        Suspect s = rm.getSuspect(suspectID);
        Crime   c = rm.getCrime(crimeID);
        if (s == null) { System.out.println("  [Error] Suspect #" + suspectID + " not found."); return false; }
        if (c == null) { System.out.println("  [Error] Crime #"   + crimeID   + " not found."); return false; }

        if (!s.connections.exists(crimeID)) {
            s.connections.addConnection(crimeID, "crime", c.type);
            s.crimeCount++;
        }

        if (!c.connections.exists(suspectID)) {
            c.connections.addConnection(suspectID, "suspect", s.name);
        }

        undoStack.push("LINK_SUSPECT_CRIME:" + suspectID + ":" + crimeID);
        detectiveLog.add("[LOG] Linked Suspect #" + suspectID + " (" + s.name + ") to Crime #" + crimeID);
        System.out.println("  [OK] Suspect '" + s.name + "' linked to Crime '" + c.type + "'.");
        checkAndIssueWarrant(suspectID);
        return true;
    }

    public boolean linkCrimeToEvidence(int crimeID, int evidenceID) {
        Crime    c = rm.getCrime(crimeID);
        Evidence e = rm.getEvidence(evidenceID);
        if (c == null) { System.out.println("  [Error] Crime #"    + crimeID    + " not found."); return false; }
        if (e == null) { System.out.println("  [Error] Evidence #" + evidenceID + " not found."); return false; }

        if (!c.connections.exists(evidenceID)) c.connections.addConnection(evidenceID, "evidence", e.type);
        if (!e.connections.exists(crimeID))    e.connections.addConnection(crimeID, "crime", c.type);

        undoStack.push("LINK_CRIME_EVIDENCE:" + crimeID + ":" + evidenceID);
        detectiveLog.add("[LOG] Linked Crime #" + crimeID + " to Evidence #" + evidenceID);
        System.out.println("  [OK] Evidence '" + e.type + "' linked to Crime '" + c.type + "'.");
        return true;
    }

    public boolean linkSuspectToSuspect(int id1, int id2) {
        Suspect s1 = rm.getSuspect(id1);
        Suspect s2 = rm.getSuspect(id2);
        if (s1 == null) { System.out.println("  [Error] Suspect #" + id1 + " not found."); return false; }
        if (s2 == null) { System.out.println("  [Error] Suspect #" + id2 + " not found."); return false; }

        if (!s1.connections.exists(id2)) s1.connections.addConnection(id2, "suspect", s2.name);
        if (!s2.connections.exists(id1)) s2.connections.addConnection(id1, "suspect", s1.name);

        undoStack.push("LINK_SUSPECT_SUSPECT:" + id1 + ":" + id2);
        detectiveLog.add("[LOG] Linked Suspect #" + id1 + " and #" + id2 + " as accomplices");
        System.out.println("  [OK] '" + s1.name + "' and '" + s2.name + "' linked as accomplices.");
        return true;
    }


    public void investigateSuspect(int suspectID) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) { System.out.println("  [Error] Suspect #" + suspectID + " not found."); return; }

        System.out.println("\n========================================");
        System.out.println("  INVESTIGATING: " + s.name + " (ID: " + s.id + ")");
        System.out.println("  Status: " + s.status + " | Crimes: " + s.crimeCount);
        System.out.println("========================================");
        System.out.println("  Direct Connections:");
        s.connections.print();

        System.out.println("\n  Extended Network (accomplice connections):");
        ConnectionNode temp = s.connections.head;
        boolean found = false;
        while (temp != null) {
            if ("suspect".equals(temp.entityType)) {
                Suspect acc = rm.getSuspect(temp.entityID);
                if (acc != null) { found = true; System.out.println("  " + acc.name + " is connected to:"); acc.connections.print(); }
            }
            temp = temp.next;
        }
        if (!found) System.out.println("  No extended network found.");
        System.out.println("========================================\n");
        detectiveLog.add("[LOG] Investigated Suspect #" + suspectID + " (" + s.name + ")");
    }

    public void viewCriminalHistory(int suspectID) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) { System.out.println("  [Error] Suspect #" + suspectID + " not found."); return; }
        System.out.println("\n===== CRIMINAL HISTORY: " + s.name + " =====");
        s.printHistory();
        System.out.println("========================================\n");
    }

    public void addHistory(int suspectID, int year, String crimeType, int caseID, String verdict) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) { System.out.println("  [Error] Suspect #" + suspectID + " not found."); return; }
        s.addHistory(year, crimeType, caseID, verdict);
        detectiveLog.add("[LOG] Added history to Suspect #" + suspectID + ": " + crimeType + " (" + year + ")");
        System.out.println("  [OK] History added to '" + s.name + "'.");
    }

    // ── WARRANT OPERATIONS (merged from WarrantManager) ──
    public void checkAndIssueWarrant(int suspectID) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) return;
        if (s.crimeCount >= warrantThreshold && !"Arrested".equals(s.status)) {
            String entry = "WARRANT | Suspect #" + suspectID + " (" + s.name + ") | Crimes: " + s.crimeCount;
            if (!warrantList.contains(entry)) {
                s.status = "Wanted";
                warrantList.add(entry);
                detectiveLog.add("[LOG] WARRANT ISSUED for Suspect #" + suspectID + " (" + s.name + ")");
                System.out.println("\n  *** WARRANT ISSUED ***");
                System.out.println("  Suspect : " + s.name);
                System.out.println("  Crimes  : " + s.crimeCount);
                System.out.println("  Status  -> WANTED\n");
            }
        }
    }

    public void executeWarrant(int suspectID) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) { System.out.println("  [Error] Suspect #" + suspectID + " not found."); return; }
        s.status = "Arrested";
        detectiveLog.add("[LOG] Warrant executed — Suspect #" + suspectID + " (" + s.name + ") ARRESTED");
        System.out.println("  [OK] Warrant executed. '" + s.name + "' is now ARRESTED.");
    }

    public void viewWarrants() {
        System.out.println("\n===== ACTIVE WARRANTS =====");
        warrantList.print();
        System.out.println("===========================\n");
    }
}
