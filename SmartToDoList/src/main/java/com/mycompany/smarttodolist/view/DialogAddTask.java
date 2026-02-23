package com.mycompany.smarttodolist.view;

import com.mycompany.smarttodolist.dto.Category;
import com.mycompany.smarttodolist.dto.SubTask;
import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.CategoryService;
import com.mycompany.smarttodolist.service.GeminiService;
import com.mycompany.smarttodolist.service.TaskService;
import com.mycompany.smarttodolist.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * DialogAddTask - Dialog để thêm task mới với AI suggestion
 * 
 * @author SmartToDoList Team
 */
public class DialogAddTask extends JDialog {
    
    // Services
    private final TaskService taskService;
    private final CategoryService categoryService;
    private final GeminiService geminiService;
    
    // Result
    private boolean savedSuccessfully = false;
    
    // UI Components
    private JTextField txtTitle;
    private JTextArea txtDescription;
    private JTextField txtDueDate;
    private JComboBox<String> cboPriority;
    private JComboBox<String> cboCategory;
    private JButton btnAISuggest;
    private JTable tblSubTasks;
    private DefaultTableModel tableModel;
    private JButton btnSave;
    private JButton btnCancel;
    
    // Data
    private List<Category> categories;
    private List<SubTask> subTasks;
    
    /**
     * Constructor
     */
    public DialogAddTask(Frame parent) {
        super(parent, "Thêm Task Mới", true);
        
        this.taskService = new TaskService();
        this.categoryService = new CategoryService();
        this.geminiService = new GeminiService();
        this.subTasks = new ArrayList<>();
        
        initComponents();
        loadCategories();
        setupEventHandlers();
    }
    
    /**
     * Khởi tạo components
     */
    private void initComponents() {
        setSize(700, 650);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        
        // Main panel
        JPanel pnlMain = new JPanel();
        pnlMain.setLayout(new BoxLayout(pnlMain, BoxLayout.Y_AXIS));
        pnlMain.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Title
        pnlMain.add(createFieldPanel("Tiêu đề:", txtTitle = createTextField()));
        pnlMain.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Description
        JLabel lblDesc = new JLabel("Mô tả:");
        lblDesc.setFont(UIConstants.FONT_NORMAL);
        pnlMain.add(lblDesc);
        pnlMain.add(Box.createRigidArea(new Dimension(0, 5)));
        
        txtDescription = new JTextArea(4, 40);
        txtDescription.setFont(UIConstants.FONT_NORMAL);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        pnlMain.add(scrollDesc);
        pnlMain.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Due Date
        JPanel pnlDate = createFieldPanel("Deadline (dd/MM/yyyy HH:mm):", txtDueDate = createTextField());
        pnlMain.add(pnlDate);
        pnlMain.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Priority
        cboPriority = new JComboBox<>(new String[]{"Thấp", "Trung bình", "Cao"});
        cboPriority.setSelectedIndex(1); // Default: Medium
        cboPriority.setFont(UIConstants.FONT_NORMAL);
        pnlMain.add(createFieldPanel("Độ ưu tiên:", cboPriority));
        pnlMain.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Category
        cboCategory = new JComboBox<>();
        cboCategory.setFont(UIConstants.FONT_NORMAL);
        pnlMain.add(createFieldPanel("Danh mục:", cboCategory));
        pnlMain.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // AI Suggest Button + Manual buttons
        JPanel pnlSubTaskButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlSubTaskButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnAISuggest = new JButton("🤖 AI Gợi ý Subtasks");
        btnAISuggest.setFont(UIConstants.FONT_BUTTON);
        btnAISuggest.setBackground(new Color(155, 89, 182)); // Purple
        btnAISuggest.setForeground(Color.WHITE);
        btnAISuggest.setFocusPainted(false);
        
        JButton btnAddRow = new JButton("➕ Thêm dòng");
        btnAddRow.setFont(UIConstants.FONT_BUTTON);
        btnAddRow.setBackground(new Color(52, 152, 219));
        btnAddRow.setForeground(Color.WHITE);
        btnAddRow.setFocusPainted(false);
        btnAddRow.addActionListener(e -> {
            int stt = tableModel.getRowCount() + 1;
            tableModel.addRow(new Object[]{stt, "", false});
            tblSubTasks.editCellAt(tableModel.getRowCount() - 1, 1);
            tblSubTasks.requestFocus();
        });
        
        JButton btnRemoveRow = new JButton("🗑️ Xóa dòng");
        btnRemoveRow.setFont(UIConstants.FONT_BUTTON);
        btnRemoveRow.setBackground(new Color(231, 76, 60));
        btnRemoveRow.setForeground(Color.WHITE);
        btnRemoveRow.setFocusPainted(false);
        btnRemoveRow.addActionListener(e -> {
            int selected = tblSubTasks.getSelectedRow();
            if (selected >= 0) {
                tableModel.removeRow(selected);
                // Cập nhật lại STT
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    tableModel.setValueAt(i + 1, i, 0);
                }
            }
        });
        
