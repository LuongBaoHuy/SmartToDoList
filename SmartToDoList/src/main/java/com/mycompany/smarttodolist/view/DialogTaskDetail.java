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
 * DialogTaskDetail - Dialog xem và chỉnh sửa chi tiết Task
 * Hiển thị khi click vào task card trên Kanban board
 *
 * @author SmartToDoList Team
 */
public class DialogTaskDetail extends JDialog {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Data
    private final Task task;
    private final TaskService taskService;
    private final CategoryService categoryService;
    private final GeminiService geminiService;
    private List<Category> categories = new ArrayList<>();
    private boolean saved = false;

    // UI components
    private JTextField txtTitle;
    private JTextArea txtDescription;
    private JTextField txtDueDate;
    private JComboBox<String> cboPriority;
    private JComboBox<String> cboCategory;
    private JComboBox<String> cboStatus;
    private DefaultTableModel tableModel;
    private JTable tblSubTasks;
    private JButton btnAISuggest;
    private JButton btnSave;
    private JButton btnDelete;

    /**
     * Constructor
     * @param owner   Parent window
     * @param task    Task cần hiển thị (đã load đầy đủ, kể cả subtasks)
     */
    public DialogTaskDetail(Window owner, Task task) {
        super(owner, "Chi tiết Task", ModalityType.APPLICATION_MODAL);
        this.task = task;
        this.taskService = new TaskService();
        this.categoryService = new CategoryService();
        this.geminiService = new GeminiService();

        initComponents();
        loadCategories();
        populateFields();
        setupEventHandlers();

        pack();
        setMinimumSize(new Dimension(700, 600));
        setLocationRelativeTo(owner);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Build UI
    // ────────────────────────────────────────────────────────────────────────

    private void initComponents() {
        setLayout(new BorderLayout());

        // ── Header ─────────────────────────────────────────────────────────
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        pnlHeader.setBackground(UIConstants.PRIMARY_COLOR);
        JLabel lblHeader = new JLabel("✏️ Chi tiết & Chỉnh sửa Task");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        pnlHeader.add(lblHeader);
        add(pnlHeader, BorderLayout.NORTH);

        // ── Form ────────────────────────────────────────────────────────────
        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setBorder(new EmptyBorder(15, 20, 10, 20));

        // Title
        pnlForm.add(fieldLabel("Tiêu đề:"));
        txtTitle = createTextField();
        pnlForm.add(txtTitle);
        pnlForm.add(gap(10));

        // Description
        pnlForm.add(fieldLabel("Mô tả:"));
        txtDescription = new JTextArea(4, 50);
        txtDescription.setFont(UIConstants.FONT_NORMAL);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        pnlForm.add(scrollDesc);
        pnlForm.add(gap(10));

        // Deadline
        pnlForm.add(fieldLabel("Deadline (dd/MM/yyyy HH:mm):"));
        txtDueDate = createTextField();
        pnlForm.add(txtDueDate);
        pnlForm.add(gap(10));

        // Status + Priority in one row
        JPanel pnlRow = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel pnlStatus = new JPanel(new BorderLayout(0, 4));
        pnlStatus.add(new JLabel("Trạng thái:"), BorderLayout.NORTH);
        cboStatus = new JComboBox<>(new String[]{"Cần làm", "Đang làm", "Hoàn thành"});
        cboStatus.setFont(UIConstants.FONT_NORMAL);
        pnlStatus.add(cboStatus, BorderLayout.CENTER);
        pnlRow.add(pnlStatus);

        JPanel pnlPriority = new JPanel(new BorderLayout(0, 4));
        pnlPriority.add(new JLabel("Độ ưu tiên:"), BorderLayout.NORTH);
        cboPriority = new JComboBox<>(new String[]{"Thấp", "Trung bình", "Cao"});
        cboPriority.setFont(UIConstants.FONT_NORMAL);
        pnlPriority.add(cboPriority, BorderLayout.CENTER);
        pnlRow.add(pnlPriority);

        pnlForm.add(pnlRow);
        pnlForm.add(gap(10));

        // Category
        pnlForm.add(fieldLabel("Danh mục:"));
        cboCategory = new JComboBox<>();
        cboCategory.setFont(UIConstants.FONT_NORMAL);
        cboCategory.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.INPUT_HEIGHT));
        cboCategory.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlForm.add(cboCategory);
        pnlForm.add(gap(15));

        // SubTasks
        pnlForm.add(fieldLabel("Công việc con (Subtasks):"));
        pnlForm.add(gap(5));

        // Action buttons for subtask table
        JPanel pnlSubBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlSubBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnAISuggest = new JButton("🤖 AI Gợi ý Subtasks");
        btnAISuggest.setFont(UIConstants.FONT_BUTTON);
        btnAISuggest.setBackground(new Color(155, 89, 182));
        btnAISuggest.setForeground(Color.WHITE);
        btnAISuggest.setFocusPainted(false);

