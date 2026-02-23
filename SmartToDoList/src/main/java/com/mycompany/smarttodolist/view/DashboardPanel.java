package com.mycompany.smarttodolist.view;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.TaskService;
import com.mycompany.smarttodolist.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * DashboardPanel - Bảng thống kê tổng quan
 *
 * Hiển thị:
 *  - Tổng số task theo trạng thái (Todo / Đang làm / Hoàn thành)
 *  - Số task quá hạn & sắp đến hạn
 *  - Biểu đồ cột đơn giản (vẽ bằng Swing, không cần thư viện ngoài)
 *
 * @author SmartToDoList Team
 */
public class DashboardPanel extends JPanel {

    private final TaskService taskService;

    // Stat labels (để update sau khi refresh)
    private JLabel lblTotalTasks;
    private JLabel lblTodo;
    private JLabel lblInProgress;
    private JLabel lblDone;
    private JLabel lblOverdue;
    private BarChartPanel chartPanel;

    public DashboardPanel(TaskService taskService) {
        this.taskService = taskService;
        setLayout(new BorderLayout());
        setBackground(UIConstants.BACKGROUND_COLOR);
        buildUI();
    }

    // ────────────────────────────────────────────────────────
    //  Build UI
    // ────────────────────────────────────────────────────────

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(41, 128, 185));
        pnlHeader.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("📊 Dashboard – Thống kê tổng quan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.setFont(UIConstants.FONT_BUTTON);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> refresh());
        pnlHeader.add(btnRefresh, BorderLayout.EAST);

        add(pnlHeader, BorderLayout.NORTH);

        // ── Center: stat cards + chart ─────────────────────────────────────
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 20));
        pnlCenter.setBackground(UIConstants.BACKGROUND_COLOR);
        pnlCenter.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Stat cards row
        JPanel pnlCards = new JPanel(new GridLayout(1, 5, 15, 0));
        pnlCards.setBackground(UIConstants.BACKGROUND_COLOR);

        lblTotalTasks = new JLabel("0", SwingConstants.CENTER);
        lblTodo       = new JLabel("0", SwingConstants.CENTER);
        lblInProgress = new JLabel("0", SwingConstants.CENTER);
        lblDone       = new JLabel("0", SwingConstants.CENTER);
        lblOverdue    = new JLabel("0", SwingConstants.CENTER);

        pnlCards.add(createStatCard("📋 Tổng số",     lblTotalTasks, new Color(52, 73, 94)));
        pnlCards.add(createStatCard("📝 Cần làm",      lblTodo,       UIConstants.STATUS_TODO));
        pnlCards.add(createStatCard("⚙️ Đang làm",    lblInProgress, UIConstants.STATUS_IN_PROGRESS));
        pnlCards.add(createStatCard("✅ Hoàn thành",   lblDone,       UIConstants.STATUS_DONE));
        pnlCards.add(createStatCard("⚠️ Quá hạn",     lblOverdue,    UIConstants.ALERT_ERROR));

        pnlCenter.add(pnlCards, BorderLayout.NORTH);

        // Chart
        chartPanel = new BarChartPanel();
        chartPanel.setPreferredSize(new Dimension(600, 280));
        JPanel pnlChartWrap = new JPanel(new BorderLayout());
        pnlChartWrap.setBackground(Color.WHITE);
        pnlChartWrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblChartTitle = new JLabel("Biểu đồ trạng thái task");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChartTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        pnlChartWrap.add(lblChartTitle, BorderLayout.NORTH);
        pnlChartWrap.add(chartPanel, BorderLayout.CENTER);
        pnlCenter.add(pnlChartWrap, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);
    }

    // ────────────────────────────────────────────────────────
    //  Stat card factory
    // ────────────────────────────────────────────────────────

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(15, 10, 15, 10)
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(UIConstants.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);

        // Accent bottom bar
        JPanel accent = new JPanel();
        accent.setBackground(accentColor);
        accent.setPreferredSize(new Dimension(1, 4));

        card.add(lblTitle,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(accent,     BorderLayout.SOUTH);
        return card;
    }

    // ────────────────────────────────────────────────────────
    //  Data loading
    // ────────────────────────────────────────────────────────

    /**
     * Load / refresh statistics – gọi mỗi khi chuyển sang tab Dashboard
     */
    public void refresh() {
        SwingWorker<int[], Void> worker = new SwingWorker<>() {
            @Override
            protected int[] doInBackground() throws Exception {
                List<Task> todo        = taskService.getTasksByStatus(Task.Status.TODO);
                List<Task> inProgress  = taskService.getTasksByStatus(Task.Status.IN_PROGRESS);
                List<Task> done        = taskService.getTasksByStatus(Task.Status.DONE);
                List<Task> overdue     = taskService.getOverdueTasks();

                int cTodo       = todo.size();
                int cInProgress = inProgress.size();
                int cDone       = done.size();
                int cOverdue    = overdue.size();
                int cTotal      = cTodo + cInProgress + cDone;

                return new int[]{cTotal, cTodo, cInProgress, cDone, cOverdue};
            }

            @Override
            protected void done() {
                try {
                    int[] stats = get();
                    lblTotalTasks.setText(String.valueOf(stats[0]));
                    lblTodo.setText(String.valueOf(stats[1]));
                    lblInProgress.setText(String.valueOf(stats[2]));
                    lblDone.setText(String.valueOf(stats[3]));
                    lblOverdue.setText(String.valueOf(stats[4]));

                    chartPanel.setData(
                        new String[]{"Cần làm", "Đang làm", "Hoàn thành", "Quá hạn"},
                        new int[]{stats[1], stats[2], stats[3], stats[4]},
                        new Color[]{
                            UIConstants.STATUS_TODO,
                            UIConstants.STATUS_IN_PROGRESS,
                            UIConstants.STATUS_DONE,
                            UIConstants.ALERT_ERROR
                        }
                    );
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    // ────────────────────────────────────────────────────────
    //  Inner class: simple bar chart
    // ────────────────────────────────────────────────────────

    /**
     * BarChartPanel - Biểu đồ cột vẽ bằng Graphics2D
     */
    static class BarChartPanel extends JPanel {

        private String[] labels = {};
        private int[] values    = {};
        private Color[] colors  = {};

        BarChartPanel() {
            setBackground(Color.WHITE);
        }

        void setData(String[] labels, int[] values, Color[] colors) {
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (labels == null || labels.length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padding = 40;
            int barAreaW = w - padding * 2;
            int barAreaH = h - padding * 2 - 20; // 20 for labels

            int maxVal = 1;
            for (int v : values) if (v > maxVal) maxVal = v;

            int n = labels.length;
            int barW = barAreaW / (n * 2);  // bar width with gap
            int gap  = barW;

            int startX = padding + gap / 2;

            // Draw baseline
            g2.setColor(UIConstants.BORDER_COLOR);
            g2.drawLine(padding, h - padding - 20, w - padding, h - padding - 20);

            for (int i = 0; i < n; i++) {
                int barH = (int) ((double) values[i] / maxVal * barAreaH);
                int x = startX + i * (barW + gap);
                int y = h - padding - 20 - barH;

                // Bar fill
                Color base = colors != null && i < colors.length ? colors[i] : UIConstants.PRIMARY_COLOR;
                g2.setColor(base);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);

                // Value on top
                g2.setColor(UIConstants.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                String val = String.valueOf(values[i]);
                FontMetrics fm = g2.getFontMetrics();
                int valX = x + (barW - fm.stringWidth(val)) / 2;
                g2.drawString(val, valX, y - 4);

                // Label below baseline
                g2.setColor(UIConstants.TEXT_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fmL = g2.getFontMetrics();
                String lbl = labels[i];
                int lblX = x + (barW - fmL.stringWidth(lbl)) / 2;
                g2.drawString(lbl, lblX, h - padding - 4);
            }

            g2.dispose();
        }
    }
}
