package com.mycompany.smarttodolist.service;

import com.mycompany.smarttodolist.dao.TaskDAO;
import com.mycompany.smarttodolist.dao.SubTaskDAO;
import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.dto.SubTask;

import java.sql.SQLException;
import java.util.List;

/**
 * TaskService - Business Logic Layer cho Task management
 * Lớp trung gian giữa View và DAO, xử lý validate và business logic
 * 
 * @author SmartToDoList Team
 */
public class TaskService {
    
    private final TaskDAO taskDAO;
    private final SubTaskDAO subTaskDAO;
    
    public TaskService() {
        this.taskDAO = new TaskDAO();
        this.subTaskDAO = new SubTaskDAO();
    }
    
    /**
     * Lấy tất cả tasks của user hiện tại (không bao gồm đã xóa)
     */
    public List<Task> getAllTasks() throws SQLException {
        return taskDAO.getAllByUser(UserService.getCurrentUserId());
    }
    
    /**
     * Lấy tasks theo status của user hiện tại (cho Kanban board)
     */
    public List<Task> getTasksByStatus(Task.Status status) throws SQLException {
        return taskDAO.getByStatusAndUser(status, UserService.getCurrentUserId());
    }
    
    /**
     * Lấy task by ID kèm subtasks
     */
    public Task getTaskWithSubTasks(int taskId) throws SQLException {
        Task task = taskDAO.getById(taskId);
        if (task != null) {
            List<SubTask> subTasks = subTaskDAO.getByTaskId(taskId);
            task.setSubTasks(subTasks);
        }
        return task;
    }
    
    /**
     * Thêm task mới
     * Validate dữ liệu trước khi lưu
     */
    public int addTask(Task task) throws SQLException, ValidationException {
        // Validate
        validateTask(task);
        
        // Gán user hiện tại
        task.setUserId(UserService.getCurrentUserId());
        
        // Lưu task
        int taskId = taskDAO.add(task);
        
        // Nếu có subtasks, lưu luôn
        if (task.getSubTasks() != null && !task.getSubTasks().isEmpty()) {
            for (SubTask subTask : task.getSubTasks()) {
                subTask.setTaskId(taskId);
            }
            subTaskDAO.addBatch(task.getSubTasks());
        }
        
        return taskId;
    }
    
    /**
     * Cập nhật task (và đồng bộ subtasks nếu có)
     */
    public boolean updateTask(Task task) throws SQLException, ValidationException {
        validateTask(task);
        boolean updated = taskDAO.update(task);
        
        // Đồng bộ subtasks: xóa cũ -> thêm mới
        if (updated && task.getSubTasks() != null) {
            subTaskDAO.deleteByTaskId(task.getTaskId());
            if (!task.getSubTasks().isEmpty()) {
                for (SubTask st : task.getSubTasks()) {
                    st.setTaskId(task.getTaskId());
                }
                subTaskDAO.addBatch(task.getSubTasks());
            }
        }
        return updated;
    }
    
    /**
     * Xóa task (soft delete)
     */
    public boolean deleteTask(int taskId) throws SQLException {
        return taskDAO.softDelete(taskId);
    }
    
    /**
     * Chuyển trạng thái task (cho Kanban drag & drop)
     */
    public boolean moveTaskToStatus(int taskId, Task.Status newStatus) throws SQLException {
        return taskDAO.updateStatus(taskId, newStatus);
    }
    
    /**
     * Lấy tasks sắp đến hạn (trong 24h) của user hiện tại
     */
    public List<Task> getUpcomingTasks() throws SQLException {
        return taskDAO.getUpcomingTasksByUser(UserService.getCurrentUserId());
    }
    
    /**
     * Lấy tasks quá hạn của user hiện tại
     */
    public List<Task> getOverdueTasks() throws SQLException {
        return taskDAO.getOverdueTasksByUser(UserService.getCurrentUserId());
    }
    
    /**
     * Tìm kiếm tasks của user hiện tại
     */
    public List<Task> searchTasks(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTasks();
        }
        return taskDAO.searchByUser(keyword.trim(), UserService.getCurrentUserId());
    }
    
    /**
     * Thêm subtask vào task
     */
    public int addSubTask(SubTask subTask) throws SQLException, ValidationException {
        if (subTask.getContent() == null || subTask.getContent().trim().isEmpty()) {
            throw new ValidationException("Nội dung subtask không được rỗng");
        }
        if (subTask.getContent().length() > 500) {
            throw new ValidationException("Nội dung subtask không được quá 500 ký tự");
        }
        return subTaskDAO.add(subTask);
    }
    
    /**
     * Toggle completed status của subtask
     */
    public boolean toggleSubTaskCompleted(int subTaskId) throws SQLException {
        return subTaskDAO.toggleCompleted(subTaskId);
    }
    
    /**
     * Xóa subtask
     */
    public boolean deleteSubTask(int subTaskId) throws SQLException {
        return subTaskDAO.delete(subTaskId);
    }
    
    /**
     * Validate task data
     */
    private void validateTask(Task task) throws ValidationException {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new ValidationException("Tiêu đề task không được rỗng");
        }
        
        if (task.getTitle().length() > 200) {
            throw new ValidationException("Tiêu đề task không được quá 200 ký tự");
        }
        
        if (task.getDescription() != null && task.getDescription().length() > 5000) {
            throw new ValidationException("Mô tả task không được quá 5000 ký tự");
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
