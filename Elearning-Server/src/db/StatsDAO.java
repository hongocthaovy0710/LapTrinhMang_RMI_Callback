package db;

import model.ClassScoreStats;
import model.DashboardStudent;
import model.DashboardTeacher;

import java.sql.*;

public class StatsDAO {

    // ===== DASHBOARD TEACHER =====
    public static DashboardTeacher teacherDashboard(int teacherId) throws Exception {
        String classSql = "SELECT COUNT(*) FROM class WHERE teacher_id = ?";
        String assignmentSql = """
            SELECT COUNT(*) FROM assignment a
            JOIN class c ON a.class_id = c.id
            WHERE c.teacher_id = ?
        """;
        String submissionSql = """
            SELECT COUNT(*) FROM submission s
            JOIN assignment a ON s.assignment_id = a.id
            JOIN class c ON a.class_id = c.id
            WHERE c.teacher_id = ?
        """;

        int classCount = scalar(classSql, teacherId);
        int assignmentCount = scalar(assignmentSql, teacherId);
        int submissionCount = scalar(submissionSql, teacherId);

        return new DashboardTeacher(classCount, assignmentCount, submissionCount);
    }

    // ===== DASHBOARD STUDENT =====
    public static DashboardStudent studentDashboard(int studentId) throws Exception {
        int classCount = scalar("SELECT COUNT(*) FROM student_class WHERE student_id = ?", studentId);
        int submitted = scalar("SELECT COUNT(*) FROM submission WHERE student_id = ?", studentId);

        int pending = scalar("""
            SELECT COUNT(*)
            FROM assignment a
            JOIN student_class sc ON sc.class_id = a.class_id
            LEFT JOIN submission s ON s.assignment_id = a.id AND s.student_id = ?
            WHERE sc.student_id = ? AND s.id IS NULL AND a.deadline > NOW()
        """, studentId, studentId);

        int graded = scalar("SELECT COUNT(*) FROM submission WHERE student_id = ? AND graded_at IS NOT NULL", studentId);

        return new DashboardStudent(classCount, submitted, pending, graded);
    }

    // =========================================================
    // ✅ NEW: Thống kê điểm theo lớp (AVG tất cả assignment trong lớp)
    // Quy tắc:
    // 0 - <4     : F
    // 4 - <5.5   : D
    // 5.5 - <7   : C
    // 7 - <8.5   : B
    // >= 8.5     : A
    //
    // Không nộp / chưa chấm => score = 0
    // =========================================================
    public static ClassScoreStats getClassScoreStats(int classId) throws Exception {

        String sql = """
            WITH students AS (
              SELECT sc.student_id
              FROM student_class sc
              WHERE sc.class_id = ?
            ),
            assigns AS (
              SELECT a.id AS assignment_id
              FROM assignment a
              WHERE a.class_id = ?
            ),
            grid AS (
              SELECT s.student_id, a.assignment_id
              FROM students s
              CROSS JOIN assigns a
            ),
            score_each AS (
              SELECT
                g.student_id,
                COALESCE(sub.score, 0) AS score
              FROM grid g
              LEFT JOIN submission sub
                ON sub.assignment_id = g.assignment_id
               AND sub.student_id = g.student_id
            ),
            avg_score AS (
              SELECT student_id, AVG(score) AS avg_score
              FROM score_each
              GROUP BY student_id
            )
            SELECT
              SUM(CASE WHEN avg_score < 4 THEN 1 ELSE 0 END) AS f_count,
              SUM(CASE WHEN avg_score >= 4 AND avg_score < 5.5 THEN 1 ELSE 0 END) AS d_count,
              SUM(CASE WHEN avg_score >= 5.5 AND avg_score < 7 THEN 1 ELSE 0 END) AS c_count,
              SUM(CASE WHEN avg_score >= 7 AND avg_score < 8.5 THEN 1 ELSE 0 END) AS b_count,
              SUM(CASE WHEN avg_score >= 8.5 THEN 1 ELSE 0 END) AS a_count,
              COUNT(*) AS total
            FROM avg_score
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, classId);
            ps.setInt(2, classId);

            ResultSet rs = ps.executeQuery();
            rs.next();

            return new ClassScoreStats(
                    rs.getInt("a_count"),
                    rs.getInt("b_count"),
                    rs.getInt("c_count"),
                    rs.getInt("d_count"),
                    rs.getInt("f_count"),
                    rs.getInt("total")
            );
        }
    }

    // ===== helper =====
    private static int scalar(String sql, int... params) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setInt(i + 1, params[i]);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }
}
