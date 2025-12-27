package model;

import java.io.Serializable;

public class ClassRoom implements Serializable {
    private int id;
    private String name;
    private String teacherName;
    private String classCode;

    // thống kê
    private int studentCount; // số SV trong lớp

    public ClassRoom(int id, String name, String teacherName, String classCode) {
        this(id, name, teacherName, classCode, 0);
    }

    public ClassRoom(int id, String name, String teacherName, String classCode, int studentCount) {
        this.id = id;
        this.name = name;
        this.teacherName = teacherName;
        this.classCode = classCode;
        this.studentCount = studentCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getTeacherName() { return teacherName; }
    public String getClassCode() { return classCode; }

    public int getStudentCount() { return studentCount; }


    @Override
    public String toString() {
        if (studentCount > 0) return name + " (" + studentCount + " SV)";
        return name;
    }
}
