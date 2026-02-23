package com.mycompany.smarttodolist.view;

import com.mycompany.smarttodolist.dto.User;
import com.mycompany.smarttodolist.service.UserService;
import com.mycompany.smarttodolist.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginDialog - Dialog đăng nhập / đăng ký
 * Hiển thị trước MainFrameDemo. Nếu đóng mà không đăng nhập → thoát app.
 *
 * @author SmartToDoList Team
 */
public class LoginDialog extends JDialog {

    private final UserService userService;
    private boolean loginSuccess = false;

    // Tab panels
    private JTabbedPane tabbedPane;

    // --- Login tab ---
    private JTextField txtLoginUsername;
    private JPasswordField txtLoginPassword;
    private JButton btnLogin;
    private JLabel lblLoginError;

    // --- Register tab ---
    private JTextField txtRegUsername;
    private JPasswordField txtRegPassword;
    private JPasswordField txtRegConfirm;
    private JTextField txtRegFullName;
    private JButton btnRegister;
    private JLabel lblRegError;

    public LoginDialog(Frame parent) {
        super(parent, "Smart To-Do List — Đăng nhập", true);
        this.userService = new UserService();
        buildUI();
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int r = JOptionPane.showConfirmDialog(LoginDialog.this,
                    "Bạn muốn thoát ứng dụng?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
    }

    /**
     * @return true nếu đăng nhập thành công
     */
    public boolean isLoginSuccess() { return loginSuccess; }

    // ─────────────────────────────────────────────────────────
    //  Build UI
    // ─────────────────────────────────────────────────────────

    private void buildUI() {
        setSize(440, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        setResizable(false);

        // ── Header ──
        JPanel header = new JPanel();
        header.setBackground(UIConstants.PRIMARY_COLOR);
        header.setPreferredSize(new Dimension(440, 90));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(18, 0, 10, 0));

        JLabel logo = new JLabel("✅ Smart To-Do List");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Quản lý công việc thông minh");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(255, 255, 255, 200));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createRigidArea(new Dimension(0, 5)));
        header.add(tagline);
        add(header, BorderLayout.NORTH);

        // ── Tabs ──
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.FONT_NORMAL);
        tabbedPane.addTab("  🔑 Đăng nhập  ", buildLoginTab());
        tabbedPane.addTab("  📝 Đăng ký  ", buildRegisterTab());
        add(tabbedPane, BorderLayout.CENTER);

        // Enter key → submit
        getRootPane().setDefaultButton(btnLogin);
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0)
                getRootPane().setDefaultButton(btnLogin);
            else
                getRootPane().setDefaultButton(btnRegister);
        });
    }

    // ─────────────────────────────────────────────────────────
    //  Tab Đăng nhập
    // ─────────────────────────────────────────────────────────

    private JPanel buildLoginTab() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(30, 40, 20, 40));

        p.add(makeLabel("Tên đăng nhập"));
        p.add(Box.createRigidArea(new Dimension(0, 6)));
        txtLoginUsername = makeTextField("Nhập tên đăng nhập...");
        p.add(txtLoginUsername);

        p.add(Box.createRigidArea(new Dimension(0, 16)));
        p.add(makeLabel("Mật khẩu"));
        p.add(Box.createRigidArea(new Dimension(0, 6)));
        txtLoginPassword = makePasswordField("Nhập mật khẩu...");
        p.add(txtLoginPassword);

        p.add(Box.createRigidArea(new Dimension(0, 24)));

        btnLogin = makePrimaryButton("🔑  Đăng nhập");
        btnLogin.addActionListener(e -> doLogin());
        p.add(btnLogin);

        p.add(Box.createRigidArea(new Dimension(0, 12)));
        lblLoginError = makeErrorLabel();
        p.add(lblLoginError);

        return p;
    }

    // ─────────────────────────────────────────────────────────
    //  Tab Đăng ký
    // ─────────────────────────────────────────────────────────

    private JPanel buildRegisterTab() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 40, 20, 40));

        p.add(makeLabel("Họ và tên"));
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        txtRegFullName = makeTextField("Nhập họ tên...");
        p.add(txtRegFullName);

        p.add(Box.createRigidArea(new Dimension(0, 12)));
        p.add(makeLabel("Tên đăng nhập  (chữ, số, _)"));
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        txtRegUsername = makeTextField("Nhập tên đăng nhập...");
        p.add(txtRegUsername);

        p.add(Box.createRigidArea(new Dimension(0, 12)));
        p.add(makeLabel("Mật khẩu  (tối thiểu 6 ký tự)"));
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        txtRegPassword = makePasswordField("Nhập mật khẩu...");
        p.add(txtRegPassword);

        p.add(Box.createRigidArea(new Dimension(0, 12)));
        p.add(makeLabel("Xác nhận mật khẩu"));
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        txtRegConfirm = makePasswordField("Nhập lại mật khẩu...");
        p.add(txtRegConfirm);

        p.add(Box.createRigidArea(new Dimension(0, 20)));

        btnRegister = makePrimaryButton("📝  Tạo tài khoản");
        btnRegister.setBackground(new java.awt.Color(39, 174, 96)); // Xanh lá
        btnRegister.addActionListener(e -> doRegister());
        p.add(btnRegister);

        p.add(Box.createRigidArea(new Dimension(0, 10)));
        lblRegError = makeErrorLabel();
        p.add(lblRegError);

        return p;
    }

    // ─────────────────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────────────────

    private void doLogin() {
        lblLoginError.setText("");
        String username = txtLoginUsername.getText().trim();
        String password = new String(txtLoginPassword.getPassword());

        setButtonLoading(btnLogin, true, "🔑  Đăng nhập");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override protected User doInBackground() throws Exception {
                return userService.login(username, password);
            }
            @Override protected void done() {
                setButtonLoading(btnLogin, false, "🔑  Đăng nhập");
                try {
                    get(); // throws if error
                    loginSuccess = true;
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(lblLoginError, cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void doRegister() {
        lblRegError.setText("");
        String username    = txtRegUsername.getText().trim();
        String password    = new String(txtRegPassword.getPassword());
        String confirm     = new String(txtRegConfirm.getPassword());
        String fullName    = txtRegFullName.getText().trim();

        setButtonLoading(btnRegister, true, "📝  Tạo tài khoản");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override protected User doInBackground() throws Exception {
                return userService.register(username, password, confirm, fullName);
            }
            @Override protected void done() {
                setButtonLoading(btnRegister, false, "📝  Tạo tài khoản");
                try {
                    get();
                    loginSuccess = true;
                    JOptionPane.showMessageDialog(LoginDialog.this,
                        "✅ Tạo tài khoản thành công!\nChào mừng, " +
                        UserService.getCurrentUser().getDisplayName() + "!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(lblRegError, cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ─────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_NORMAL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(UIConstants.FONT_NORMAL);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.INPUT_HEIGHT));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Placeholder effect
        tf.setForeground(Color.GRAY);
        tf.setText(placeholder);
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText(""); tf.setForeground(UIConstants.TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder); tf.setForeground(Color.GRAY);
                }
            }
        });
        return tf;
    }

    @SuppressWarnings("unused")
    private String getTextFieldValue(JTextField tf, String placeholder) {
        String val = tf.getText();
        return val.equals(placeholder) ? "" : val;
    }

    private JPasswordField makePasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setFont(UIConstants.FONT_NORMAL);
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.INPUT_HEIGHT));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        pf.setEchoChar((char) 0);
        pf.setForeground(Color.GRAY);
        pf.setText(placeholder);
        pf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (String.valueOf(pf.getPassword()).equals(placeholder)) {
                    pf.setText(""); pf.setEchoChar('●'); pf.setForeground(UIConstants.TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (pf.getPassword().length == 0) {
                    pf.setEchoChar((char) 0);
                    pf.setText(placeholder); pf.setForeground(Color.GRAY);
                }
            }
        });
        return pf;
    }

    private JButton makePrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setBackground(UIConstants.PRIMARY_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel makeErrorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(UIConstants.FONT_SMALL);
        lbl.setForeground(UIConstants.ALERT_ERROR);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void showError(JLabel lbl, String msg) {
        lbl.setText("⚠ " + (msg != null ? msg : "Lỗi không xác định"));
    }

    private void setButtonLoading(JButton btn, boolean loading, String originalText) {
        btn.setEnabled(!loading);
        btn.setText(loading ? "⏳ Đang xử lý..." : originalText);
    }
}
