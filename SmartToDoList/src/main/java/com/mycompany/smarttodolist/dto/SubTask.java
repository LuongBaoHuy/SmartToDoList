package com.mycompany.smarttodolist.dto;

/**
 * SubTask DTO - Data Transfer Object
 * Đại diện cho bảng SubTasks trong database
 * 
 * @author SmartToDoList Team
 */
public class SubTask {
    
    private int subTaskId;
    private int taskId;
    private String content;
    private boolean isCompleted;
    
    // ==================== Constructors ====================
    
    /**
     * Constructor mặc định
     */
    public SubTask() {
        this.isCompleted = false;
    }
    
    /**
     * Constructor đầy đủ (query từ DB)
     */
    public SubTask(int subTaskId, int taskId, String content, boolean isCompleted) {
        this.subTaskId = subTaskId;
        this.taskId = taskId;
        this.content = content;
        this.isCompleted = isCompleted;
    }
    
    /**
     * Constructor cho việc tạo mới (không có ID)
     */
    public SubTask(int taskId, String content) {
        this.taskId = taskId;
        this.content = content;
        this.isCompleted = false;
    }
    
    /**
     * Constructor từ AI (chưa có taskId và subTaskId)
     */
    public SubTask(String content) {
        this.content = content;
        this.isCompleted = false;
    }
    
    // ==================== Getters & Setters ====================
    
    public int getSubTaskId() {
        return subTaskId;
    }
    
    public void setSubTaskId(int subTaskId) {
        this.subTaskId = subTaskId;
    }
    
    public int getTaskId() {
        return taskId;
    }
    
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Toggle trạng thái completed
     */
    public void toggleCompleted() {
        this.isCompleted = !this.isCompleted;
    }
    
    // ==================== Override Methods ====================
    
    @Override
    public String toString() {
        return (isCompleted ? "[✓] " : "[ ] ") + content;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        SubTask subTask = (SubTask) obj;
        return subTaskId == subTask.subTaskId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(subTaskId);
    }
}
