package com.mycompany.smarttodolist;

import com.mycompany.smarttodolist.dao.CategoryDAO;
import com.mycompany.smarttodolist.dao.TaskDAO;
import com.mycompany.smarttodolist.dto.Category;
import com.mycompany.smarttodolist.dto.SubTask;
import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.GeminiService;
import com.mycompany.smarttodolist.service.TaskService;
import com.mycompany.smarttodolist.utils.DatabaseHelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * SystemTest - Test toàn bộ hệ thống
 * 
 * @author SmartToDoList Team
 */
public class SystemTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("SMART TO-DO LIST - SYSTEM TEST");
        System.out.println("========================================\n");
        
        // Test 1: Database Connection
        testDatabaseConnection();
        
        // Test 2: Category DAO
        testCategoryDAO();
        
        // Test 3: Task DAO
        testTaskDAO();
        
        // Test 4: Gemini AI Service
        testGeminiService();
        
        // Test 5: Task Service (with validation)
        testTaskService();
        
        System.out.println("\n========================================");
        System.out.println("HOÀN TẤT TẤT CẢ TESTS!");
        System.out.println("========================================");
    }
    
    // ==================== Test Methods ====================
    
    private static void testDatabaseConnection() {
        System.out.println("📊 Test 1: Database Connection");
        System.out.println("--------------------");
        
        try {
            DatabaseHelper dbHelper = DatabaseHelper.getInstance();
            boolean isConnected = dbHelper.testConnection();
            
            if (isConnected) {
                System.out.println("✅ Kết nối database THÀNH CÔNG!");
                
                // Get connection info
                try (Connection conn = dbHelper.getConnection()) {
                    System.out.println("📍 Database: " + conn.getCatalog());
                    System.out.println("🔗 URL: " + conn.getMetaData().getURL());
                }
            } else {
                System.out.println("❌ Kết nối database THẤT BẠI!");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ LỖI: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }
    
    private static void testCategoryDAO() {
        System.out.println("📁 Test 2: Category DAO");
        System.out.println("--------------------");
        
        try {
            CategoryDAO categoryDAO = new CategoryDAO();
            List<Category> categories = categoryDAO.getAll();
            
            System.out.println("✅ Tìm thấy " + categories.size() + " categories:");
            for (Category cat : categories) {
                System.out.println("   - " + cat.getName() + " (" + cat.getColorCode() + ")");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ LỖI: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }
    
    private static void testTaskDAO() {
        System.out.println("📝 Test 3: Task DAO");
        System.out.println("--------------------");
        
        try {
            TaskDAO taskDAO = new TaskDAO();
            
            // Get all tasks
            List<Task> allTasks = taskDAO.getAll();
            System.out.println("✅ Tổng số tasks: " + allTasks.size());
            
            // Get by status
            List<Task> todoTasks = taskDAO.getByStatus(Task.Status.TODO);
            List<Task> inProgressTasks = taskDAO.getByStatus(Task.Status.IN_PROGRESS);
            List<Task> doneTasks = taskDAO.getByStatus(Task.Status.DONE);
            
            System.out.println("📊 Phân bố:");
            System.out.println("   - TODO: " + todoTasks.size());
            System.out.println("   - IN_PROGRESS: " + inProgressTasks.size());
            System.out.println("   - DONE: " + doneTasks.size());
            
            // Get overdue tasks
            List<Task> overdueTasks = taskDAO.getOverdueTasks();
            System.out.println("   - OVERDUE: " + overdueTasks.size());
            
            // Show sample tasks
            if (!allTasks.isEmpty()) {
                System.out.println("\n📄 Tasks mẫu:");
                for (Task task : allTasks) {
                    System.out.println("   - " + task.getTitle() + 
                        " [" + task.getStatus() + "] " +
                        (task.isDueSoon() ? "⚠️" : "") +
                        (task.isOverdue() ? "🔴" : ""));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ LỖI: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }
    
    private static void testGeminiService() {
        System.out.println("🤖 Test 4: Gemini AI Service");
        System.out.println("--------------------");
        
        try {
            GeminiService geminiService = new GeminiService();
            
            System.out.println("🔄 Đang gọi Gemini API...");
            List<SubTask> subTasks = geminiService.generateSubTasks(
                "Học lập trình Java",
                "Tìm hiểu cơ bản về Java và làm project thực tế"
            );
            
            System.out.println("✅ AI tạo được " + subTasks.size() + " subtasks:");
            int i = 1;
            for (SubTask subTask : subTasks) {
                System.out.println("   " + i++ + ". " + subTask.getContent());
            }
            
        } catch (Exception e) {
            System.err.println("❌ LỖI: " + e.getMessage());
            System.err.println("💡 Kiểm tra API key trong config.properties");
            e.printStackTrace();
        }
        
        System.out.println();
    }
    
    private static void testTaskService() {
        System.out.println("🔧 Test 5: Task Service");
        System.out.println("--------------------");
        
        try {
            TaskService taskService = new TaskService();
            
            // Test validation
            System.out.println("📋 Test validation:");
            
            Task invalidTask = new Task();
            invalidTask.setTitle(""); // Empty title
            
            try {
                taskService.addTask(invalidTask);
                System.out.println("❌ Validation không hoạt động!");
            } catch (TaskService.ValidationException e) {
                System.out.println("✅ Validation hoạt động: " + e.getMessage());
            }
            
            // Test add task with subtasks
            System.out.println("\n📝 Test thêm task:");
            Task validTask = new Task();
            validTask.setTitle("Test Task từ SystemTest");
            validTask.setDescription("Đây là task test được tạo tự động");
            validTask.setDueDate(LocalDateTime.now().plusDays(7));
            validTask.setPriorityLevel(Task.Priority.HIGH);
            validTask.setCategoryId(1); // Work
            
            // Add subtasks
            validTask.getSubTasks().add(new SubTask("Subtask 1"));
            validTask.getSubTasks().add(new SubTask("Subtask 2"));
            
            int newTaskId = taskService.addTask(validTask);
            System.out.println("✅ Task mới đã được tạo với ID: " + newTaskId);
            
            // Verify
            Task savedTask = taskService.getTaskWithSubTasks(newTaskId);
            if (savedTask != null) {
                System.out.println("✅ Xác nhận task tồn tại:");
                System.out.println("   - Tiêu đề: " + savedTask.getTitle());
                System.out.println("   - Subtasks: " + savedTask.getSubTasks().size());
            }
            
            // Clean up - delete test task
            TaskDAO taskDAO = new TaskDAO();
            taskDAO.hardDelete(newTaskId);
            System.out.println("🗑️ Đã xóa task test");
            
        } catch (Exception e) {
            System.err.println("❌ LỖI: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }
}
