package entities;

public class HistoryNode {
    public int    year;
    public String crimeType;
    public int    caseID;
    public String verdict; // "Convicted" | "Acquitted" | "Under Trial"
    public HistoryNode next;

    public HistoryNode(int year, String crimeType, int caseID, String verdict) {
        this.year      = year;
        this.crimeType = crimeType;
        this.caseID    = caseID;
        this.verdict   = verdict;
        this.next      = null;
    }
}
