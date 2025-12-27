package model;

import java.io.Serializable;

public class User implements Serializable {

    private int id;
    private String username;
    private String role; // STUDENT | TEACHER

    // NEW: mã sinh viên (STUDENT), teacher thì null
    private String studentCode;

    public User(int id, String username, String role) {
        this(id, username, role, null);
    }

    public User(int id, String username, String role, String studentCode) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.studentCode = studentCode;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getStudentCode() { return studentCode; }
}
