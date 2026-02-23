package com.mycompany.smarttodolist.dao;

import com.mycompany.smarttodolist.dto.Category;
import com.mycompany.smarttodolist.utils.DatabaseHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CategoryDAO - Data Access Object cho bảng Categories
 * 
 * @author SmartToDoList Team
 */
public class CategoryDAO {
    
    private final DatabaseHelper dbHelper;
    
    public CategoryDAO() {
        this.dbHelper = DatabaseHelper.getInstance();
    }
    
    /**
     * Lấy tất cả categories
     */
    public List<Category> getAll() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT CategoryID, Name, Description, ColorCode, CreatedAt FROM Categories ORDER BY Name";
        
        try (Connection conn = dbHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        }
        
        return categories;
    }
    
    /**
     * Lấy category theo ID
     */
    public Category getById(int categoryId) throws SQLException {
        String sql = "SELECT CategoryID, Name, Description, ColorCode, CreatedAt FROM Categories WHERE CategoryID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Thêm category mới
     */
    public int add(Category category) throws SQLException {
        String sql = "INSERT INTO Categories (Name, Description, ColorCode) VALUES (?, ?, ?)";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.setString(3, category.getColorCode());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        
        throw new SQLException("Thêm category thất bại, không lấy được ID");
    }
    
    /**
     * Cập nhật category
     */
    public boolean update(Category category) throws SQLException {
        String sql = "UPDATE Categories SET Name = ?, Description = ?, ColorCode = ? WHERE CategoryID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.setString(3, category.getColorCode());
            pstmt.setInt(4, category.getCategoryId());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa category (chỉ khi không có task nào sử dụng)
     */
    public boolean delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM Categories WHERE CategoryID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Mapping ResultSet sang Category object
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Timestamp createdAtTs = rs.getTimestamp("CreatedAt");
        LocalDateTime createdAt = createdAtTs != null ? createdAtTs.toLocalDateTime() : null;
        
        return new Category(
            rs.getInt("CategoryID"),
            rs.getString("Name"),
            rs.getString("Description"),
            rs.getString("ColorCode"),
            createdAt
        );
    }
}
