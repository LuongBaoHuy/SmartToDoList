package com.mycompany.smarttodolist.service;

import com.mycompany.smarttodolist.dto.SubTask;

import java.io.IOException;
import java.util.List;

/**
 * GeminiServiceTest - Test Gemini AI integration
 * 
 * @author SmartToDoList Team
 */
public class GeminiServiceTest {
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  GEMINI AI SERVICE TEST");
        System.out.println("===========================================\n");
        
        GeminiService geminiService = new GeminiService();
        
        // Test case 1: Task đơn giản
        System.out.println("📌 Test 1: Task đơn giản");
        System.out.println("Input: 'Làm đồ án tốt nghiệp'\n");
        
        try {
            List<SubTask> subTasks = geminiService.generateSubTasks("Làm đồ án tốt nghiệp");
            
            System.out.println("✅ AI đã tạo " + subTasks.size() + " subtasks:");
            for (int i = 0; i < subTasks.size(); i++) {
                System.out.println("   " + (i + 1) + ". " + subTasks.get(i).getContent());
            }
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("❌ Lỗi kết nối: " + e.getMessage());
            e.printStackTrace();
            return;
        } catch (GeminiService.GeminiException e) {
            System.err.println("❌ Lỗi Gemini API: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        
        // Test case 2: Task với description
        System.out.println("📌 Test 2: Task với mô tả chi tiết");
        System.out.println("Input: 'Học lập trình Java' + description\n");
        
        try {
            List<SubTask> subTasks = geminiService.generateSubTasks(
                "Học lập trình Java", 
                "Cần học từ cơ bản đến nâng cao, bao gồm OOP, Spring Boot và Database"
            );
            
            System.out.println("✅ AI đã tạo " + subTasks.size() + " subtasks:");
            for (int i = 0; i < subTasks.size(); i++) {
                System.out.println("   " + (i + 1) + ". " + subTasks.get(i).getContent());
            }
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("❌ Lỗi kết nối: " + e.getMessage());
            return;
        } catch (GeminiService.GeminiException e) {
            System.err.println("❌ Lỗi Gemini API: " + e.getMessage());
            return;
        }
        
        // Test case 3: Task tiếng Anh
        System.out.println("📌 Test 3: Task tiếng Anh");
        System.out.println("Input: 'Prepare presentation for meeting'\n");
        
        try {
            List<SubTask> subTasks = geminiService.generateSubTasks("Prepare presentation for meeting");
            
            System.out.println("✅ AI đã tạo " + subTasks.size() + " subtasks:");
            for (int i = 0; i < subTasks.size(); i++) {
                System.out.println("   " + (i + 1) + ". " + subTasks.get(i).getContent());
            }
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("❌ Lỗi kết nối: " + e.getMessage());
            return;
        } catch (GeminiService.GeminiException e) {
            System.err.println("❌ Lỗi Gemini API: " + e.getMessage());
            return;
        }
        
        System.out.println("===========================================");
        System.out.println("✅ TẤT CẢ TEST CASE HOÀN THÀNH!");
        System.out.println("🎉 Gemini Service sẵn sàng sử dụng!");
        System.out.println("===========================================");
    }
}
