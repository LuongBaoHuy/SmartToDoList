package com.mycompany.smarttodolist.service;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.utils.TrayIconManager;

import java.awt.TrayIcon;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * DeadlineGuardService - Dịch vụ nền kiểm tra deadline
 *
 * Chạy trên daemon thread, cứ mỗi 15 phút kiểm tra:
 *   - Tasks sắp đến hạn trong 24h → thông báo WARNING
 *   - Tasks đã quá hạn           → thông báo ERROR
 *
 * Cách dùng:
 *   DeadlineGuardService.start();   // sau khi đăng nhập
 *   DeadlineGuardService.stop();    // khi đăng xuất / thoát app
 *
 * @author SmartToDoList Team
 */
public class DeadlineGuardService {

    private static final int CHECK_INTERVAL_MINUTES = 15;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm dd/MM");

    private static ScheduledExecutorService scheduler;
    private static boolean running = false;

    // ────────────────────────────────────────────────────────
    //  Lifecycle
    // ────────────────────────────────────────────────────────

    /**
     * Khởi động service (gọi sau khi đăng nhập thành công)
     */
    public static synchronized void start() {
        if (running) return;

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "DeadlineGuard");
            t.setDaemon(true); // Không block JVM exit
            return t;
        });

        // Chạy ngay lập tức, sau đó mỗi CHECK_INTERVAL_MINUTES phút
        scheduler.scheduleAtFixedRate(
            DeadlineGuardService::checkDeadlines,
            0, CHECK_INTERVAL_MINUTES, TimeUnit.MINUTES
        );

        running = true;
        System.out.println("[DeadlineGuard] ✅ Đã khởi động (kiểm tra mỗi "
            + CHECK_INTERVAL_MINUTES + " phút)");
    }

    /**
     * Dừng service (gọi khi đăng xuất hoặc thoát app)
     */
    public static synchronized void stop() {
        if (!running || scheduler == null) return;
        scheduler.shutdownNow();
        running = false;
        System.out.println("[DeadlineGuard] ⏹ Đã dừng.");
    }

    /** Kiểm tra xem service đang chạy không */
    public static boolean isRunning() { return running; }

    // ────────────────────────────────────────────────────────
    //  Core logic
    // ────────────────────────────────────────────────────────

    /**
     * Kiểm tra deadlines và gửi thông báo nếu cần.
     * Chạy trên daemon thread – không được throw exception ra ngoài.
     */
    private static void checkDeadlines() {
        if (!UserService.isLoggedIn()) return;

        try {
            TaskService taskService = new TaskService();

            // ── Tasks quá hạn ─────────────────────────────────────────────
            List<Task> overdue = taskService.getOverdueTasks();
            if (!overdue.isEmpty()) {
                String titles = buildTitleList(overdue, 3);
                TrayIconManager.notify(
                    "⚠️ Task quá hạn!",
                    overdue.size() + " task đã quá hạn:\n" + titles,
                    TrayIcon.MessageType.ERROR
                );
            }

            // ── Tasks sắp đến hạn (trong 24h) ─────────────────────────────
            List<Task> upcoming = taskService.getUpcomingTasks();
            if (!upcoming.isEmpty()) {
                String titles = buildTitleList(upcoming, 3);
                TrayIconManager.notify(
                    "📅 Sắp đến hạn!",
                    upcoming.size() + " task sắp hết hạn:\n" + titles,
                    TrayIcon.MessageType.WARNING
                );
            }

        } catch (SQLException ex) {
            System.err.println("[DeadlineGuard] Lỗi kiểm tra deadline: " + ex.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────
    //  Helpers
    // ────────────────────────────────────────────────────────

    /**
     * Tạo danh sách tiêu đề (tối đa maxCount), kèm deadline nếu có
     */
    private static String buildTitleList(List<Task> tasks, int maxCount) {
        StringBuilder sb = new StringBuilder();
        int count = Math.min(tasks.size(), maxCount);
        for (int i = 0; i < count; i++) {
            Task t = tasks.get(i);
            sb.append("• ").append(t.getTitle());
            if (t.getDueDate() != null) {
                sb.append(" (").append(t.getDueDate().format(FMT)).append(")");
            }
            if (i < count - 1) sb.append("\n");
        }
        if (tasks.size() > maxCount) {
            sb.append("\n... và ").append(tasks.size() - maxCount).append(" task khác");
        }
        return sb.toString();
    }
}
