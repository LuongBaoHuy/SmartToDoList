package com.mycompany.smarttodolist.service;

import com.mycompany.smarttodolist.dao.CategoryDAO;
import com.mycompany.smarttodolist.dto.Category;

import java.sql.SQLException;
import java.util.List;

/**
 * CategoryService - Business Logic Layer cho Category management
 * 
 * @author SmartToDoList Team
 */
public class CategoryService {
    
    private final CategoryDAO categoryDAO;
    
    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }
    
    /**
     * Lấy tất cả categories
     */
    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAll();
    }
    
    /**
     * Lấy category by ID
     */
    public Category getCategoryById(int categoryId) throws SQLException {
        return categoryDAO.getById(categoryId);
    }
    
    /**
     * Thêm category mới
     */
    public int addCategory(Category category) throws SQLException, ValidationException {
        validateCategory(category);
        return categoryDAO.add(category);
    }
    
    /**
     * Cập nhật category
     */
    public boolean updateCategory(Category category) throws SQLException, ValidationException {
        validateCategory(category);
        return categoryDAO.update(category);
    }
    
    /**
     * Xóa category (chỉ khi không có task nào sử dụng)
     */
    public boolean deleteCategory(int categoryId) throws SQLException {
        return categoryDAO.delete(categoryId);
    }
    
    /**
     * Validate category data
     */
    private void validateCategory(Category category) throws ValidationException {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new ValidationException("Tên category không được rỗng");
        }
        
        if (category.getName().length() > 100) {
            throw new ValidationException("Tên category không được quá 100 ký tự");
        }
        
        // Validate color code format (#RRGGBB)
        if (category.getColorCode() != null) {
            String color = category.getColorCode();
            if (!color.matches("^#[0-9A-Fa-f]{6}$")) {
                throw new ValidationException("Mã màu không hợp lệ (phải có dạng #RRGGBB)");
            }
        }
    }
    
    /**
     * Custom exception cho validation errors
     */
    public static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}
