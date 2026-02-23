package com.mycompany.smarttodolist.view;

import com.mycompany.smarttodolist.dto.Task;
import com.mycompany.smarttodolist.service.TaskService;
import com.mycompany.smarttodolist.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.sql.SQLException;

/**
 * KanbanDragHandler - Xử lý Drag & Drop giữa các cột Kanban
 * 
 * Dùng GlassPane để hiển thị ghost image khi kéo.
 * Khi thả, xác định cột đích và cập nhật status task.
 * 
 * @author SmartToDoList Team
 */
public class KanbanDragHandler {

    // Reference đến frame và các cột
    private final JFrame frame;
    private final JPanel pnlTodo;
    private final JPanel pnlInProgress;
    private final JPanel pnlDone;
    private final TaskService taskService;
    private final Runnable onDropCallback; // Gọi để reload board

    // GlassPane để vẽ ghost
    private final DragGlassPane glassPane;

    // Trạng thái drag
    private Task draggingTask;
    @SuppressWarnings("unused")
    private JPanel draggingCard;
    private Point dragOffset;

    public KanbanDragHandler(JFrame frame,
                              JPanel pnlTodo,
                              JPanel pnlInProgress,
                              JPanel pnlDone,
                              TaskService taskService,
                              Runnable onDropCallback) {
        this.frame = frame;
        this.pnlTodo = pnlTodo;
        this.pnlInProgress = pnlInProgress;
        this.pnlDone = pnlDone;
        this.taskService = taskService;
        this.onDropCallback = onDropCallback;

        this.glassPane = new DragGlassPane();
        frame.setGlassPane(glassPane);
    }

    /**
     * Gắn drag listener vào một task card
     */
    public void attachTo(JPanel card, Task task) {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    startDrag(card, task, e);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingTask != null) {
                    updateDrag(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (draggingTask != null) {
                    endDrag(e);
                }
            }
        };

