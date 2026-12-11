package managers;

import structures.LinkedList;
import structures.Stack;

public class LogManager {

    private LinkedList detectiveLog;
    private Stack      undoStack;

    public LogManager(LinkedList detectiveLog, Stack undoStack) {
        this.detectiveLog = detectiveLog;
        this.undoStack    = undoStack;
    }

    public void viewLog() {
        System.out.println("\n===== DETECTIVE AUDIT LOG =====");
        detectiveLog.print();
        System.out.println("===============================\n");
    }

    public void viewUndoTrail() {
        System.out.println("\n===== UNDO TRAIL (Stack) =====");
        undoStack.printTrail();
        System.out.println("==============================\n");
    }

    public void addEntry(String entry) {
        detectiveLog.add("[LOG] " + entry);
    }


    public String undoLastAction() {
        String action = undoStack.pop();
        if (action != null) {
            detectiveLog.add("[LOG] UNDO performed: " + action);
            System.out.println("  [UNDO] Action reversed: " + action);
        }
        return action;
    }
}
