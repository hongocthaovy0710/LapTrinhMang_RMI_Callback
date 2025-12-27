package db;

import model.Assignment;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {

    public static int create(int classId, String title, String desc, LocalDateTime deadline,
                             String fileName, String filePath) throws Exception {
        String sql = """
          INSERT INTO assignment(class_id, title, description, deadline, file_name, file_path)
          VALUES (?, ?, ?, ?, ?, ?)
          RETURNING id
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ps.setString(2, title);
            ps.setString(3, desc);
            ps.setTimestamp(4, Timestamp.valueOf(deadline));
            ps.setString(5, fileName);
            ps.setString(6, filePath);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    // ✅ chi tiết 1 assignment
    public static Assignment getDetail(int assignmentId) throws Exception {
        String sql = """
          SELECT id, class_id, title, description, deadline, file_name
          FROM assignment
          WHERE id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String fn = rs.getString("file_name");
                Timestamp dl = rs.getTimestamp("deadline");

                return new Assignment(
                        rs.getInt("id"),
                        rs.getInt("class_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        dl == null ? null : dl.toLocalDateTime(),
                        "",
                        fn,
                        fn != null
                );
            }
        }

        throw new Exception("Không tìm thấy bài tập ID=" + assignmentId);
    }

    // student list: status + late
    public static List<Assignment> getByClassForStudent(int classId, int studentId) throws Exception {
        String sql = """
          SELECT a.id, a.class_id, a.title, a.description, a.deadline,
                 a.file_name,
                 CASE
                   WHEN s.id IS NOT NULL THEN 'DA_NOP'
                   WHEN a.deadline < NOW() THEN 'TRE_HAN'
                   ELSE 'CHUA_NOP'
                 END AS status
          FROM assignment a
          LEFT JOIN submission s
            ON a.id = s.assignment_id AND s.student_id = ?
          WHERE a.class_id = ?
          ORDER BY a.id DESC
        """;

        List<Assignment> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, classId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String fn = rs.getString("file_name");
                list.add(new Assignment(
                        rs.getInt("id"),
                        rs.getInt("class_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("deadline").toLocalDateTime(),
                        rs.getString("status"),
                        fn,
                        fn != null
                ));
            }
        }
        return list;
    }

    // ✅ teacher list: có thống kê submitted/total
    public static List<Assignment> getByClassForTeacher(int classId) throws Exception {
        String sql = """
          SELECT a.id, a.class_id, a.title, a.description, a.deadline, a.file_name,
                 (SELECT COUNT(*) FROM submission s WHERE s.assignment_id = a.id) AS submitted_count,
                 (SELECT COUNT(*) FROM student_class sc WHERE sc.class_id = a.class_id) AS total_students
          FROM assignment a
          WHERE a.class_id = ?
          ORDER BY a.id DESC
        """;

        List<Assignment> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String fn = rs.getString("file_name");
                list.add(new Assignment(
                        rs.getInt("id"),
                        rs.getInt("class_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("deadline").toLocalDateTime(),
                        "",
                        fn,
                        fn != null,
                        rs.getInt("submitted_count"),
                        rs.getInt("total_students")
                ));
            }
        }
        return list;
    }

    public static String getAssignmentFilePath(int assignmentId) throws Exception {
        String sql = "SELECT file_path FROM assignment WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        throw new Exception("Không tìm thấy file đề bài");
    }

    public static String getAssignmentFileName(int assignmentId) throws Exception {
        String sql = "SELECT file_name FROM assignment WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        throw new Exception("Không tìm thấy file đề bài");
    }

    public static int getTeacherIdByAssignment(int assignmentId) throws Exception {
        String sql = """
            SELECT c.teacher_id
            FROM assignment a
            JOIN class c ON a.class_id = c.id
            WHERE a.id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        throw new Exception("Không tìm thấy giáo viên của bài tập");
    }

    public static int getClassIdByAssignment(int assignmentId) throws Exception {
        String sql = "SELECT class_id FROM assignment WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        throw new Exception("Không tìm thấy lớp của bài tập");
    }

    public static LocalDateTime getDeadline(int assignmentId) throws Exception {
        String sql = "SELECT deadline FROM assignment WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getTimestamp(1).toLocalDateTime();
        }
        throw new Exception("Không tìm thấy deadline");
    }
}
