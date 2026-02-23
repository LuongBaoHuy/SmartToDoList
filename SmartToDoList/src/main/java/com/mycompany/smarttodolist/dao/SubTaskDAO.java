package com.mycompany.smarttodolist.dao;

import com.mycompany.smarttodolist.dto.SubTask;
import com.mycompany.smarttodolist.utils.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SubTaskDAO - Data Access Object cho bảng SubTasks
 * 
 * @author SmartToDoList Team
 */
public class SubTaskDAO {
    
    private final DatabaseHelper dbHelper;
    
    public SubTaskDAO() {
        this.dbHelper = DatabaseHelper.getInstance();
    }
    
    /**
     * Lấy tất cả subtasks của một task
     */
    public List<SubTask> getByTaskId(int taskId) throws SQLException {
        String sql = "SELECT SubTaskID, TaskID, Content, IsCompleted " +
                     "FROM SubTasks WHERE TaskID = ? ORDER BY SubTaskID";
        
        List<SubTask> subTasks = new ArrayList<>();
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    subTasks.add(mapResultSetToSubTask(rs));
                }
            }
        }
        
        return subTasks;
    }
    
    /**
     * Thêm subtask mới
     */
    public int add(SubTask subTask) throws SQLException {
        String sql = "INSERT INTO SubTasks (TaskID, Content, IsCompleted) VALUES (?, ?, ?)";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, subTask.getTaskId());
            pstmt.setString(2, subTask.getContent());
            pstmt.setBoolean(3, subTask.isCompleted());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        
        throw new SQLException("Thêm subtask thất bại, không lấy được ID");
    }
    
    /**
     * Thêm nhiều subtasks cùng lúc (cho AI generation)
     */
    public void addBatch(List<SubTask> subTasks) throws SQLException {
        String sql = "INSERT INTO SubTasks (TaskID, Content, IsCompleted) VALUES (?, ?, ?)";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false); // Bắt đầu transaction
            
            try {
                for (SubTask subTask : subTasks) {
                    pstmt.setInt(1, subTask.getTaskId());
                    pstmt.setString(2, subTask.getContent());
                    pstmt.setBoolean(3, subTask.isCompleted());
                    pstmt.addBatch();
                }
                
                pstmt.executeBatch();
                conn.commit(); // Commit transaction
                
            } catch (SQLException e) {
                conn.rollback(); // Rollback nếu có lỗi
                throw e;
            } finally {
                conn.setAutoCommit(true); // Reset auto commit
            }
        }
    }
    
    /**
     * Cập nhật subtask
     */
    public boolean update(SubTask subTask) throws SQLException {
        String sql = "UPDATE SubTasks SET Content = ?, IsCompleted = ? WHERE SubTaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, subTask.getContent());
            pstmt.setBoolean(2, subTask.isCompleted());
            pstmt.setInt(3, subTask.getSubTaskId());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Toggle trạng thái completed của subtask
     */
    public boolean toggleCompleted(int subTaskId) throws SQLException {
        String sql = "UPDATE SubTasks SET IsCompleted = ~IsCompleted WHERE SubTaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, subTaskId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa subtask
     */
    public boolean delete(int subTaskId) throws SQLException {
        String sql = "DELETE FROM SubTasks WHERE SubTaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, subTaskId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa tất cả subtasks của một task
     */
    public boolean deleteByTaskId(int taskId) throws SQLException {
        String sql = "DELETE FROM SubTasks WHERE TaskID = ?";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Đếm số subtask đã hoàn thành của một task
     */
    public int countCompleted(int taskId) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM SubTasks WHERE TaskID = ? AND IsCompleted = 1";
        
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Mapping ResultSet sang SubTask object
     */
    private SubTask mapResultSetToSubTask(ResultSet rs) throws SQLException {
        return new SubTask(
            rs.getInt("SubTaskID"),
            rs.getInt("TaskID"),
            rs.getString("Content"),
            rs.getBoolean("IsCompleted")
        );
    }
}
