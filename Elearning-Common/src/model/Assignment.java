package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Assignment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int classId;
    private String title;
    private String description;
    private LocalDateTime deadline;

    
    private String status;

    private String fileName;
    private boolean hasFile;

    // thống kê cho teacher nha
    private int submittedCount; // số SV đã nộp
    private int totalStudents;  // tổng SV trong lớp

    public Assignment(int id, int classId, String title, String description,
                      LocalDateTime deadline, String status,
                      String fileName, boolean hasFile) {
        this(id, classId, title, description, deadline, status, fileName, hasFile, 0, 0);
    }

    public Assignment(int id, int classId, String title, String description,
                      LocalDateTime deadline, String status,
                      String fileName, boolean hasFile,
                      int submittedCount, int totalStudents) {
        this.id = id;
        this.classId = classId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.status = status;
        this.fileName = fileName;
        this.hasFile = hasFile;
        this.submittedCount = submittedCount;
        this.totalStudents = totalStudents;
    }

    public int getId() { return id; }
    public int getClassId() { return classId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDeadline() { return deadline; }
    public String getStatus() { return status; }

    public String getFileName() { return fileName; }
    public boolean isHasFile() { return hasFile; }

    public int getSubmittedCount() { return submittedCount; }
    public int getTotalStudents() { return totalStudents; }

    public String getSubmittedRatioText() {
        if (totalStudents <= 0) return submittedCount + "/0";
        return submittedCount + "/" + totalStudents;
    }

    public boolean isSubmitted() {
        return "DA_NOP".equalsIgnoreCase(status);
    }

    public boolean isLate() {
        return "TRE_HAN".equalsIgnoreCase(status);
    }
}
