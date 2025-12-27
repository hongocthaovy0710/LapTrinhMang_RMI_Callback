package model;

import java.io.Serializable;

public class DashboardStudent implements Serializable {
    private int classCount;
    private int submittedCount;
    private int pendingCount;
    private int gradedCount;

    public DashboardStudent(int classCount, int submittedCount, int pendingCount, int gradedCount) {
        this.classCount = classCount;
        this.submittedCount = submittedCount;
        this.pendingCount = pendingCount;
        this.gradedCount = gradedCount;
    }

    public int getClassCount() { return classCount; }
    public int getSubmittedCount() { return submittedCount; }
    public int getPendingCount() { return pendingCount; }
    public int getGradedCount() { return gradedCount; }
}
