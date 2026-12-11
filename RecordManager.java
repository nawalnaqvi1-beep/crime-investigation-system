package managers;

import entities.*;
import structures.BST;
import structures.Stack;
import structures.LinkedList;

public class RecordManager {

    private BST suspectBST;
    private BST crimeBST;
    private BST evidenceBST;

    private Suspect[]  suspects;
    private Crime[]    crimes;
    private Evidence[] evidences;

    private int suspectCount;
    private int crimeCount;
    private int evidenceCount;

    private static final int MAX = 100;

    private Stack      undoStack;
    private LinkedList detectiveLog;

    public RecordManager(Stack undoStack, LinkedList detectiveLog) {
        this.suspectBST    = new BST();
        this.crimeBST      = new BST();
        this.evidenceBST   = new BST();
        this.suspects      = new Suspect[MAX];
        this.crimes        = new Crime[MAX];
        this.evidences     = new Evidence[MAX];
        this.suspectCount  = 0;
        this.crimeCount    = 0;
        this.evidenceCount = 0;
        this.undoStack     = undoStack;
        this.detectiveLog  = detectiveLog;
    }

    // ── ADD SUSPECT ───────────────────────────────────
    public boolean addSuspect(int id, String name, int age, String address, String status) {
        if (suspectBST.contains(id)) {
            System.out.println("  [Error] Suspect ID " + id + " already exists.");
            return false;
        }
        suspects[suspectCount++] = new Suspect(id, name, age, address, status);
        suspectBST.insert(id, name, "suspect");
        undoStack.push("ADD_SUSPECT:" + id);
        detectiveLog.add("[LOG] Added Suspect: " + name + " (ID: " + id + ")");
        System.out.println("  [OK] Suspect '" + name + "' added.");
        return true;
    }

    // ── ADD CRIME ─────────────────────────────────────
    public boolean addCrime(int id, String type, String date, String location, String severity) {
        if (crimeBST.contains(id)) {
            System.out.println("  [Error] Crime ID " + id + " already exists.");
            return false;
        }
        crimes[crimeCount++] = new Crime(id, type, date, location, severity);
        crimeBST.insert(id, type + " @ " + location, "crime");
        undoStack.push("ADD_CRIME:" + id);
        detectiveLog.add("[LOG] Added Crime: " + type + " (ID: " + id + ")");
        System.out.println("  [OK] Crime '" + type + "' added.");
        return true;
    }

    // ── ADD EVIDENCE ──────────────────────────────────
    public boolean addEvidence(int id, String type, String description, int caseID, String date) {
        if (evidenceBST.contains(id)) {
            System.out.println("  [Error] Evidence ID " + id + " already exists.");
            return false;
        }
        evidences[evidenceCount++] = new Evidence(id, type, description, caseID, date);
        evidenceBST.insert(id, type, "evidence");
        undoStack.push("ADD_EVIDENCE:" + id);
        detectiveLog.add("[LOG] Added Evidence: " + type + " (ID: " + id + ")");
        System.out.println("  [OK] Evidence '" + type + "' added.");
        return true;
    }

    // ── GETTERS ───────────────────────────────────────
    public Suspect getSuspect(int id) {
        for (int i = 0; i < suspectCount; i++)
            if (suspects[i].id == id) return suspects[i];
        return null;
    }

    public Crime getCrime(int id) {
        for (int i = 0; i < crimeCount; i++)
            if (crimes[i].id == id) return crimes[i];
        return null;
    }

    public Evidence getEvidence(int id) {
        for (int i = 0; i < evidenceCount; i++)
            if (evidences[i].id == id) return evidences[i];
        return null;
    }

    // ── VIEW ALL (BST inorder) ────────────────────────
    public void viewAllSuspects()  { System.out.println("\n===== ALL SUSPECTS ====="); suspectBST.inorder(); }
    public void viewAllCrimes()    { System.out.println("\n===== ALL CRIMES =====");   crimeBST.inorder(); }
    public void viewAllEvidence()  { System.out.println("\n===== ALL EVIDENCE ====="); evidenceBST.inorder(); }

    // ── SEARCH ────────────────────────────────────────
    public void searchSuspect(int id)  { Suspect  s = getSuspect(id);  if (s == null) System.out.println("  [Error] Suspect #"  + id + " not found."); else s.print(); }
    public void searchCrime(int id)    { Crime    c = getCrime(id);    if (c == null) System.out.println("  [Error] Crime #"    + id + " not found."); else c.print(); }
    public void searchEvidence(int id) { Evidence e = getEvidence(id); if (e == null) System.out.println("  [Error] Evidence #" + id + " not found."); else e.print(); }

    // ── STATISTICS ────────────────────────────────────
    public void printStatistics() {
        int open = 0, closed = 0;
        for (int i = 0; i < crimeCount; i++) {
            if ("Open".equals(crimes[i].status))   open++;
            if ("Closed".equals(crimes[i].status)) closed++;
        }
        System.out.println("\n===== CRIME STATISTICS =====");
        System.out.println("  Total Suspects : " + suspectCount);
        System.out.println("  Total Crimes   : " + crimeCount);
        System.out.println("  Total Evidence : " + evidenceCount);
        System.out.println("  Open Cases     : " + open);
        System.out.println("  Closed Cases   : " + closed);
        System.out.println("============================");
    }

    public int getSuspectCount()  { return suspectCount; }
    public int getCrimeCount()    { return crimeCount; }
    public int getEvidenceCount() { return evidenceCount; }
}
