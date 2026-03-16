package model;

public class Complaint implements Comparable<Complaint> {

    public int customerId;
    public String issue;
    public int priority; // 1 = High , 2 = Medium, 3 = Low

    public Complaint(int customerId, String issue, int priority) {
        this.customerId = customerId;
        this.issue = issue;
        this.priority = priority;
    }

    @Override
    public int compareTo(Complaint other) {
        return Integer.compare(this.priority, other.priority); // min-heap: lower number = higher urgency
    }

    public String priorityLabel() {
        if (priority == 1) return "HIGH";
        if (priority == 2) return "MEDIUM";
        return "LOW";
    }
}