        pnlSubTaskButtons.add(btnAISuggest);
        pnlSubTaskButtons.add(btnAddRow);
        pnlSubTaskButtons.add(btnRemoveRow);
        pnlMain.add(pnlSubTaskButtons);
        pnlMain.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // SubTasks Table
        JLabel lblSubTasks = new JLabel("Danh sách công việc con:");
        lblSubTasks.setFont(UIConstants.FONT_NORMAL);
        pnlMain.add(lblSubTasks);
        pnlMain.add(Box.createRigidArea(new Dimension(0, 5)));
        
        String[] columns = {"STT", "Nội dung", "Hoàn thành"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Boolean.class : String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1 || column == 2; // Chỉ edit content và checkbox
            }
        };
        
        tblSubTasks = new JTable(tableModel);
        tblSubTasks.setFont(UIConstants.FONT_NORMAL);
        tblSubTasks.setRowHeight(30);
        tblSubTasks.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblSubTasks.getColumnModel().getColumn(1).setPreferredWidth(450);
        tblSubTasks.getColumnModel().getColumn(2).setPreferredWidth(100);
        
        JScrollPane scrollTable = new JScrollPane(tblSubTasks);
        scrollTable.setPreferredSize(new Dimension(650, 150));
        scrollTable.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        pnlMain.add(scrollTable);
        
        add(pnlMain, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        btnSave = new JButton("💾 Lưu");
        btnSave.setFont(UIConstants.FONT_BUTTON);
        btnSave.setBackground(UIConstants.ALERT_SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        
        btnCancel = new JButton("❌ Hủy");
        btnCancel.setFont(UIConstants.FONT_BUTTON);
        btnCancel.setBackground(UIConstants.ALERT_ERROR);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        
        pnlButtons.add(btnSave);
        pnlButtons.add(btnCancel);
        
        add(pnlButtons, BorderLayout.SOUTH);
    }
    
    /**
     * Tạo text field
     */
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(UIConstants.FONT_NORMAL);
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.INPUT_HEIGHT));
        return txt;
    }
    
    /**
     * Tạo panel cho field
     */
    private JPanel createFieldPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.FONT_NORMAL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(component);
        
        return panel;
    }
    
    /**
     * Load categories từ database
     */
    private void loadCategories() {
        try {
            categories = categoryService.getAllCategories();
            cboCategory.removeAllItems();
            
            for (Category cat : categories) {
                cboCategory.addItem(cat.getName());
            }
            
        } catch (SQLException e) {
            showError("Không thể tải danh mục: " + e.getMessage());
        }
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        btnAISuggest.addActionListener(e -> handleAISuggest());
        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> handleCancel());
    }
    
    /**
     * Xử lý AI suggest
     */
    private void handleAISuggest() {
        String title = txtTitle.getText().trim();
        String description = txtDescription.getText().trim();
        
        if (title.isEmpty()) {
            showWarning("Vui lòng nhập tiêu đề task trước!");
            return;
        }
        
        // Hiển thị loading
        btnAISuggest.setEnabled(false);
        btnAISuggest.setText("⏳ Đang xử lý...");
        
        // Chạy trong background thread
        SwingWorker<List<SubTask>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<SubTask> doInBackground() throws Exception {
                return geminiService.generateSubTasks(title, description.isEmpty() ? null : description);
            }
            
            @Override
            protected void done() {
                try {
                    List<SubTask> generatedSubTasks = get();
                    
                    // Clear table
                    tableModel.setRowCount(0);
                    subTasks.clear();
                    
                    // Add to table
                    int stt = 1;
                    for (SubTask subTask : generatedSubTasks) {
                        subTasks.add(subTask);
                        tableModel.addRow(new Object[]{
                            stt++,
                            subTask.getContent(),
                            false
                        });
                    }
                    
                    showSuccess("AI đã tạo " + generatedSubTasks.size() + " subtasks!");
                    
                } catch (Exception e) {
                    // Lấy root cause message
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String msg = cause.getMessage();
                    
                    // Hiện dialog với 2 lựa chọn
                    JOptionPane.showOptionDialog(
                        DialogAddTask.this,
                        "⚠️ AI không khả dụng:\n" + msg + "\n\nBạn vẫn có thể tự nhập subtasks hoặc lưu task không có subtasks.",
                        "AI không khả dụng",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        new String[]{"OK, tự nhập subtasks"},
                        "OK, tự nhập subtasks"
                    );
                } finally {
                    btnAISuggest.setEnabled(true);
                    btnAISuggest.setText("🤖 AI Gợi ý Subtasks");
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Xử lý save
     */
    private void handleSave() {
        try {
            // Validate
            String title = txtTitle.getText().trim();
            if (title.isEmpty()) {
                showWarning("Vui lòng nhập tiêu đề!");
                txtTitle.requestFocus();
                return;
            }
            
            // Create Task object
            Task task = new Task();
            task.setTitle(title);
            task.setDescription(txtDescription.getText().trim());
            
            // Parse due date
            String dueDateStr = txtDueDate.getText().trim();
            if (!dueDateStr.isEmpty()) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    LocalDateTime dueDate = LocalDateTime.parse(dueDateStr, formatter);
                    task.setDueDate(dueDate);
                } catch (DateTimeParseException e) {
                    showWarning("Định dạng deadline không đúng! Vui lòng nhập: dd/MM/yyyy HH:mm");
                    txtDueDate.requestFocus();
                    return;
                }
            }
            
            // Priority
            int priorityIndex = cboPriority.getSelectedIndex();
            task.setPriorityLevel(Task.Priority.fromValue(priorityIndex + 1));
            
            // Category
            if (cboCategory.getSelectedIndex() >= 0 && !categories.isEmpty()) {
                Category selectedCategory = categories.get(cboCategory.getSelectedIndex());
                task.setCategoryId(selectedCategory.getCategoryId());
            }
            
            // SubTasks from table
            List<SubTask> taskSubTasks = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String content = (String) tableModel.getValueAt(i, 1);
                boolean completed = (Boolean) tableModel.getValueAt(i, 2);
                
                if (content != null && !content.trim().isEmpty()) {
                    SubTask subTask = new SubTask(content.trim());
                    subTask.setCompleted(completed);
                    taskSubTasks.add(subTask);
                }
            }
            task.setSubTasks(taskSubTasks);
            
            // Save to database
            int taskId = taskService.addTask(task);
            
            showSuccess("Task đã được lưu thành công! (ID: " + taskId + ")");
            savedSuccessfully = true;
            dispose();
            
        } catch (TaskService.ValidationException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi khi lưu task: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Xử lý cancel
     */
    private void handleCancel() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn hủy? Dữ liệu chưa lưu sẽ bị mất.",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            savedSuccessfully = false;
            dispose();
        }
    }
    
    /**
     * Kiểm tra đã lưu thành công chưa
     */
    public boolean isSavedSuccessfully() {
        return savedSuccessfully;
    }
    
    // ==================== Helper Methods ====================
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
