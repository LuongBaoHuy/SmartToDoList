/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.smarttodolist;

import com.formdev.flatlaf.FlatLightLaf;
// import com.formdev.flatlaf.FlatDarkLaf; // Uncomment for dark theme

/**
 * SmartToDoList - Main Application Entry Point
 * 
 * @author SuperHappy
 */
public class SmartToDoList {

    public static void main(String[] args) {
        // Apply FlatLaf Look and Feel (Modern UI)
        try {
            FlatLightLaf.setup();
            System.out.println("✅ FlatLaf theme applied successfully");
        } catch (Exception e) {
            System.err.println("⚠️ Failed to initialize FlatLaf, using default Look and Feel");
            e.printStackTrace();
        }
        
        // Launch application on Event Dispatch Thread
        java.awt.EventQueue.invokeLater(() -> {
            System.out.println("🚀 Starting Smart To-Do List Application...");
            
            // Hiển thị màn hình đăng nhập trước
            com.mycompany.smarttodolist.view.LoginDialog loginDialog =
                new com.mycompany.smarttodolist.view.LoginDialog(null);
            loginDialog.setVisible(true);
            
            // Nếu người dùng đóng mà không đăng nhập → thoát app
            if (!loginDialog.isLoginSuccess()) {
                System.exit(0);
            }
            
            // Đăng nhập thành công → mở MainFrame
            com.mycompany.smarttodolist.view.MainFrameDemo frame =
                new com.mycompany.smarttodolist.view.MainFrameDemo();
            frame.setVisible(true);
            
            // Khởi tạo System Tray (thông báo tasks sắp đến hạn)
            com.mycompany.smarttodolist.utils.TrayIconManager.initialize(frame);            
            // Khởi động DeadlineGuard (kiểm tra deadline mỗi 15 phút)
            com.mycompany.smarttodolist.service.DeadlineGuardService.start();        });
    }
}
