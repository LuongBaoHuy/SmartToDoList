package com.mycompany.smarttodolist.dao;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.utils.DatabaseHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TaskDAO - Data Access Object cho bảng Tasks
 * 
 * @author SmartToDoList Team
 */
public class TaskDAO {
    
    private final DatabaseHelper dbHelper;
    
    public TaskDAO() {
        this.dbHelper = DatabaseHelper.getInstance();
    }
    
    /**
     * Lấy tất cả tasks của một user (không bao gồm đã xóa)
     */
    public List<Task> getAll() throws SQLException {
        return getAllByUser(-1); // -1 = không filter
    }
    
    public List<Task> getAllByUser(int userId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, UserID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE IsDeleted = 0" +
                     (userId > 0 ? " AND (UserID = " + userId + " OR UserID IS NULL)" : "") +
                     " ORDER BY CreatedAt DESC";
        return executeQuery(sql);
    }
    
    /**
     * Lấy tasks theo status
     */
    public List<Task> getByStatus(Task.Status status) throws SQLException {
        return getByStatusAndUser(status, -1);
    }

    public List<Task> getByStatusAndUser(Task.Status status, int userId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, UserID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE IsDeleted = 0 AND Status = ?" +
                     (userId > 0 ? " AND (UserID = " + userId + " OR UserID IS NULL)" : "") +
                     " ORDER BY DueDate";
        
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.getValue());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) tasks.add(mapResultSetToTask(rs));
            }
        }
        return tasks;
    }
    
    /**
     * Lấy task theo ID
     */
    public Task getById(int taskId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTask(rs);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Thêm task mới (kèm UserID)
     */
    public int add(Task task) throws SQLException {
        String sql = "INSERT INTO Tasks (Title, Description, DueDate, PriorityLevel, Status, CategoryID, UserID) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            if (task.getDueDate() != null)
                pstmt.setTimestamp(3, Timestamp.valueOf(task.getDueDate()));
            else
                pstmt.setNull(3, Types.TIMESTAMP);
            
            pstmt.setInt(4, task.getPriorityLevel().getValue());
            pstmt.setString(5, task.getStatus().getValue());
            
            if (task.getCategoryId() != null)
                pstmt.setInt(6, task.getCategoryId());
            else
                pstmt.setNull(6, Types.INTEGER);
            
            if (task.getUserId() > 0)
                pstmt.setInt(7, task.getUserId());
            else
                pstmt.setNull(7, Types.INTEGER);
            
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Thêm task thất bại, không lấy được ID");
    }
    
    /**
     * Cập nhật task
     */
    public boolean update(Task task) throws SQLException {
        String sql = "UPDATE Tasks SET Title = ?, Description = ?, DueDate = ?, " +
                     "PriorityLevel = ?, Status = ?, CategoryID = ?, UpdatedAt = GETDATE() " +
                     "WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            
            if (task.getDueDate() != null) {
                pstmt.setTimestamp(3, Timestamp.valueOf(task.getDueDate()));
            } else {
                pstmt.setNull(3, Types.TIMESTAMP);
            }
            
            pstmt.setInt(4, task.getPriorityLevel().getValue());
            pstmt.setString(5, task.getStatus().getValue());
            
            if (task.getCategoryId() != null) {
                pstmt.setInt(6, task.getCategoryId());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }
            
            pstmt.setInt(7, task.getTaskId());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Cập nhật status của task (dùng cho Kanban drag & drop)
     */
    public boolean updateStatus(int taskId, Task.Status newStatus) throws SQLException {
        String sql = "UPDATE Tasks SET Status = ?, UpdatedAt = GETDATE() WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newStatus.getValue());
            pstmt.setInt(2, taskId);
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa mềm task (soft delete)
     */
    public boolean softDelete(int taskId) throws SQLException {
        String sql = "UPDATE Tasks SET IsDeleted = 1, UpdatedAt = GETDATE() WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa vĩnh viễn task (hard delete)
     */
    public boolean hardDelete(int taskId) throws SQLException {
        String sql = "DELETE FROM Tasks WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Lấy tasks sắp đến hạn (trong 24h tới)
     */
    public List<Task> getUpcomingTasks() throws SQLException {
        return getUpcomingTasksByUser(-1);
    }
    
    public List<Task> getUpcomingTasksByUser(int userId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, UserID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE IsDeleted = 0 AND Status != 'DONE' " +
                     "AND DueDate BETWEEN GETDATE() AND DATEADD(HOUR, 24, GETDATE())" +
                     (userId > 0 ? " AND (UserID = " + userId + " OR UserID IS NULL)" : "") +
                     " ORDER BY DueDate";
        return executeQuery(sql);
    }
    
    /**
     * Lấy tasks đã quá hạn
     */
    public List<Task> getOverdueTasks() throws SQLException {
        return getOverdueTasksByUser(-1);
    }
    
    public List<Task> getOverdueTasksByUser(int userId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, UserID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE IsDeleted = 0 AND Status != 'DONE' " +
                     "AND DueDate < GETDATE()" +
                     (userId > 0 ? " AND (UserID = " + userId + " OR UserID IS NULL)" : "") +
                     " ORDER BY DueDate";
        return executeQuery(sql);
    }
    
    /**
     * Tìm kiếm tasks theo từ khóa
     */
    public List<Task> search(String keyword) throws SQLException {
        return searchByUser(keyword, -1);
    }
    
    public List<Task> searchByUser(String keyword, int userId) throws SQLException {
        String sql = "SELECT TaskID, Title, Description, DueDate, PriorityLevel, Status, " +
                     "CategoryID, UserID, IsDeleted, CreatedAt, UpdatedAt " +
                     "FROM Tasks WHERE IsDeleted = 0 AND (Title LIKE ? OR Description LIKE ?)" +
                     (userId > 0 ? " AND (UserID = " + userId + " OR UserID IS NULL)" : "") +
                     " ORDER BY CreatedAt DESC";
        
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String p = "%" + keyword + "%";
            pstmt.setString(1, p);
            pstmt.setString(2, p);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) tasks.add(mapResultSetToTask(rs));
            }
        }
        return tasks;
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Execute query và trả về list tasks
     */
    private List<Task> executeQuery(String sql) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        
        try (Connection conn = dbHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        }
        
        return tasks;
    }
    
    /**
     * Mapping ResultSet sang Task object
     */
    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Timestamp dueDateTs = rs.getTimestamp("DueDate");
        LocalDateTime dueDate = dueDateTs != null ? dueDateTs.toLocalDateTime() : null;
        Timestamp createdAtTs = rs.getTimestamp("CreatedAt");
        LocalDateTime createdAt = createdAtTs != null ? createdAtTs.toLocalDateTime() : null;
        Timestamp updatedAtTs = rs.getTimestamp("UpdatedAt");
        LocalDateTime updatedAt = updatedAtTs != null ? updatedAtTs.toLocalDateTime() : null;
        int categoryIdValue = rs.getInt("CategoryID");
        Integer categoryId = rs.wasNull() ? null : categoryIdValue;
        int userIdValue = rs.getInt("UserID");
        int userId = rs.wasNull() ? 0 : userIdValue;
        
        Task task = new Task(
            rs.getInt("TaskID"),
            rs.getString("Title"),
            rs.getString("Description"),
            dueDate,
            Task.Priority.fromValue(rs.getInt("PriorityLevel")),
            Task.Status.fromValue(rs.getString("Status")),
            categoryId,
            rs.getBoolean("IsDeleted"),
            createdAt,
            updatedAt
        );
        task.setUserId(userId);
        return task;
    }
}