        card.addMouseListener(adapter);
        card.addMouseMotionListener(adapter);
    }

    // ===================== Drag lifecycle =====================

    private void startDrag(JPanel card, Task task, MouseEvent e) {
        draggingTask = task;
        draggingCard = card;

        // Tạo ghost image từ card
        BufferedImage ghost = createGhostImage(card);
        glassPane.setGhostImage(ghost);
        glassPane.setSize(card.getWidth(), card.getHeight());

        // Tính offset
        Point cardOnScreen = card.getLocationOnScreen();
        Point frameOnScreen = frame.getLocationOnScreen();
        dragOffset = new Point(
            e.getXOnScreen() - cardOnScreen.x,
            e.getYOnScreen() - cardOnScreen.y
        );

        // Hiển thị ghost ở vị trí ban đầu
        Point ghostInFrame = new Point(
            cardOnScreen.x - frameOnScreen.x - dragOffset.x + e.getX(),
            cardOnScreen.y - frameOnScreen.y - dragOffset.y + e.getY()
        );
        glassPane.setGhostLocation(ghostInFrame);
        glassPane.setVisible(true);
        glassPane.repaint();

        // Highlight cột TARGET tiềm năng
        highlightDropTargets(task.getStatus());
    }

    private void updateDrag(MouseEvent e) {
        // Chuyển tọa độ sang frame
        Point screenPt = e.getLocationOnScreen();
        Point framePt = frame.getLocationOnScreen();

        Point ghostPt = new Point(
            screenPt.x - framePt.x - dragOffset.x,
            screenPt.y - framePt.y - dragOffset.y
        );
        glassPane.setGhostLocation(ghostPt);

        // Highlight cột đang hover
        JPanel hoverCol = getColumnAtScreenPoint(screenPt);
        glassPane.setHoverColumn(hoverCol != null);
        glassPane.repaint();
    }

    private void endDrag(MouseEvent e) {
        glassPane.setVisible(false);
        clearColumnHighlights();

        Point screenPt = e.getLocationOnScreen();
        JPanel targetColumn = getColumnAtScreenPoint(screenPt);

        if (targetColumn != null) {
            Task.Status newStatus = getStatusForColumn(targetColumn);
            if (newStatus != draggingTask.getStatus()) {
                try {
                    taskService.moveTaskToStatus(draggingTask.getTaskId(), newStatus);
                    showDropFeedback(newStatus);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame,
                        "Lỗi khi chuyển task: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
                onDropCallback.run(); // Reload board
            }
        }

        draggingTask = null;
        draggingCard = null;
    }

    // ===================== Helpers =====================

    private BufferedImage createGhostImage(JComponent comp) {
        BufferedImage img = new BufferedImage(
            comp.getWidth(), comp.getHeight(), BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = img.createGraphics();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
        comp.paint(g2);
        g2.dispose();
        return img;
    }

    private JPanel getColumnAtScreenPoint(Point screenPt) {
        for (JPanel col : new JPanel[]{pnlTodo, pnlInProgress, pnlDone}) {
            Point colScreen = col.getLocationOnScreen();
            Rectangle bounds = new Rectangle(colScreen.x, colScreen.y,
                                             col.getWidth(), col.getHeight());
            if (bounds.contains(screenPt)) {
                return col;
            }
        }
        return null;
    }

    private Task.Status getStatusForColumn(JPanel column) {
        if (column == pnlTodo)       return Task.Status.TODO;
        if (column == pnlInProgress) return Task.Status.IN_PROGRESS;
        if (column == pnlDone)       return Task.Status.DONE;
        return Task.Status.TODO;
    }

    private void highlightDropTargets(Task.Status currentStatus) {
        for (JPanel col : new JPanel[]{pnlTodo, pnlInProgress, pnlDone}) {
            Task.Status colStatus = getStatusForColumn(col);
            if (colStatus != currentStatus) {
                col.setBorder(BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR, 2));
            }
        }
    }

    private void clearColumnHighlights() {
        for (JPanel col : new JPanel[]{pnlTodo, pnlInProgress, pnlDone}) {
            col.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1));
        }
    }

    private void showDropFeedback(Task.Status newStatus) {
        // Hiện toast nhỏ không blocking
        JWindow toast = new JWindow(frame);
        JLabel lbl = new JLabel(" ✅ Đã chuyển sang " + newStatus.getDisplayName() + " ");
        lbl.setFont(UIConstants.FONT_NORMAL);
        lbl.setForeground(Color.WHITE);
        lbl.setBackground(UIConstants.ALERT_SUCCESS);
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(8, 16, 8, 16));
        toast.add(lbl);
        toast.pack();

        // Đặt ở góc dưới bên phải
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        toast.setLocation(screen.width - toast.getWidth() - 20,
                          screen.height - toast.getHeight() - 60);
        toast.setVisible(true);

        // Tự đóng sau 2 giây
        Timer timer = new Timer(2000, ev -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    // ===================== GlassPane inner class =====================

    private static class DragGlassPane extends JPanel {
        private BufferedImage ghostImage;
        private Point ghostLocation = new Point(0, 0);
        private boolean hovering = false;

        public DragGlassPane() {
            setOpaque(false);
            setLayout(null);
            // Forward mouse events qua GlassPane
            addMouseListener(new MouseAdapter() {});
        }

        public void setGhostImage(BufferedImage img) { this.ghostImage = img; }
        public void setGhostLocation(Point p)        { this.ghostLocation = p; }
        public void setHoverColumn(boolean h)         { this.hovering = h; }

        @Override
        protected void paintComponent(Graphics g) {
            if (ghostImage == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Vẽ drop-shadow nhẹ
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillRoundRect(ghostLocation.x + 4, ghostLocation.y + 4,
                             ghostImage.getWidth(), ghostImage.getHeight(), 10, 10);

            // Vẽ ghost image
            float alpha = hovering ? 0.9f : 0.7f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.drawImage(ghostImage, ghostLocation.x, ghostLocation.y, null);
            g2.dispose();
        }
    }
}
