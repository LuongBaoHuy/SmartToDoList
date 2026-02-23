package com.mycompany.smarttodolist.view;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.TaskService;
import com.mycompany.smarttodolist.service.UserService;
import com.mycompany.smarttodolist.utils.TrayIconManager;
import com.mycompany.smarttodolist.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * MainFrameDemo - Giao diện demo có thể chạy ngay
 * 
 * File này được tạo để TEST nhanh, KHÔNG dùng NetBeans GUI Builder.
 * Để edit bằng GUI Builder, hãy sử dụng file MainFrame.java gốc.
 * 
 * @author SmartToDoList Team
 */
public class MainFrameDemo extends JFrame {
    
    // Services
    private final TaskService taskService;
    
    // UI Components - Sidebar
    private JPanel pnlSidebar;
    private JButton btnAllTasks;
    private JButton btnCompleted;
    private JButton btnOverdue;
    private JButton btnAddTask;
    
    // UI Components - Header
    private JPanel pnlHeader;
    private JTextField txtSearch;
    private JComboBox<String> cboCategory;
    
    // UI Components - Main
    private JPanel pnlMain;
    private JPanel pnlTodo;
    private JPanel pnlInProgress;
    private JPanel pnlDone;
    
    // Dashboard
    private DashboardPanel dashboardPanel;
    private JPanel pnlCenter;          // CardLayout wrapper
    private CardLayout cardLayout;
    
    // Drag & Drop handler
    private KanbanDragHandler dragHandler;
    
    /**
     * Constructor
     */
    public MainFrameDemo() {
        this.taskService = new TaskService();
        
        initComponents();
        setupEventHandlers();
        
        // Khởi tạo Drag & Drop sau khi UI đã sẵn sàng
        dragHandler = new KanbanDragHandler(
            this, pnlTodo, pnlInProgress, pnlDone,
            taskService, this::refreshAllTasks
        );
        
        loadInitialData();
    }
    
    /**
     * Khởi tạo components
     */
    private void initComponents() {
        // Setup JFrame
        setTitle("Smart To-Do List - DEMO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Create Sidebar
        createSidebar();
        
        // Create Header
        createHeader();
        
        // Create Main Panel (Kanban Board)
        createMainPanel();
    }
    
    /**
     * Tạo Sidebar
     */
    private void createSidebar() {
        pnlSidebar = new JPanel();
        pnlSidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, getHeight()));
        pnlSidebar.setBackground(new Color(44, 62, 80)); // Dark blue-gray
        pnlSidebar.setLayout(new BoxLayout(pnlSidebar, BoxLayout.Y_AXIS));
        pnlSidebar.setBorder(new EmptyBorder(20, 15, 20, 15));
        
        // Logo/Title
        JLabel lblTitle = new JLabel("Smart To-Do List");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlSidebar.add(lblTitle);
        pnlSidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Buttons
        btnAllTasks = createSidebarButton("📋 Tất cả Task");
        btnCompleted = createSidebarButton("✅ Đã hoàn thành");
        btnOverdue   = createSidebarButton("⚠️ Quá hạn");
        JButton btnDashboard = createSidebarButton("📊 Dashboard");
        btnDashboard.addActionListener(e -> {
            cardLayout.show(pnlCenter, "DASHBOARD");
            dashboardPanel.refresh();
        });
        // Restore Kanban view on other buttons
        btnAllTasks.addActionListener(e2 -> { cardLayout.show(pnlCenter, "KANBAN"); handleShowAllTasks(); });
        btnCompleted.addActionListener(e2 -> { cardLayout.show(pnlCenter, "KANBAN"); handleShowCompleted(); });
        btnOverdue.addActionListener(e2   -> { cardLayout.show(pnlCenter, "KANBAN"); handleShowOverdue(); });
        
       pnlSidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        
        btnAddTask = createSidebarButton("➕ Thêm Task");
        btnAddTask.setBackground(UIConstants.PRIMARY_COLOR);
        btnAddTask.setForeground(Color.WHITE);
        
        pnlSidebar.add(Box.createVerticalGlue());
        
