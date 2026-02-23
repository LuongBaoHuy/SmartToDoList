# Hướng dẫn Tạo Giao diện trong NetBeans GUI Builder

## Bước 1: Mở NetBeans và Project

1. Mở **NetBeans IDE**
2. File → Open Project → Chọn folder `SmartToDoList`
3. Đợi Maven load dependencies

---

## Bước 2: Tạo Package `view`

1. Click chuột phải vào `src/main/java/com.mycompany.smarttodolist`
2. New → Java Package
3. Nhập tên: `view`
4. Click **Finish**

---

## Bước 3: Tạo MainFrame (Màn hình chính)

### 3.1. Tạo JFrame Form

1. Click chuột phải vào package `view`
2. New → JFrame Form...
3. Điền thông tin:
   - **Class Name:** `MainFrame`
   - **Package:** `com.mycompany.smarttodolist.view`
4. Click **Finish**

### 3.2. Thiết kế Layout

NetBeans sẽ mở GUI Builder. Thiết kế như sau:

**Cấu trúc:**
```
MainFrame (BorderLayout)
├── Panel Sidebar (LEFT) - width: 250px
│   ├── Label: "Smart To-Do List"
│   ├── Button: "📋 Tất cả Task"
│   ├── Button: "✅ Đã hoàn thành"
│   ├── Button: "⚠️ Quá hạn"
│   └── Button: "➕ Thêm Task"
│
├── Panel Header (NORTH) - height: 60px
│   ├── TextField: Search
│   └── ComboBox: Filter by Category
│
└── Panel Main (CENTER)
    └── Panel Kanban (CardLayout)
        ├── Panel TODO
        ├── Panel IN_PROGRESS  
        └── Panel DONE
```

**Các bước kéo thả:**

1. **Chọn Layout cho MainFrame:**
   - Click vào MainFrame (ở Navigator)
   - Properties → Layout → Chọn `BorderLayout`

2. **Tạo Sidebar (LEFT):**
   - Kéo `JPanel` vào vùng LEFT
   - Đặt tên biến: `pnlSidebar`
   - Set width: 250
   - Set background: #2c3e50 (màu đen xám)
   - Chọn layout: `FlowLayout` hoặc thủ công kéo components

3. **Thêm các buttons vào Sidebar:**
   - Kéo 4 `JButton` vào `pnlSidebar`
   - Đặt tên:
     - `btnAllTasks` - Text: "📋 Tất cả Task"
     - `btnCompleted` - Text: "✅ Đã hoàn thành"
     - `btnOverdue` - Text: "⚠️ Quá hạn"
     - `btnAddTask` - Text: "➕ Thêm Task"

4. **Tạo Header (NORTH):**
   - Kéo `JPanel` vào vùng NORTH
   - Đặt tên: `pnlHeader`
   - Set height: 60
   - Kéo `JTextField` (tìm kiếm) - Đặt tên: `txtSearch`
   - Kéo `JComboBox` (filter) - Đặt tên: `cboCategory`

5. **Tạo Main Panel (CENTER):**
   - Kéo `JPanel` vào vùng CENTER
   - Đặt tên: `pnlMain`
   - Layout: `CardLayout` (quan trọng!)
   - Đây sẽ chứa Kanban board

6. **Set Properties cho MainFrame:**
   - Title: "Smart To-Do List"
   - Default Close Operation: `EXIT_ON_CLOSE`
   - Size: 1200 x 700

### 3.3. Tạo Event Handlers (sẽ code logic sau)

Chỉ cần tạo sự kiện (chưa viết logic):
- Double click vào `btnAddTask` → Tạo `btnAddTaskActionPerformed`
- Double click vào `txtSearch` → Tạo `txtSearchKeyReleased`
- Tương tự cho các button khác

**Lưu ý:** KHÔNG sửa code trong method `initComponents()` (Guarded Block)

---

## Bước 4: Tạo DialogAddTask (Form thêm Task)

### 4.1. Tạo JDialog Form

1. Click chuột phải vào package `view`
2. New → JDialog Form...
3. Điền:
   - **Class Name:** `DialogAddTask`
   - **Package:** `com.mycompany.smarttodolist.view`
4. Click **Finish**

### 4.2. Thiết kế Form

**Cấu trúc:**
```
DialogAddTask (GroupLayout hoặc GridBagLayout)
├── Label: "Tiêu đề:"
├── TextField: txtTitle
├── Label: "Mô tả:"
├── TextArea: txtDescription (trong ScrollPane)
├── Label: "Deadline:"
├── DateChooser hoặc TextField: txtDueDate
├── Label: "Độ ưu tiên:"
├── ComboBox: cboPriority (Low, Medium, High)
├── Label: "Danh mục:"
├── ComboBox: cboCategory
├── Button: "🤖 AI Gợi ý" (btnAISuggest)
├── Table: tblSubTasks (hiển thị subtasks)
└── Panel Buttons:
    ├── Button: "💾 Lưu" (btnSave)
    └── Button: "❌ Hủy" (btnCancel)
```

**Properties:**
- Dialog Title: "Thêm Task Mới"
- Modal: `true`
- Size: 600 x 500

---

## Bước 5: Apply FlatLaf Theme

Để giao diện hiện đại hơn, thêm code vào `main()` của `SmartToDoList.java`:

**Mở file:** `SmartToDoList.java`

**Thay thế method `main()`:**

```java
public static void main(String[] args) {
    // Set FlatLaf Look and Feel
    try {
        FlatLightLaf.setup(); // Hoặc FlatDarkLaf.setup()
    } catch (Exception e) {
        System.err.println("Failed to initialize FlatLaf");
        e.printStackTrace();
    }
    
    // Run application
    java.awt.EventQueue.invokeLater(() -> {
        new MainFrame().setVisible(true);
    });
}
```

**Thêm import:**
```java
import com.formdev.flatlaf.FlatLightLaf;
// import com.formdev.flatlaf.FlatDarkLaf; // Nếu muốn dark theme
```

---

## Tiếp theo: Quay lại VS Code

Sau khi tạo xong GUI trong NetBeans:
1. **Không chỉnh sửa** method `initComponents()` 
2. Quay lại VS Code
3. Tôi sẽ viết code logic trong các method event handler
4. Tích hợp DAO, Service vào GUI

---

## Lưu ý quan trọng ⚠️

- ✅ **LUÔN dùng NetBeans GUI Builder** để chỉnh sửa layout
- ❌ **KHÔNG bao giờ** sửa thủ công code trong khối:
  ```java
  // <editor-fold defaultstate="collapsed" desc="Generated Code">
  private void initComponents() {
      // ... VÙNG CẤM - KHÔNG SỬA
  }
  // </editor-fold>
  ```
- ✅ Logic xử lý sự kiện viết **BÊN NGOÀI** `initComponents()`

---

Bạn đã sẵn sàng tạo GUI trong NetBeans chưa? Khi xong hãy báo tôi, tôi sẽ viết logic tích hợp! 🚀
