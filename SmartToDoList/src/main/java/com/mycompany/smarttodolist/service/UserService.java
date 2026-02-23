package com.mycompany.smarttodolist.service;

import com.mycompany.smarttodolist.dao.UserDAO;
import com.mycompany.smarttodolist.dto.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

/**
 * UserService - Business logic cho đăng nhập / đăng ký
 * Quản lý session (user đang đăng nhập) theo Singleton pattern
 *
 * @author SmartToDoList Team
 */
public class UserService {

    // ─── Session (duy nhất trong JVM) ────────────────────────
    private static User currentUser = null;

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // ────────────────────────────────────────────────────────
    //  Đăng ký
    // ────────────────────────────────────────────────────────

    /**
     * Đăng ký tài khoản mới.
     * @throws AuthException nếu dữ liệu không hợp lệ hoặc username đã tồn tại
     */
    public User register(String username, String password, String confirmPassword,
                         String fullName) throws SQLException, AuthException {

        // Validate
        if (username == null || username.trim().isEmpty())
            throw new AuthException("Tên đăng nhập không được để trống!");
        if (username.trim().length() < 3)
            throw new AuthException("Tên đăng nhập phải có ít nhất 3 ký tự!");
        if (!username.trim().matches("[a-zA-Z0-9_]+"))
            throw new AuthException("Tên đăng nhập chỉ được chứa chữ, số và dấu gạch dưới!");

        if (password == null || password.length() < 6)
            throw new AuthException("Mật khẩu phải có ít nhất 6 ký tự!");
        if (!password.equals(confirmPassword))
            throw new AuthException("Xác nhận mật khẩu không khớp!");

        if (userDAO.usernameExists(username.trim()))
            throw new AuthException("Tên đăng nhập '" + username.trim() + "' đã được sử dụng!");

        // Hash password và lưu
        String hash = hashPassword(password);
        int newId = userDAO.register(username.trim(), hash,
                                     fullName != null ? fullName.trim() : null);

        User user = userDAO.findById(newId);
        currentUser = user;
        return user;
    }

    // ────────────────────────────────────────────────────────
    //  Đăng nhập
    // ────────────────────────────────────────────────────────

    /**
     * Xác thực đăng nhập.
     * @throws AuthException nếu sai username/password
     */
    public User login(String username, String password) throws SQLException, AuthException {
        if (username == null || username.trim().isEmpty())
            throw new AuthException("Vui lòng nhập tên đăng nhập!");
        if (password == null || password.isEmpty())
            throw new AuthException("Vui lòng nhập mật khẩu!");

        User user = userDAO.findByUsername(username.trim());
        if (user == null)
            throw new AuthException("Tên đăng nhập không tồn tại!");

        String hash = hashPassword(password);
        if (!hash.equals(user.getPasswordHash()))
            throw new AuthException("Mật khẩu không chính xác!");

        currentUser = user;
        return user;
    }

    // ────────────────────────────────────────────────────────
    //  Session
    // ────────────────────────────────────────────────────────

    public static User getCurrentUser()        { return currentUser; }
    public static int  getCurrentUserId()      { return currentUser != null ? currentUser.getUserId() : -1; }
    public static boolean isLoggedIn()         { return currentUser != null; }
    public static void logout()                { currentUser = null; }
    public static String getDisplayName()      { return currentUser != null ? currentUser.getDisplayName() : "Khách"; }

    // ────────────────────────────────────────────────────────
    //  Đổi mật khẩu
    // ────────────────────────────────────────────────────────

    public void changePassword(String oldPassword, String newPassword,
                               String confirmPassword) throws SQLException, AuthException {
        if (currentUser == null)
            throw new AuthException("Chưa đăng nhập!");
        if (!hashPassword(oldPassword).equals(currentUser.getPasswordHash()))
            throw new AuthException("Mật khẩu cũ không đúng!");
        if (newPassword == null || newPassword.length() < 6)
            throw new AuthException("Mật khẩu mới phải có ít nhất 6 ký tự!");
        if (!newPassword.equals(confirmPassword))
            throw new AuthException("Xác nhận mật khẩu mới không khớp!");

        String newHash = hashPassword(newPassword);
        userDAO.updatePassword(currentUser.getUserId(), newHash);
        currentUser.setPasswordHash(newHash);
    }

    // ────────────────────────────────────────────────────────
    //  Hashing
    // ────────────────────────────────────────────────────────

    /**
     * Hash password bằng SHA-256 (hex string)
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 không khả dụng", e);
        }
    }

    // ────────────────────────────────────────────────────────
    //  Exception
    // ────────────────────────────────────────────────────────

    public static class AuthException extends Exception {
        public AuthException(String message) { super(message); }
    }
}
