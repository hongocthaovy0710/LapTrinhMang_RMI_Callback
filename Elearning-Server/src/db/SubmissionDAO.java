package db;

import model.Submission;

import java.sql.*;
import java.util.*;

public class SubmissionDAO {

    public static int submit(int assignmentId, int studentId,
                             String content, String fileName, String filePath) throws Exception {

        // ✅ server time check (DB NOW)
        String check = """
            SELECT 1 FROM assignment
            WHERE id = ? AND deadline > NOW()
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(check)) {
            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new Exception("Quá deadline hoặc bài không tồn tại");
        }

        String upsert = """
            INSERT INTO submission(assignment_id, student_id, content, file_name, file_path)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (assignment_id, student_id)
            DO UPDATE SET content = EXCLUDED.content,
                          file_name = EXCLUDED.file_name,
                          file_path = EXCLUDED.file_path,
                          submit_time = NOW()
            RETURNING id
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(upsert)) {

            ps.setInt(1, assignmentId);
            ps.setInt(2, studentId);
            ps.setString(3, content);
            ps.setString(4, fileName);
            ps.setString(5, filePath);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    // ✅ FIX: trả thêm MSSV (student_code)
    public static List<Submission> getByAssignment(int assignmentId) throws Exception {
        String sql = """
            SELECT s.id, s.assignment_id, s.student_id,
                   u.username, u.student_code,
                   s.submit_time, s.content, s.file_name,
                   s.score, s.feedback, s.graded_at
            FROM submission s
            JOIN users u ON s.student_id = u.id
            WHERE s.assignment_id = ?
            ORDER BY s.submit_time DESC
        """;

        List<Submission> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String fn = rs.getString("file_name");
                Timestamp graded = rs.getTimestamp("graded_at");
                Double score = rs.getObject("score") == null ? null : rs.getDouble("score");

                // ✅ dùng constructor MỚI có studentCode
                list.add(new Submission(
                        rs.getInt("id"),
                        rs.getInt("assignment_id"),
                        rs.getInt("student_id"),
                        rs.getString("username"),
                        rs.getString("student_code"), // <- MSSV
                        rs.getTimestamp("submit_time") == null ? null : rs.getTimestamp("submit_time").toLocalDateTime(),
                        rs.getString("content"),
                        fn,
                        fn != null,
                        score,
                        rs.getString("feedback"),
                        graded == null ? null : graded.toLocalDateTime()
                ));
            }
        }
        return list;
    }

    public static String getSubmissionFilePath(int submissionId) throws Exception {
        String sql = "SELECT file_path FROM submission WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, submissionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        throw new Exception("Không tìm thấy file bài nộp");
    }

    public static String getSubmissionFileName(int submissionId) throws Exception {
        String sql = "SELECT file_name FROM submission WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, submissionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        throw new Exception("Không tìm thấy file bài nộp");
    }

    public static void grade(int submissionId, double score, String feedback) throws Exception {
        String sql = """
            UPDATE submission
            SET score = ?, feedback = ?, graded_at = NOW()
            WHERE id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDouble(1, score);
            ps.setString(2, feedback);
            ps.setInt(3, submissionId);

            int updated = ps.executeUpdate();
            if (updated == 0) throw new Exception("Submission không tồn tại");
        }
    }

    public static int getStudentIdBySubmission(int submissionId) throws Exception {
        String sql = "SELECT student_id FROM submission WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, submissionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        throw new Exception("Submission không tồn tại");
    }
}
