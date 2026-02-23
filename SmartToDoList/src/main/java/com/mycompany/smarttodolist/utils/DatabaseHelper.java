package com.mycompany.smarttodolist.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseHelper - Singleton Pattern
 * Quản lý kết nối đến SQL Server database
 * 
 * @author SmartToDoList Team
 */
public class DatabaseHelper {
    
    private static DatabaseHelper instance;
    private final String DB_URL;
    private final String DB_USERNAME;
    private final String DB_PASSWORD;
    
    /**
     * Private constructor - Singleton pattern
     * Load cấu hình từ config.properties
     */
    private DatabaseHelper() {
        Properties props = new Properties();
        
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            
            if (input == null) {
                throw new RuntimeException("Không tìm thấy file config.properties");
            }
            
            // Load properties từ file
            props.load(input);
            
            this.DB_URL = props.getProperty("db.url");
            this.DB_USERNAME = props.getProperty("db.username");
            this.DB_PASSWORD = props.getProperty("db.password");
            
            // Validate cấu hình
            if (DB_URL == null || DB_USERNAME == null || DB_PASSWORD == null) {
                throw new RuntimeException("Thiếu thông tin kết nối database trong config.properties");
            }
            
            // Load SQL Server JDBC Driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc file config.properties: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể khởi tạo DatabaseHelper", e);
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy SQL Server JDBC Driver");
            e.printStackTrace();
            throw new RuntimeException("SQL Server JDBC Driver không được cài đặt", e);
        }
    }
    
    /**
     * Lấy instance duy nhất của DatabaseHelper (Singleton)
     * Thread-safe implementation
     * 
     * @return DatabaseHelper instance
     */
    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }
    
    /**
     * Tạo và trả về kết nối mới đến database
     * Lưu ý: Người gọi phải tự đóng connection sau khi sử dụng
     * 
     * @return Connection object
     * @throws SQLException nếu không thể kết nối
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            return conn;
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối database:");
            System.err.println("URL: " + DB_URL);
            System.err.println("Username: " + DB_USERNAME);
            System.err.println("Chi tiết lỗi: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Đóng connection an toàn
     * Không throw exception ra ngoài
     * 
     * @param conn Connection cần đóng
     */
    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Lỗi khi đóng connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Kiểm tra kết nối database có hoạt động không
     * 
     * @return true nếu kết nối thành công, false nếu thất bại
     */
    public boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Test connection thất bại: " + e.getMessage());
            return false;
        } finally {
            closeConnection(conn);
        }
    }
    
    /**
     * Lấy thông tin database URL (ẩn password)
     * Dùng cho logging/debugging
     * 
     * @return Database URL
     */
    public String getDatabaseInfo() {
        return "Database URL: " + DB_URL + " | User: " + DB_USERNAME;
    }
}
