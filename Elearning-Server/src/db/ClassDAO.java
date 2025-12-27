package db;

import model.ClassRoom;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {

    public static ClassRoom createClass(int teacherId, String name, String classCode) throws Exception {
        String sql = """
            INSERT INTO class(name, teacher_id, class_code)
            VALUES (?, ?, ?)
            RETURNING id
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, teacherId);
            ps.setString(3, classCode);

            ResultSet rs = ps.executeQuery();
            rs.next();

            int id = rs.getInt(1);
            return new ClassRoom(id, name, "", classCode, 0);
        }
    }

    public static void joinByCode(int studentId, String code) throws Exception {
        String find = "SELECT id FROM class WHERE class_code = ?";
        int classId;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(find)) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new Exception("Mã lớp không tồn tại");

            classId = rs.getInt(1);
        }

        String insert = """
            INSERT INTO student_class(student_id, class_id)
            VALUES (?, ?)
            ON CONFLICT DO NOTHING
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(insert)) {

            ps.setInt(1, studentId);
            ps.setInt(2, classId);
            ps.executeUpdate();
        }
    }

    public static List<ClassRoom> getByStudent(int studentId) throws Exception {
        String sql = """
            SELECT c.id, c.name, u.username, c.class_code,
                   (SELECT COUNT(*) FROM student_class sc2 WHERE sc2.class_id = c.id) AS student_count
            FROM class c
            JOIN users u ON c.teacher_id = u.id
            JOIN student_class sc ON sc.class_id = c.id
            WHERE sc.student_id = ?
            ORDER BY c.id
        """;

        List<ClassRoom> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ClassRoom(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("class_code"),
                        rs.getInt("student_count")
                ));
            }
        }
        return list;
    }

    public static List<ClassRoom> getByTeacher(int teacherId) throws Exception {
        String sql = """
            SELECT c.id, c.name, u.username, c.class_code,
                   (SELECT COUNT(*) FROM student_class sc WHERE sc.class_id = c.id) AS student_count
            FROM class c
            JOIN users u ON c.teacher_id = u.id
            WHERE c.teacher_id = ?
            ORDER BY c.id
        """;

        List<ClassRoom> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ClassRoom(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("class_code"),
                        rs.getInt("student_count")
                ));
            }
        }
        return list;
    }

    // ✅ NEW: lấy DS sinh viên trong 1 lớp (MSSV + username)
    public static List<User> getStudentsByClass(int classId) throws Exception {
        String sql = """
            SELECT u.id, u.username, u.role, u.student_code
            FROM student_class sc
            JOIN users u ON sc.student_id = u.id
            WHERE sc.class_id = ?
              AND u.role = 'STUDENT'
            ORDER BY u.student_code NULLS LAST, u.username
        """;

        List<User> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("student_code")
                ));
            }
        }
        return list;
    }

    public static List<Integer> getStudentIdsByClass(int classId) throws Exception {
        String sql = "SELECT student_id FROM student_class WHERE class_id = ?";
        List<Integer> list = new ArrayList<>();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getInt(1));
        }
        return list;
    }

    public static String getClassName(int classId) throws Exception {
        String sql = "SELECT name FROM class WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        throw new Exception("Không tìm thấy lớp");
    }
}
