package managers;

import entities.*;
import structures.PriorityQueue;
import structures.LinkedList;

public class CaseManager {

    private RecordManager rm;
    private PriorityQueue casePQ;
    private PriorityQueue mostWantedPQ;
    private LinkedList    coldCases;
    private LinkedList    detectiveLog;

    public CaseManager(RecordManager rm, LinkedList detectiveLog) {
        this.rm           = rm;
        this.casePQ       = new PriorityQueue();
        this.mostWantedPQ = new PriorityQueue();
        this.coldCases    = new LinkedList();
        this.detectiveLog = detectiveLog;
    }

    // ── ADD TO PRIORITY QUEUE ─────────────────────────
    public void addCaseToPQ(int crimeID) {
        Crime c = rm.getCrime(crimeID);
        if (c == null) { System.out.println("  [Error] Crime #" + crimeID + " not found."); return; }
        int sc = 0, ec = 0;
        ConnectionNode t = c.connections.head;
        while (t != null) { if ("suspect".equals(t.entityType)) sc++; if ("evidence".equals(t.entityType)) ec++; t = t.next; }
        c.calculateScore(sc, ec);
        casePQ.remove(crimeID);
        casePQ.enqueue(crimeID, c.type + " @ " + c.location, c.urgencyScore);
        System.out.println("  [OK] Case #" + crimeID + " queued with score " + c.urgencyScore + ".");
    }

    // ── UPDATE SCORE ──────────────────────────────────
    public void updateCaseScore(int crimeID) {
        Crime c = rm.getCrime(crimeID);
        if (c == null) return;
        int sc = 0, ec = 0;
        ConnectionNode t = c.connections.head;
        while (t != null) { if ("suspect".equals(t.entityType)) sc++; if ("evidence".equals(t.entityType)) ec++; t = t.next; }
        c.calculateScore(sc, ec);
        casePQ.remove(crimeID);
        casePQ.enqueue(crimeID, c.type + " @ " + c.location, c.urgencyScore);
        detectiveLog.add("[LOG] Case #" + crimeID + " score updated to " + c.urgencyScore);
    }

    public void viewPriorityQueue() {
        System.out.println("\n===== CASE PRIORITY RANKING =====");
        casePQ.print();
        System.out.println("=================================\n");
    }

    public void getHighestPriorityCase() {
        PriorityQueue.PQNode top = casePQ.peek();
        if (top == null) { System.out.println("  [Info] No active cases in queue."); return; }
        System.out.println("\n  *** HIGHEST PRIORITY CASE ***");
        System.out.println("  ID    : " + top.id);
        System.out.println("  Case  : " + top.label);
        System.out.println("  Score : " + top.priority);
        System.out.println("  ****************************\n");
    }

    // ── CLOSE CASE ────────────────────────────────────
    public void closeCase(int crimeID) {
        Crime c = rm.getCrime(crimeID);
        if (c == null) { System.out.println("  [Error] Crime #" + crimeID + " not found."); return; }
        c.status = "Closed";
        ConnectionNode t = c.connections.head;
        while (t != null) {
            if ("suspect".equals(t.entityType)) { Suspect s = rm.getSuspect(t.entityID); if (s != null) s.status = "Arrested"; }
            t = t.next;
        }
        casePQ.remove(crimeID);
        detectiveLog.add("[LOG] Case #" + crimeID + " CLOSED.");
        System.out.println("  [OK] Case #" + crimeID + " closed. Linked suspects marked Arrested.");
    }

    // ── COLD CASE DETECTION ───────────────────────────
    public void detectColdCases(int thresholdDays) {
        System.out.println("\n===== COLD CASE DETECTION (>" + thresholdDays + " days) =====");
        boolean found = false;
        for (int i = 1; i <= 999; i++) {
            Crime c = rm.getCrime(i);
            if (c != null && "Open".equals(c.status) && c.daysOpen > thresholdDays) {
                c.status = "Cold";
                casePQ.remove(i);
                coldCases.add("Case #" + i + " | " + c.type + " | Open " + c.daysOpen + " days");
                detectiveLog.add("[LOG] Case #" + i + " flagged as COLD CASE");
                System.out.println("  ❄ Case #" + i + " | " + c.type + " | " + c.daysOpen + " days open");
                found = true;
            }
        }
        if (!found) System.out.println("  No cold cases detected.");
        System.out.println("================================================\n");
    }

    public void viewColdCases() {
        System.out.println("\n===== COLD CASES =====");
        coldCases.print();
        System.out.println("======================\n");
    }

    // ── MOST WANTED ───────────────────────────────────
    public void updateMostWanted(int suspectID) {
        Suspect s = rm.getSuspect(suspectID);
        if (s == null) return;
        mostWantedPQ.remove(suspectID);
        mostWantedPQ.enqueue(suspectID, s.name, s.crimeCount);
    }

    public void viewMostWanted() {
        System.out.println("\n===== MOST WANTED LIST =====");
        mostWantedPQ.print();
        System.out.println("============================\n");
    }
}
