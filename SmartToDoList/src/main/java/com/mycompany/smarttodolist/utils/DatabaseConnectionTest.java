package com.mycompany.smarttodolist.utils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * DatabaseConnectionTest - Unit Test for DatabaseHelper
 * Kiểm tra kết nối database có hoạt động không^
 * 
 * @author SmartToDoList Team
 */
public class DatabaseConnectionTest {
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  SMART TO-DO LIST - DATABASE TEST");
        System.out.println("===========================================\n");
        
        DatabaseHelper dbHelper = DatabaseHelper.getInstance();
        
        // Test 1: Hiển thị thông tin database
        System.out.println("📌 Test 1: Thông tin kết nối");
        System.out.println(dbHelper.getDatabaseInfo());
        System.out.println();
        
        // Test 2: Kiểm tra kết nối đơn giản
        System.out.println("📌 Test 2: Test connection cơ bản");
        boolean isConnected = dbHelper.testConnection();
        if (isConnected) {
            System.out.println("✅ Kết nối database THÀNH CÔNG!");
        } else {
            System.out.println("❌ Kết nối database THẤT BẠI!");
            System.out.println("Vui lòng kiểm tra:");
            System.out.println("  - SQL Server đã chạy chưa?");
            System.out.println("  - Database 'SmartToDoListDB' đã tạo chưa?");
            System.out.println("  - Username/Password trong config.properties đúng chưa?");
            return;
        }
        System.out.println();
        
        // Test 3: Thực thi query thật
        System.out.println("📌 Test 3: Truy vấn dữ liệu thực tế");
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbHelper.getConnection();
            stmt = conn.createStatement();
            
            // Đếm số lượng Categories
            rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM Categories");
            if (rs.next()) {
                int totalCategories = rs.getInt("total");
                System.out.println("✅ Số lượng Categories trong DB: " + totalCategories);
            }
            rs.close();
            
            // Đếm số lượng Tasks
            rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM Tasks WHERE IsDeleted = 0");
            if (rs.next()) {
                int totalTasks = rs.getInt("total");
                System.out.println("✅ Số lượng Tasks trong DB: " + totalTasks);
            }
            rs.close();
            
            // Lấy danh sách Categories
            System.out.println("\n📋 Danh sách Categories:");
            rs = stmt.executeQuery("SELECT Name, ColorCode FROM Categories");
            while (rs.next()) {
                String name = rs.getString("Name");
                String color = rs.getString("ColorCode");
                System.out.println("   - " + name + " (Màu: " + color + ")");
            }
            
            System.out.println("\n✅ TẤT CẢ TEST CASE ĐỀU PASS!");
            System.out.println("🎉 Database đã sẵn sàng cho development!");
            
        } catch (Exception e) {
            System.err.println("\n❌ LỖI KHI THỰC THI TEST:");
            System.err.println("Chi tiết: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Đóng tất cả resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) dbHelper.closeConnection(conn);
            } catch (Exception e) {
                System.err.println("Lỗi khi đóng connection: " + e.getMessage());
            }
        }
        
        System.out.println("\n===========================================");
        System.out.println("  TEST HOÀN TẤT");
        System.out.println("===========================================");
    }
}