        JButton btnAddRow = new JButton("➕ Thêm");
        btnAddRow.setFont(UIConstants.FONT_BUTTON);
        btnAddRow.setBackground(new Color(52, 152, 219));
        btnAddRow.setForeground(Color.WHITE);
        btnAddRow.setFocusPainted(false);
        btnAddRow.addActionListener(e -> {
            tableModel.addRow(new Object[]{tableModel.getRowCount() + 1, "", false});
            int newRow = tableModel.getRowCount() - 1;
            tblSubTasks.editCellAt(newRow, 1);
            tblSubTasks.requestFocus();
        });

        JButton btnRemoveRow = new JButton("🗑️ Xóa");
        btnRemoveRow.setFont(UIConstants.FONT_BUTTON);
        btnRemoveRow.setBackground(new Color(231, 76, 60));
        btnRemoveRow.setForeground(Color.WHITE);
        btnRemoveRow.setFocusPainted(false);
        btnRemoveRow.addActionListener(e -> {
            int sel = tblSubTasks.getSelectedRow();
            if (sel >= 0) {
                tableModel.removeRow(sel);
                for (int i = 0; i < tableModel.getRowCount(); i++)
                    tableModel.setValueAt(i + 1, i, 0);
            }
        });

        pnlSubBtns.add(btnAISuggest);
        pnlSubBtns.add(btnAddRow);
        pnlSubBtns.add(btnRemoveRow);
        pnlForm.add(pnlSubBtns);
        pnlForm.add(gap(5));

