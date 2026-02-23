package com.mycompany.smarttodolist.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Task DTO - Data Transfer Object
 * Đại diện cho bảng Tasks trong database
 * 
 * @author SmartToDoList Team
 */
public class Task {
    
    // Enum cho Priority Level
    public enum Priority {
        LOW(1, "Thấp"),
        MEDIUM(2, "Trung bình"),
        HIGH(3, "Cao");
        
        private final int value;
        private final String displayName;
        
        Priority(int value, String displayName) {
            this.value = value;
            this.displayName = displayName;
        }
        
        public int getValue() {
            return value;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public static Priority fromValue(int value) {
            for (Priority p : Priority.values()) {
                if (p.value == value) return p;
            }
            return MEDIUM; // Default
        }
    }
    
    // Enum cho Status
    public enum Status {
        TODO("TODO", "Cần làm"),
        IN_PROGRESS("IN_PROGRESS", "Đang làm"),
        DONE("DONE", "Hoàn thành");
        
        private final String value;
        private final String displayName;
        
        Status(String value, String displayName) {
            this.value = value;
            this.displayName = displayName;
        }
        
        public String getValue() {
            return value;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public static Status fromValue(String value) {
            for (Status s : Status.values()) {
                if (s.value.equals(value)) return s;
            }
            return TODO; // Default
        }
    }
    
    // ==================== Fields ====================
    
    private int taskId;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private Priority priorityLevel;
    private Status status;
    private Integer categoryId; // Nullable
    private int userId;         // 0 = chưa gán user
    private boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Thông tin liên quan (không lưu trong DB Tasks)
    private Category category; // Object Category đầy đủ
    private List<SubTask> subTasks; // Danh sách subtask
    
    // ==================== Constructors ====================
    
    /**
     * Constructor mặc định
     */
    public Task() {
        this.priorityLevel = Priority.MEDIUM;
        this.status = Status.TODO;
        this.isDeleted = false;
        this.subTasks = new ArrayList<>();
    }
    
    /**
     * Constructor đầy đủ (query từ DB)
     */
    public Task(int taskId, String title, String description, LocalDateTime dueDate,
                Priority priorityLevel, Status status, Integer categoryId,
                boolean isDeleted, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priorityLevel = priorityLevel;
        this.status = status;
        this.categoryId = categoryId;
        this.isDeleted = isDeleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.subTasks = new ArrayList<>();
    }
    
    /**
     * Constructor cho việc tạo mới
     */
    public Task(String title, String description, LocalDateTime dueDate, 
                Priority priorityLevel, Integer categoryId) {
        this();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priorityLevel = priorityLevel;
        this.categoryId = categoryId;
    }
    
    // ==================== Getters & Setters ====================
    
    public int getTaskId() {
        return taskId;
    }
    
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
    
    public Priority getPriorityLevel() {
        return priorityLevel;
    }
    
    public void setPriorityLevel(Priority priorityLevel) {
        this.priorityLevel = priorityLevel;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public Integer getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
    
    public boolean isDeleted() {
        return isDeleted;
    }
    
    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            this.categoryId = category.getCategoryId();
        }
    }
    
    public List<SubTask> getSubTasks() {
        return subTasks;
    }
    
    public void setSubTasks(List<SubTask> subTasks) {
        this.subTasks = subTasks;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Thêm một subtask vào danh sách
     */
    public void addSubTask(SubTask subTask) {
        this.subTasks.add(subTask);
    }
    
    /**
     * Tính phần trăm hoàn thành dựa trên subtasks
     */
    public int getCompletionPercentage() {
        if (subTasks == null || subTasks.isEmpty()) {
            return status == Status.DONE ? 100 : 0;
        }
        long completed = subTasks.stream().filter(SubTask::isCompleted).count();
        return (int) ((completed * 100) / subTasks.size());
    }
    
    /**
     * Kiểm tra task có quá hạn không
     */
    public boolean isOverdue() {
        if (dueDate == null) return false;
        return LocalDateTime.now().isAfter(dueDate) && status != Status.DONE;
    }
    
    /**
     * Kiểm tra task có sắp đến hạn không (< 24h)
     */
    public boolean isDueSoon() {
        if (dueDate == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return now.isBefore(dueDate) && 
               now.plusHours(24).isAfter(dueDate) && 
               status != Status.DONE;
    }
    
    // ==================== Override Methods ====================
    
    @Override
    public String toString() {
        return title;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Task task = (Task) obj;
        return taskId == task.taskId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(taskId);
    }
}
