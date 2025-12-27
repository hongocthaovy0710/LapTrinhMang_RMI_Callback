package model;

import java.io.Serializable;

public class DashboardTeacher implements Serializable {
    private int classCount;
    private int assignmentCount;
    private int submissionCount;

    public DashboardTeacher(int classCount, int assignmentCount, int submissionCount) {
        this.classCount = classCount;
        this.assignmentCount = assignmentCount;
        this.submissionCount = submissionCount;
    }

    public int getClassCount() { return classCount; }
    public int getAssignmentCount() { return assignmentCount; }
    public int getSubmissionCount() { return submissionCount; }
}