        // SubTasks table
        String[] cols = {"STT", "Nội dung", "✔"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 2 ? Boolean.class : (c == 0 ? Integer.class : String.class); }
            @Override public boolean isCellEditable(int r, int c) { return c == 1 || c == 2; }
        };
        tblSubTasks = new JTable(tableModel);
        tblSubTasks.setFont(UIConstants.FONT_NORMAL);
        tblSubTasks.setRowHeight(28);
        tblSubTasks.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblSubTasks.getColumnModel().getColumn(1).setPreferredWidth(500);
        tblSubTasks.getColumnModel().getColumn(2).setPreferredWidth(45);

        JScrollPane scrollTable = new JScrollPane(tblSubTasks);
        scrollTable.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollTable.setPreferredSize(new Dimension(650, 140));
        scrollTable.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        pnlForm.add(scrollTable);

        JScrollPane scrollForm = new JScrollPane(pnlForm);
        scrollForm.setBorder(null);
        add(scrollForm, BorderLayout.CENTER);

        // ── Footer (buttons) ────────────────────────────────────────────────
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBorder(new EmptyBorder(8, 15, 8, 15));

        btnDelete = new JButton("🗑️ Xóa Task");
        btnDelete.setFont(UIConstants.FONT_BUTTON);
        btnDelete.setBackground(UIConstants.ALERT_ERROR);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);

        btnSave = new JButton("💾 Lưu thay đổi");
        btnSave.setFont(UIConstants.FONT_BUTTON);
        btnSave.setBackground(UIConstants.ALERT_SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        JButton btnClose = new JButton("✖ Đóng");
        btnClose.setFont(UIConstants.FONT_BUTTON);
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> dispose());

        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlRight.add(btnClose);
        pnlRight.add(btnSave);

        pnlFooter.add(btnDelete, BorderLayout.WEST);
        pnlFooter.add(pnlRight, BorderLayout.EAST);

        add(pnlFooter, BorderLayout.SOUTH);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Data population
    // ────────────────────────────────────────────────────────────────────────

    private void loadCategories() {
        try {
            categories = categoryService.getAllCategories();
            cboCategory.removeAllItems();
            cboCategory.addItem("(Không có)");
            for (Category c : categories) cboCategory.addItem(c.getName());
        } catch (SQLException e) {
            showError("Không thể tải danh mục: " + e.getMessage());
        }
    }

    private void populateFields() {
        // Title & description
        txtTitle.setText(task.getTitle() != null ? task.getTitle() : "");
        txtDescription.setText(task.getDescription() != null ? task.getDescription() : "");

        // Deadline
        if (task.getDueDate() != null) {
            txtDueDate.setText(task.getDueDate().format(DT_FMT));
        }

        // Status
        if (task.getStatus() != null) {
            switch (task.getStatus()) {
                case TODO         -> cboStatus.setSelectedIndex(0);
                case IN_PROGRESS  -> cboStatus.setSelectedIndex(1);
                case DONE         -> cboStatus.setSelectedIndex(2);
            }
        }

        // Priority
        if (task.getPriorityLevel() != null) {
            switch (task.getPriorityLevel()) {
                case LOW    -> cboPriority.setSelectedIndex(0);
                case MEDIUM -> cboPriority.setSelectedIndex(1);
                case HIGH   -> cboPriority.setSelectedIndex(2);
            }
        }

        // Category
        if (task.getCategoryId() != null && !categories.isEmpty()) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getCategoryId() == task.getCategoryId()) {
                    cboCategory.setSelectedIndex(i + 1); // +1 because "(Không có)" is index 0
                    break;
                }
            }
        }

        // SubTasks
        if (task.getSubTasks() != null) {
            for (int i = 0; i < task.getSubTasks().size(); i++) {
                SubTask st = task.getSubTasks().get(i);
                tableModel.addRow(new Object[]{i + 1, st.getContent(), st.isCompleted()});
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Event handlers
    // ────────────────────────────────────────────────────────────────────────

    private void setupEventHandlers() {
        btnAISuggest.addActionListener(e -> handleAISuggest());
        btnSave.addActionListener(e -> handleSave());
        btnDelete.addActionListener(e -> handleDelete());
    }

    private void handleAISuggest() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            showError("Vui lòng nhập tiêu đề task trước khi dùng AI gợi ý!");
            return;
        }
        btnAISuggest.setEnabled(false);
        btnAISuggest.setText("⏳ Đang hỏi AI...");

        SwingWorker<List<SubTask>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<SubTask> doInBackground() throws Exception {
                return geminiService.generateSubTasks(title, txtDescription.getText().trim());
            }
            @Override
            protected void done() {
                try {
                    List<SubTask> suggestions = get();
                    if (suggestions != null && !suggestions.isEmpty()) {
                        tableModel.setRowCount(0);
                        for (int i = 0; i < suggestions.size(); i++) {
                            tableModel.addRow(new Object[]{i + 1, suggestions.get(i).getContent(), false});
                        }
                    } else {
                        showError("AI không gợi ý được subtasks. Vui lòng thử lại.");
                    }
                } catch (Exception ex) {
                    showError("Lỗi AI:\n" + ex.getMessage());
                } finally {
                    btnAISuggest.setEnabled(true);
                    btnAISuggest.setText("🤖 AI Gợi ý Subtasks");
                }
            }
        };
        worker.execute();
    }

    private void handleSave() {
        // Stop any in-progress cell edit
        if (tblSubTasks.isEditing()) tblSubTasks.getCellEditor().stopCellEditing();

        String title = txtTitle.getText().trim();
        if (title.isEmpty()) { showError("Tiêu đề không được để trống!"); return; }

        // Parse deadline
        LocalDateTime dueDate = null;
        String dueDateText = txtDueDate.getText().trim();
        if (!dueDateText.isEmpty()) {
            try {
                dueDate = LocalDateTime.parse(dueDateText, DT_FMT);
            } catch (DateTimeParseException ex) {
                showError("Định dạng deadline không hợp lệ!\nVui lòng nhập theo dạng: dd/MM/yyyy HH:mm");
                return;
            }
        }

        // Update task fields
        task.setTitle(title);
        task.setDescription(txtDescription.getText().trim());
        task.setDueDate(dueDate);

        // Status
        task.setStatus(switch (cboStatus.getSelectedIndex()) {
            case 1  -> Task.Status.IN_PROGRESS;
            case 2  -> Task.Status.DONE;
            default -> Task.Status.TODO;
        });

        // Priority
        task.setPriorityLevel(switch (cboPriority.getSelectedIndex()) {
            case 0  -> Task.Priority.LOW;
            case 2  -> Task.Priority.HIGH;
            default -> Task.Priority.MEDIUM;
        });

        // Category
        int catIdx = cboCategory.getSelectedIndex();
        if (catIdx > 0 && catIdx - 1 < categories.size()) {
            task.setCategoryId(categories.get(catIdx - 1).getCategoryId());
        } else {
            task.setCategoryId(null);
        }

        // Build subtasks list
        List<SubTask> subTasks = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String content = (String) tableModel.getValueAt(i, 1);
            boolean done   = (Boolean) tableModel.getValueAt(i, 2);
            if (content != null && !content.trim().isEmpty()) {
                SubTask st = new SubTask();
                st.setTaskId(task.getTaskId());
                st.setContent(content.trim());
                st.setCompleted(done);
                subTasks.add(st);
            }
        }
        task.setSubTasks(subTasks);

        // Persist
        btnSave.setEnabled(false);
        btnSave.setText("⏳ Đang lưu...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return taskService.updateTask(task);
            }
            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        saved = true;
                        JOptionPane.showMessageDialog(DialogTaskDetail.this,
                            "✅ Đã lưu thay đổi thành công!", "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        showError("Không thể lưu task. Vui lòng thử lại.");
                    }
                } catch (Exception ex) {
                    showError("Lỗi: " + ex.getMessage());
                } finally {
                    btnSave.setEnabled(true);
                    btnSave.setText("💾 Lưu thay đổi");
                }
            }
        };
        worker.execute();
    }

    private void handleDelete() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa task \"" + task.getTitle() + "\" không?\nThao tác này không thể hoàn tác.",
            "Xóa Task", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            taskService.deleteTask(task.getTaskId());
            saved = true; // trigger refresh on parent
            dispose();
        } catch (SQLException ex) {
            showError("Không thể xóa task: " + ex.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ────────────────────────────────────────────────────────────────────────

    /** Returns true if user saved or deleted (caller should refresh Kanban) */
    public boolean isSaved() { return saved; }

    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(UIConstants.FONT_NORMAL);
        txt.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.INPUT_HEIGHT));
        return txt;
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_NORMAL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private Component gap(int height) {
        return Box.createRigidArea(new Dimension(0, height));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
