package com.mycompany.smarttodolist.utils;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.TaskService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * TrayIconManager - Quản lý System Tray và thông báo đẩy
 * 
 * Hiển thị icon ở system tray và gửi notification:
 * - Khi ứng dụng khởi động: kiểm tra tasks sắp đến hạn
 * - Mỗi 1 giờ: kiểm tra lại tasks sắp đến hạn
 * 
 * @author SmartToDoList Team
 */
public class TrayIconManager {

    private static final String APP_NAME = "Smart To-Do List";
    private static TrayIcon trayIcon;
    private static Timer checkTimer;
    private static TaskService taskService;
    private static JFrame mainFrame;

    /**
     * Khởi tạo TrayIcon - gọi một lần khi app start
     */
    public static void initialize(JFrame frame) {
        if (!SystemTray.isSupported()) {
            System.out.println("[TrayIcon] System tray không được hỗ trợ trên máy này.");
            return;
        }

        mainFrame = frame;
        taskService = new TaskService();

        try {
            // Tạo icon 16x16 (vẽ bằng code vì không có file ảnh)
            Image iconImage = createAppIcon();

            trayIcon = new TrayIcon(iconImage, APP_NAME);
            trayIcon.setImageAutoSize(true);
            trayIcon.setToolTip(APP_NAME + "\nBấm đúp để mở ứng dụng");

            // Double-click → mở lại cửa sổ
            trayIcon.addActionListener((ActionEvent e) -> {
                SwingUtilities.invokeLater(() -> {
                    if (mainFrame != null) {
                        mainFrame.setVisible(true);
                        mainFrame.setState(Frame.NORMAL);
                        mainFrame.toFront();
                    }
                });
            });

            // Context menu khi click phải vào tray icon
            PopupMenu popup = new PopupMenu();

            MenuItem itemShow = new MenuItem("📋 Mở ứng dụng");
            itemShow.addActionListener(e -> {
                if (mainFrame != null) {
                    mainFrame.setVisible(true);
                    mainFrame.setState(Frame.NORMAL);
                    mainFrame.toFront();
                }
            });

            MenuItem itemCheck = new MenuItem("🔔 Kiểm tra tasks sắp đến hạn");
            itemCheck.addActionListener(e -> checkAndNotify());

            MenuItem itemExit = new MenuItem("❌ Thoát");
            itemExit.addActionListener(e -> {
                SystemTray.getSystemTray().remove(trayIcon);
                System.exit(0);
            });

            popup.add(itemShow);
            popup.add(itemCheck);
            popup.addSeparator();
            popup.add(itemExit);
            trayIcon.setPopupMenu(popup);

            // Thêm vào system tray
            SystemTray.getSystemTray().add(trayIcon);

            // Ẩn app khỏi taskbar khi minimize (tùy chọn UX)
            setupMinimizeToTray(frame);

            // Kiểm tra ngay khi khởi động (delay 3 giây để UI kịp load)
            Timer startupTimer = new Timer(3000, e -> checkAndNotify());
            startupTimer.setRepeats(false);
            startupTimer.start();

            // Kiểm tra mỗi 1 giờ
            checkTimer = new Timer(60 * 60 * 1000, e -> checkAndNotify());
            checkTimer.setRepeats(true);
            checkTimer.start();

            System.out.println("[TrayIcon] Đã khởi tạo system tray thành công.");

        } catch (AWTException e) {
            System.err.println("[TrayIcon] Không thêm được vào system tray: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra tasks và gửi thông báo nếu cần
     */
    public static void checkAndNotify() {
        if (trayIcon == null) return;

        try {
            List<Task> upcoming = taskService.getUpcomingTasks();  // Trong 24h
            List<Task> overdue  = taskService.getOverdueTasks();    // Đã quá hạn

            int upcomingCount = upcoming != null ? upcoming.size() : 0;
            int overdueCount  = overdue  != null ? overdue.size()  : 0;

            if (overdueCount > 0) {
                notify(
                    "⚠️ Có " + overdueCount + " task quá hạn!",
                    buildTaskList(overdue, 3),
                    TrayIcon.MessageType.WARNING
                );
            } else if (upcomingCount > 0) {
                notify(
                    "🔔 " + upcomingCount + " task sắp đến hạn trong 24h",
                    buildTaskList(upcoming, 3),
                    TrayIcon.MessageType.INFO
                );
            }
            // Không notify nếu không có gì

        } catch (SQLException e) {
            System.err.println("[TrayIcon] Lỗi khi kiểm tra tasks: " + e.getMessage());
        }
    }

    /**
     * Gửi thông báo đến system tray
     */
    public static void notify(String title, String message, TrayIcon.MessageType type) {
        if (trayIcon == null) return;
        trayIcon.displayMessage(APP_NAME + " — " + title, message, type);
    }

    /**
     * Gửi thông báo INFO đơn giản
     */
    public static void notifyInfo(String title, String message) {
        notify(title, message, TrayIcon.MessageType.INFO);
    }

    /**
     * Cập nhật tooltip hiển thị số tasks chưa làm
     */
    public static void updateTooltip() {
        if (trayIcon == null) return;
        try {
            int todoCount = taskService.getTasksByStatus(Task.Status.TODO).size();
            int inProgressCount = taskService.getTasksByStatus(Task.Status.IN_PROGRESS).size();
            trayIcon.setToolTip(APP_NAME + "\n📋 Cần làm: " + todoCount +
                                "\n⚙️ Đang làm: " + inProgressCount +
                                "\nBấm đúp để mở");
        } catch (SQLException e) {
            // ignore
        }
    }

    /**
     * Xóa tray icon (khi app đóng hoàn toàn)
     */
    public static void remove() {
        if (trayIcon != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
        if (checkTimer != null) {
            checkTimer.stop();
        }
    }

    // ===================== Private helpers =====================

    /**
     * Minimize xuống tray thay vì taskbar khi nhấn nút X
     */
    private static void setupMinimizeToTray(JFrame frame) {
        // Override close operation: ẩn thay vì exit
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                frame.setVisible(false);
                if (trayIcon != null) {
                    trayIcon.displayMessage(
                        APP_NAME,
                        "Ứng dụng vẫn đang chạy nền.\nBấm đúp vào icon để mở lại.",
                        TrayIcon.MessageType.INFO
                    );
                }
            }

            @Override
            public void windowIconified(java.awt.event.WindowEvent e) {
                frame.setVisible(false);
            }
        });
    }

    /**
     * Vẽ app icon 32x32 bằng Graphics2D
     */
    private static Image createAppIcon() {
        int size = 32;
        BufferedImage img = new BufferedImage(size, size,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background circle
        g.setColor(new Color(52, 152, 219)); // Blue
        g.fillOval(1, 1, size - 2, size - 2);

        // Checkmark
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(8, 16, 13, 22);
        g.drawLine(13, 22, 24, 10);

        g.dispose();
        return img;
    }

    /**
     * Tạo chuỗi danh sách task để hiện trong notification
     */
    private static String buildTaskList(List<Task> tasks, int maxItems) {
        StringBuilder sb = new StringBuilder();
        int count = Math.min(tasks.size(), maxItems);
        for (int i = 0; i < count; i++) {
            Task t = tasks.get(i);
            sb.append("• ").append(t.getTitle());
            if (t.getDueDate() != null) {
                sb.append(" (").append(UIConstants.formatDate(t.getDueDate())).append(")");
            }
            sb.append("\n");
        }
        if (tasks.size() > maxItems) {
            sb.append("... và ").append(tasks.size() - maxItems).append(" task khác");
        }
        return sb.toString().trim();
    }
}
