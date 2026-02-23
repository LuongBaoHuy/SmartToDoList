package com.mycompany.smarttodolist.utils;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * UIConstants - Các hằng số dùng cho giao diện
 * Centralize colors, fonts, sizes để dễ maintain
 * 
 * @author SmartToDoList Team
 */
public class UIConstants {
    
    // ==================== Colors ====================
    
    // Primary colors
    public static final Color PRIMARY_COLOR = new Color(52, 152, 219); // #3498db
    public static final Color PRIMARY_DARK = new Color(41, 128, 185);  // #2980b9
    public static final Color PRIMARY_LIGHT = new Color(174, 214, 241); // #aed6f1
    
    // Status colors
    public static final Color STATUS_TODO = new Color(149, 165, 166);     // Gray
    public static final Color STATUS_IN_PROGRESS = new Color(241, 196, 15); // Yellow
    public static final Color STATUS_DONE = new Color(46, 204, 113);      // Green
    
    // Priority colors
    public static final Color PRIORITY_LOW = new Color(46, 204, 113);    // Green
    public static final Color PRIORITY_MEDIUM = new Color(241, 196, 15); // Yellow
    public static final Color PRIORITY_HIGH = new Color(231, 76, 60);    // Red
    
    // UI colors
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(189, 195, 199);
    public static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    public static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    
    // Alert colors
    public static final Color ALERT_ERROR = new Color(231, 76, 60);    // Red
    public static final Color ALERT_WARNING = new Color(243, 156, 18); // Orange
    public static final Color ALERT_SUCCESS = new Color(46, 204, 113); // Green
    public static final Color ALERT_INFO = new Color(52, 152, 219);    // Blue
    
    // ==================== Fonts ====================
    
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    
    // ==================== Sizes ====================
    
    public static final int CARD_WIDTH = 300;
    public static final int CARD_HEIGHT = 150;
    public static final int CARD_MARGIN = 10;
    public static final int CARD_BORDER_RADIUS = 8;
    
    public static final int BUTTON_HEIGHT = 35;
    public static final int INPUT_HEIGHT = 30;
    
    public static final int SIDEBAR_WIDTH = 250;
    public static final int HEADER_HEIGHT = 60;
    
    // ==================== Spacing ====================
    
    public static final int PADDING_SMALL = 5;
    public static final int PADDING_MEDIUM = 10;
    public static final int PADDING_LARGE = 20;
    
    // ==================== Date Format ====================
    
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    // ==================== Utility Methods ====================
    
    /**
     * Lấy màu theo status
     */
    public static Color getColorByStatus(String status) {
        if (status == null) return STATUS_TODO;
        
        switch (status.toUpperCase()) {
            case "TODO":
                return STATUS_TODO;
            case "IN_PROGRESS":
                return STATUS_IN_PROGRESS;
            case "DONE":
                return STATUS_DONE;
            default:
                return STATUS_TODO;
        }
    }
    
    /**
     * Lấy màu theo priority
     */
    public static Color getColorByPriority(int priority) {
        switch (priority) {
            case 1:
                return PRIORITY_LOW;
            case 2:
                return PRIORITY_MEDIUM;
            case 3:
                return PRIORITY_HIGH;
            default:
                return PRIORITY_MEDIUM;
        }
    }
    
    /**
     * Format LocalDateTime thành string
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATETIME_FORMATTER);
    }
    
    /**
     * Format date only
     */
    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_FORMATTER);
    }
    
    /**
     * Làm tối màu (cho hover effect)
     */
    public static Color darken(Color color, double factor) {
        int r = (int) (color.getRed() * (1 - factor));
        int g = (int) (color.getGreen() * (1 - factor));
        int b = (int) (color.getBlue() * (1 - factor));
        return new Color(r, g, b);
    }
    
    /**
     * Làm sáng màu
     */
    public static Color lighten(Color color, double factor) {
        int r = color.getRed() + (int) ((255 - color.getRed()) * factor);
        int g = color.getGreen() + (int) ((255 - color.getGreen()) * factor);
        int b = color.getBlue() + (int) ((255 - color.getBlue()) * factor);
        return new Color(r, g, b);
    }
    
    // Private constructor để ngăn instantiation
    private UIConstants() {
        throw new AssertionError("Cannot instantiate UIConstants");
    }
}
