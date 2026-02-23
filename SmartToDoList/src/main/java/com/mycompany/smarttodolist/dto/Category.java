package com.mycompany.smarttodolist.dto;

import java.time.LocalDateTime;

/**
 * Category DTO - Data Transfer Object
 * Đại diện cho bảng Categories trong database
 * 
 * @author SmartToDoList Team
 */
public class Category {
    
    private int categoryId;
    private String name;
    private String description;
    private String colorCode;
    private LocalDateTime createdAt;
    
    // ==================== Constructors ====================
    
    /**
     * Constructor mặc định
     */
    public Category() {
        this.colorCode = "#3498db"; // Màu mặc định
    }
    
    /**
     * Constructor đầy đủ (dùng khi query từ DB)
     */
    public Category(int categoryId, String name, String description, String colorCode, LocalDateTime createdAt) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.colorCode = colorCode;
        this.createdAt = createdAt;
    }
    
    /**
     * Constructor cho việc tạo mới (không có ID)
     */
    public Category(String name, String description, String colorCode) {
        this.name = name;
        this.description = description;
        this.colorCode = colorCode;
    }
    
    // ==================== Getters & Setters ====================
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // ==================== Override Methods ====================
    
    @Override
    public String toString() {
        return name; // Để hiển thị trong JComboBox
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Category category = (Category) obj;
        return categoryId == category.categoryId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(categoryId);
    }
}
