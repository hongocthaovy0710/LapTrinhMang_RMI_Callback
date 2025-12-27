package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Submission implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int assignmentId;
    private int studentId;
    private String studentName;

   
    private String studentCode;

    private LocalDateTime submitTime;
    private String content;

    private String fileName;
    private boolean hasFile;

    private Double score;
    private String feedback;
    private LocalDateTime gradedAt;

   
    public Submission(int id, int assignmentId, int studentId, String studentName,
                      LocalDateTime submitTime, String content,
                      String fileName, boolean hasFile,
                      Double score, String feedback, LocalDateTime gradedAt) {
        this(id, assignmentId, studentId, studentName, null,
                submitTime, content, fileName, hasFile, score, feedback, gradedAt);
    }

    // ✅ constructor mới có MSSV
    public Submission(int id, int assignmentId, int studentId, String studentName, String studentCode,
                      LocalDateTime submitTime, String content,
                      String fileName, boolean hasFile,
                      Double score, String feedback, LocalDateTime gradedAt) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentCode = studentCode;
        this.submitTime = submitTime;
        this.content = content;
        this.fileName = fileName;
        this.hasFile = hasFile;
        this.score = score;
        this.feedback = feedback;
        this.gradedAt = gradedAt;
    }

    public int getId() { return id; }
    public int getAssignmentId() { return assignmentId; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getStudentCode() { return studentCode; }

    public LocalDateTime getSubmitTime() { return submitTime; }
    public String getContent() { return content; }

    public String getFileName() { return fileName; }
    public boolean isHasFile() { return hasFile; }

    public Double getScore() { return score; }
    public String getFeedback() { return feedback; }
    public LocalDateTime getGradedAt() { return gradedAt; }

    public boolean isGraded() { return score != null; }
}
