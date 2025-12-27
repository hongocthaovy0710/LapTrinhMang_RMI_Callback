package db;

import model.User;

import java.sql.*;

public class UserDAO {

    public static User login(String username, String password) throws Exception {
        String sql = """
            SELECT id, role, failed_login, locked, password, student_code
            FROM users WHERE username = ?
        """;

        username = username == null ? "" : username.trim();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (!rs.next())
                throw new Exception("Tài khoản không tồn tại");

            if (rs.getBoolean("locked"))
                throw new Exception("Tài khoản đã bị khóa");

            if (!rs.getString("password").equals(password)) {
                increaseFail(rs.getInt("id"), rs.getInt("failed_login"));
                throw new Exception("Sai mật khẩu");
            }

            resetFail(rs.getInt("id"));

            return new User(
                    rs.getInt("id"),
                    username,
                    rs.getString("role"),
                    rs.getString("student_code")
            );
        }
    }

    // NEW: đăng ký STUDENT có MSSV
    public static User registerStudent(String studentCode, String username, String password) throws Exception {

        studentCode = studentCode == null ? "" : studentCode.trim();
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;

        if (studentCode.isEmpty())
            throw new Exception("Mã sinh viên không được rỗng");
        if (username.isEmpty())
            throw new Exception("Username không được rỗng");
        if (password.isEmpty())
            throw new Exception("Password không được rỗng");

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {

                if (existsUsername(c, username)) throw new Exception("Username đã tồn tại");
                if (existsStudentCode(c, studentCode)) throw new Exception("Mã sinh viên đã tồn tại");

                String sql = """
                    INSERT INTO users(username, password, role, student_code, failed_login, locked)
                    VALUES (?, ?, 'STUDENT', ?, 0, false)
                    RETURNING id
                """;

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, password); // demo plaintext
                    ps.setString(3, studentCode);

                    ResultSet rs = ps.executeQuery();
                    rs.next();

                    int id = rs.getInt(1);
                    c.commit();
                    return new User(id, username, "STUDENT", studentCode);
                }

            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private static boolean existsUsername(Connection c, String username) throws Exception {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private static boolean existsStudentCode(Connection c, String studentCode) throws Exception {
        String sql = "SELECT 1 FROM users WHERE student_code = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentCode);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private static void increaseFail(int id, int fail) throws Exception {
        boolean lock = fail + 1 >= 3;
        String sql = """
            UPDATE users SET failed_login = failed_login + 1, locked = ?
            WHERE id = ?
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, lock);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private static void resetFail(int id) throws Exception {
        String sql = "UPDATE users SET failed_login = 0 WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