        // User display + logout at bottom
        JLabel lblUser = new JLabel("👤 " + UserService.getDisplayName());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(new Color(189, 195, 199));
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlSidebar.add(lblUser);
        pnlSidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        
        JButton btnLogout = createSidebarButton("🚪 Đăng xuất");
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btnLogout.setBackground(new Color(231, 76, 60)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btnLogout.setBackground(new Color(192, 57, 43)); }
        });
        btnLogout.addActionListener(e -> handleLogout());
        
        add(pnlSidebar, BorderLayout.WEST);
    }
    
    /**
     * Tạo button cho sidebar
     */
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_NORMAL);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 40));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(UIConstants.PRIMARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (text.equals("➕ Thêm Task")) {
                    btn.setBackground(UIConstants.PRIMARY_COLOR);
                } else {
                    btn.setBackground(new Color(52, 73, 94));
                }
            }
        });
        
        pnlSidebar.add(btn);
        pnlSidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        
        return btn;
    }
    
    /**
     * Tạo Header
     */
    private void createHeader() {
        pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        pnlHeader.setPreferredSize(new Dimension(getWidth(), UIConstants.HEADER_HEIGHT));
        pnlHeader.setBackground(Color.WHITE);
        pnlHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER_COLOR));
        
        // Search field
        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        pnlHeader.add(lblSearch);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, UIConstants.INPUT_HEIGHT));
        txtSearch.setFont(UIConstants.FONT_NORMAL);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(5, 10, 5, 10)
        ));
        pnlHeader.add(txtSearch);
        
        // Category filter
        JLabel lblFilter = new JLabel("Danh mục:");
        lblFilter.setFont(UIConstants.FONT_NORMAL);
        pnlHeader.add(lblFilter);
        
        cboCategory = new JComboBox<>(new String[]{"Tất cả", "Học tập", "Cá nhân", "Công việc"});
        cboCategory.setFont(UIConstants.FONT_NORMAL);
        cboCategory.setPreferredSize(new Dimension(150, UIConstants.INPUT_HEIGHT));
        pnlHeader.add(cboCategory);
        
        add(pnlHeader, BorderLayout.NORTH);
    }
    
    /**
     * Tạo Main Panel (Kanban Board)
     */
    private void createMainPanel() {
        pnlMain = new JPanel(new GridLayout(1, 3, 15, 0));
        pnlMain.setBackground(UIConstants.BACKGROUND_COLOR);
        pnlMain.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Create 3 columns: TODO, IN_PROGRESS, DONE
        pnlTodo = createKanbanColumn("📝 CẦN LÀM", UIConstants.STATUS_TODO);
        pnlInProgress = createKanbanColumn("⚙️ ĐANG LÀM", UIConstants.STATUS_IN_PROGRESS);
        pnlDone = createKanbanColumn("✅ HOÀN THÀNH", UIConstants.STATUS_DONE);
        
        pnlMain.add(pnlTodo);
        pnlMain.add(pnlInProgress);
        pnlMain.add(pnlDone);
        
        // Wrap Kanban + Dashboard in CardLayout
        cardLayout = new CardLayout();
        pnlCenter = new JPanel(cardLayout);
        pnlCenter.add(pnlMain,       "KANBAN");
        dashboardPanel = new DashboardPanel(taskService);
        pnlCenter.add(dashboardPanel, "DASHBOARD");
        
        add(pnlCenter, BorderLayout.CENTER);
    }
    
    /**
     * Tạo một cột Kanban
     */
    private JPanel createKanbanColumn(String title, Color headerColor) {
        JPanel column = new JPanel(new BorderLayout());
        column.setBackground(Color.WHITE);
        column.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1));
        
        // Header
        JLabel lblHeader = new JLabel(title, SwingConstants.CENTER);
        lblHeader.setFont(UIConstants.FONT_HEADING);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(UIConstants.lighten(headerColor, 0.7));
        lblHeader.setForeground(UIConstants.TEXT_PRIMARY);
        lblHeader.setBorder(new EmptyBorder(10, 10, 10, 10));
        column.add(lblHeader, BorderLayout.NORTH);
        
        // Tasks container
        JPanel tasksContainer = new JPanel();
        tasksContainer.setLayout(new BoxLayout(tasksContainer, BoxLayout.Y_AXIS));
        tasksContainer.setBackground(UIConstants.BACKGROUND_COLOR);
        tasksContainer.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(tasksContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        column.add(scrollPane, BorderLayout.CENTER);
        
        return column;
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        btnAddTask.addActionListener(e -> handleAddTask());
        // btnAllTasks, btnCompleted, btnOverdue listeners already added in createSidebar()
        
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                handleSearch();
            }
        });
        
        cboCategory.addActionListener(e -> handleCategoryFilter());
    }
    
    /**
     * Load dữ liệu ban đầu
     */
    private void loadInitialData() {
        SwingUtilities.invokeLater(() -> {
            try {
                loadTasksToKanban();
            } catch (SQLException e) {
                showError("Không thể tải dữ liệu: " + e.getMessage());
            }
        });
    }
    
    /**
     * Load tasks lên Kanban board
     */
    private void loadTasksToKanban() throws SQLException {
        // Clear existing tasks
        clearKanbanColumns();
        
        // Load tasks by status
        loadTasksToColumn(Task.Status.TODO, pnlTodo);
        loadTasksToColumn(Task.Status.IN_PROGRESS, pnlInProgress);
        loadTasksToColumn(Task.Status.DONE, pnlDone);
    }
    
    /**
     * Refresh lại tất cả tasks (với error handling)
     */
    private void refreshAllTasks() {
        try {
            loadTasksToKanban();
            TrayIconManager.updateTooltip(); // Cập nhật tooltip tray
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải lại tasks: " + e.getMessage(),
                "Lỗi", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Xử lý đăng xuất
     */
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc chắn muốn đăng xuất không?",
            "Đăng xuất", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        UserService.logout();
        com.mycompany.smarttodolist.service.DeadlineGuardService.stop();
        dispose(); // Đóng MainFrame
        
        // Quay lại màn hình đăng nhập
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);
            if (!loginDialog.isLoginSuccess()) {
                System.exit(0);
            }
            MainFrameDemo frame = new MainFrameDemo();
            frame.setVisible(true);
            com.mycompany.smarttodolist.utils.TrayIconManager.initialize(frame);
            com.mycompany.smarttodolist.service.DeadlineGuardService.start();
        });
    }
    
    /**
     * Clear tất cả tasks khỏi Kanban
     */
    private void clearKanbanColumns() {
        clearColumn(pnlTodo);
        clearColumn(pnlInProgress);
        clearColumn(pnlDone);
    }
    
    /**
     * Clear một cột
     */
    private void clearColumn(JPanel column) {
        JScrollPane scrollPane = (JScrollPane) column.getComponent(1);
        JPanel container = (JPanel) scrollPane.getViewport().getView();
        container.removeAll();
        container.revalidate();
        container.repaint();
    }
    
    /**
     * Load tasks vào một cột
     */
    private void loadTasksToColumn(Task.Status status, JPanel column) throws SQLException {
        JScrollPane scrollPane = (JScrollPane) column.getComponent(1);
        JPanel container = (JPanel) scrollPane.getViewport().getView();
        
        var tasks = taskService.getTasksByStatus(status);
        
        for (Task task : tasks) {
            JPanel taskCard = createTaskCard(task);
            container.add(taskCard);
            container.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        // Add placeholder if empty
        if (tasks.isEmpty()) {
            JLabel lblEmpty = new JLabel("Không có task", SwingConstants.CENTER);
            lblEmpty.setFont(UIConstants.FONT_SMALL);
            lblEmpty.setForeground(UIConstants.TEXT_SECONDARY);
            container.add(lblEmpty);
        }
        
        container.revalidate();
        container.repaint();
    }
    
    /**
     * Tạo task card
     */
    private JPanel createTaskCard(Task task) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIConstants.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Title
        JLabel lblTitle = new JLabel(task.getTitle());
        lblTitle.setFont(UIConstants.FONT_HEADING);
        lblTitle.setForeground(UIConstants.TEXT_PRIMARY);
        card.add(lblTitle);
        
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Priority indicator
        JLabel lblPriority = new JLabel("● " + task.getPriorityLevel().getDisplayName());
        lblPriority.setFont(UIConstants.FONT_SMALL);
        lblPriority.setForeground(UIConstants.getColorByPriority(task.getPriorityLevel().getValue()));
        card.add(lblPriority);
        
        // Deadline
        if (task.getDueDate() != null) {
            card.add(Box.createRigidArea(new Dimension(0, 5)));
            JLabel lblDeadline = new JLabel("📅 " + UIConstants.formatDate(task.getDueDate()));
            lblDeadline.setFont(UIConstants.FONT_SMALL);
            lblDeadline.setForeground(task.isOverdue() ? UIConstants.ALERT_ERROR : UIConstants.TEXT_SECONDARY);
            card.add(lblDeadline);
        }
        
        // Click/hover listener (chuột trái = xem, chuột phải = menu)
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (SwingUtilities.isRightMouseButton(evt)) {
                    showTaskContextMenu(evt, task);
                } else if (evt.getClickCount() == 1 && !evt.isConsumed()) {
                    handleViewTaskDetail(task);
                }
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(UIConstants.lighten(UIConstants.BACKGROUND_COLOR, 0.5));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(UIConstants.CARD_BACKGROUND);
            }
        });
        
        // Gắn Drag & Drop
        if (dragHandler != null) {
            dragHandler.attachTo(card, task);
        }
        
        return card;
    }
    
    /**
     * Hiển thị context menu cho task
     */
    private void showTaskContextMenu(java.awt.event.MouseEvent evt, Task task) {
        JPopupMenu menu = new JPopupMenu();
        menu.setFont(UIConstants.FONT_NORMAL);
        
        // Menu items để chuyển status
        if (task.getStatus() != Task.Status.TODO) {
            JMenuItem itemMoveTodo = new JMenuItem("📋 Chuyển sang TODO");
            itemMoveTodo.setFont(UIConstants.FONT_NORMAL);
            itemMoveTodo.addActionListener(e -> moveTaskToStatus(task, Task.Status.TODO));
            menu.add(itemMoveTodo);
        }
        
        if (task.getStatus() != Task.Status.IN_PROGRESS) {
            JMenuItem itemMoveInProgress = new JMenuItem("⚙️ Chuyển sang IN PROGRESS");
            itemMoveInProgress.setFont(UIConstants.FONT_NORMAL);
            itemMoveInProgress.addActionListener(e -> moveTaskToStatus(task, Task.Status.IN_PROGRESS));
            menu.add(itemMoveInProgress);
        }
        
        if (task.getStatus() != Task.Status.DONE) {
            JMenuItem itemMoveDone = new JMenuItem("✅ Chuyển sang DONE");
            itemMoveDone.setFont(UIConstants.FONT_NORMAL);
            itemMoveDone.addActionListener(e -> moveTaskToStatus(task, Task.Status.DONE));
            menu.add(itemMoveDone);
        }
        
        menu.addSeparator();
        
        // Delete
        JMenuItem itemDelete = new JMenuItem("🗑️ Xóa task");
        itemDelete.setFont(UIConstants.FONT_NORMAL);
        itemDelete.setForeground(UIConstants.ALERT_ERROR);
        itemDelete.addActionListener(e -> handleDeleteTask(task));
        menu.add(itemDelete);
        
        menu.show(evt.getComponent(), evt.getX(), evt.getY());
    }
    
    /**
     * Di chuyển task sang status mới
     */
    private void moveTaskToStatus(Task task, Task.Status newStatus) {
        try {
            taskService.moveTaskToStatus(task.getTaskId(), newStatus);
            refreshAllTasks();
            
            JOptionPane.showMessageDialog(this,
                "Đã chuyển task sang " + newStatus.getDisplayName(),
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi khi chuyển task: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Xóa task
     */
    private void handleDeleteTask(Task task) {
        int result = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa task '" + task.getTitle() + "'?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (result == JOptionPane.YES_OPTION) {
            try {
                taskService.deleteTask(task.getTaskId());
                refreshAllTasks();
                
                JOptionPane.showMessageDialog(this,
                    "Đã xóa task thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Lỗi khi xóa task: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    // ==================== Event Handlers ====================
    
    private void handleAddTask() {
        DialogAddTask dialog = new DialogAddTask(this);
        dialog.setVisible(true);
        
        // Nếu lưu thành công, reload lại tasks
        if (dialog.isSavedSuccessfully()) {
            refreshAllTasks();
        }
    }
    
    private void handleShowAllTasks() {
        try {
            loadTasksToKanban();
        } catch (SQLException e) {
            showError("Không thể tải tasks: " + e.getMessage());
        }
    }
    
    private void handleShowCompleted() {
        clearKanbanColumns();
        try {
            loadTasksToColumn(Task.Status.DONE, pnlTodo);
        } catch (SQLException e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    private void handleShowOverdue() {
        clearKanbanColumns();
        try {
            var overdueTasks = taskService.getOverdueTasks();
            JScrollPane scrollPane = (JScrollPane) pnlTodo.getComponent(1);
            JPanel container = (JPanel) scrollPane.getViewport().getView();
            
            for (Task task : overdueTasks) {
                container.add(createTaskCard(task));
                container.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            container.revalidate();
            container.repaint();
        } catch (SQLException e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    private void handleSearch() {
        String keyword = txtSearch.getText();
        clearKanbanColumns();
        
        try {
            var tasks = taskService.searchTasks(keyword);
            JScrollPane scrollPane = (JScrollPane) pnlTodo.getComponent(1);
            JPanel container = (JPanel) scrollPane.getViewport().getView();
            
            for (Task task : tasks) {
                container.add(createTaskCard(task));
                container.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            container.revalidate();
            container.repaint();
        } catch (SQLException e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
        }
    }
    
    private void handleCategoryFilter() {
        // TODO: Implement category filtering
        JOptionPane.showMessageDialog(this, "Chức năng filter theo category đang được phát triển");
    }
    
    private void handleViewTaskDetail(Task task) {
        try {
            // Load task đầy đủ (kể cả subtasks) từ DB
            Task fullTask = taskService.getTaskWithSubTasks(task.getTaskId());
            if (fullTask == null) { showError("Không tìm thấy task!"); return; }
            
            DialogTaskDetail dialog = new DialogTaskDetail(this, fullTask);
            dialog.setVisible(true);
            
            // Refresh Kanban nếu user đã lưu/xóa
            if (dialog.isSaved()) {
                refreshAllTasks();
            }
        } catch (java.sql.SQLException ex) {
            showError("Lỗi tải chi tiết task: " + ex.getMessage());
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
