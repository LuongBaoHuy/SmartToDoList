package com.mycompany.smarttodolist.dao;

import com.mycompany.smarttodolist.dto.User;
import com.mycompany.smarttodolist.utils.DatabaseHelper;

import java.sql.*;

/**
 * UserDAO - Data Access Object cho bảng Users
 * Xử lý đăng ký, đăng nhập, tra cứu user
 *
 * @author SmartToDoList Team
 */
public class UserDAO {

    /**
     * Đăng ký user mới - lưu passwordHash (SHA-256)
     * @return UserID vừa tạo, hoặc -1 nếu thất bại
     */
    public int register(String username, String passwordHash, String fullName) throws SQLException {
        String sql = "INSERT INTO Users (Username, PasswordHash, FullName) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);
            ps.setString(3, fullName != null ? fullName.trim() : null);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Kiểm tra username đã tồn tại chưa
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE Username = ?";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Tìm user theo username để xác thực đăng nhập
     * @return User nếu tìm thấy, null nếu không
     */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT UserID, Username, PasswordHash, FullName, CreatedAt " +
                     "FROM Users WHERE Username = ?";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm user theo ID
     */
    public User findById(int userId) throws SQLException {
        String sql = "SELECT UserID, Username, PasswordHash, FullName, CreatedAt " +
                     "FROM Users WHERE UserID = ?";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    /**
     * Cập nhật FullName
     */
    public boolean updateFullName(int userId, String fullName) throws SQLException {
        String sql = "UPDATE Users SET FullName = ? WHERE UserID = ?";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Đổi mật khẩu
     */
    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE Users SET PasswordHash = ? WHERE UserID = ?";

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── Mapper ──────────────────────────────────────────────

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("UserID"));
        u.setUsername(rs.getString("Username"));
        u.setPasswordHash(rs.getString("PasswordHash"));
        u.setFullName(rs.getString("FullName"));

        Timestamp ts = rs.getTimestamp("CreatedAt");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());

        return u;
    }
}
