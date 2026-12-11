package managers;

import entities.Evidence;
import structures.Queue;
import structures.LinkedList;

public class EvidenceManager {

    private RecordManager rm;
    private Queue         verificationQueue;
    private int[]         pendingIDs;
    private int           pendingCount;
    private static final int MAX = 100;
    private LinkedList    detectiveLog;

    public EvidenceManager(RecordManager rm, LinkedList detectiveLog) {
        this.rm                = rm;
        this.verificationQueue = new Queue();
        this.pendingIDs        = new int[MAX];
        this.pendingCount      = 0;
        this.detectiveLog      = detectiveLog;
    }

    // ── SUBMIT EVIDENCE FOR VERIFICATION ─────────────
    public void submitForVerification(int evidenceID) {
        Evidence e = rm.getEvidence(evidenceID);
        if (e == null) {
            System.out.println("  [Error] Evidence #" + evidenceID + " not found.");
            return;
        }
        verificationQueue.enqueue("Evidence #" + evidenceID + " | " + e.type + " | Case #" + e.caseID);
        pendingIDs[pendingCount++] = evidenceID;
        detectiveLog.add("[LOG] Evidence #" + evidenceID + " submitted for verification");
        System.out.println("  [OK] Evidence #" + evidenceID + " added to verification queue.");
    }

    // ── VERIFY NEXT EVIDENCE IN QUEUE ────────────────
    public void verifyNext() {
        String item = verificationQueue.dequeue();
        if (item == null) return;

        // Get the ID from front of pending list
        if (pendingCount == 0) return;
        int evidenceID = pendingIDs[0];

        // Shift pending array
        for (int i = 0; i < pendingCount - 1; i++)
            pendingIDs[i] = pendingIDs[i + 1];
        pendingCount--;

        Evidence e = rm.getEvidence(evidenceID);
        if (e != null) {
            e.verify();
            detectiveLog.add("[LOG] Evidence #" + evidenceID + " VERIFIED");
            System.out.println("  [OK] Evidence #" + evidenceID + " (" + e.type + ") is now VERIFIED.");
        }
    }

    // ── REJECT NEXT EVIDENCE IN QUEUE ────────────────
    public void rejectNext() {
        String item = verificationQueue.dequeue();
        if (item == null) return;

        if (pendingCount == 0) return;
        int evidenceID = pendingIDs[0];

        for (int i = 0; i < pendingCount - 1; i++)
            pendingIDs[i] = pendingIDs[i + 1];
        pendingCount--;

        Evidence e = rm.getEvidence(evidenceID);
        if (e != null) {
            e.reject();
            detectiveLog.add("[LOG] Evidence #" + evidenceID + " REJECTED");
            System.out.println("  [OK] Evidence #" + evidenceID + " (" + e.type + ") has been REJECTED.");
        }
    }

    public void viewVerificationQueue() {
        System.out.println("\n===== EVIDENCE VERIFICATION QUEUE =====");
        verificationQueue.print();
        System.out.println("========================================\n");
    }
}
