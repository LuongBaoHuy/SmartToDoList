*Mục đích: Kế hoạch tác chiến từng bước một (Step-by-step).*

```markdown
# Lộ trình Triển khai Dự án (Implementation Roadmap)

## Giai đoạn 1: Cơ sở hạ tầng & Database (Backend First)
- [ ] **Task 1.1:** Khởi tạo Maven Project, thêm dependencies vào `pom.xml` (Gson, SQL Driver, OkHttp, FlatLaf).
- [ ] **Task 1.2:** Chạy script SQL tạo bảng trong SQL Server.
- [ ] **Task 1.3:** Tạo class `DatabaseHelper` (Singleton Pattern) để quản lý kết nối.
- [ ] **Task 1.4:** Viết Unit Test nhỏ (hàm main) check kết nối thành công.

## Giai đoạn 2: Lớp Dữ liệu & Nghiệp vụ (Core Logic)
- [ ] **Task 2.1:** Tạo các DTO (Data Transfer Object): `Task.java`, `Category.java`.
- [ ] **Task 2.2:** Implement `TaskDAO`: Viết các hàm `add()`, `update()`, `delete()`, `getAll()`.
- [ ] **Task 2.3:** Implement `GeminiService`:
    -   Tạo Prompt Template: *"Hãy chia nhỏ công việc '{task_name}' thành các bước JSON..."*
    -   Xử lý API Call và Parse JSON trả về thành `List<SubTask>`.

## Giai đoạn 3: Giao diện cơ bản (NetBeans Implementation)
- [ ] **Task 3.1:** Thiết kế `MainFrame`: Sidebar bên trái, Panel chính dùng `CardLayout`.
- [ ] **Task 3.2:** Thiết kế `DialogAddTask`: Form nhập liệu (Tiêu đề, Deadline, Chọn màu).
- [ ] **Task 3.3:** Tạo Custom Component `TaskCard`: Một JPanel nhỏ đại diện cho 1 task để hiển thị trên Kanban.

## Giai đoạn 4: Tích hợp (Wiring UI & Logic) - VS Code
- [ ] **Task 4.1:** Bind dữ liệu: Load danh sách Task từ DAO lên JList/JPanel.
- [ ] **Task 4.2:** Xử lý nút "Lưu": Gọi `TaskService` để validate và lưu xuống DB.
- [ ] **Task 4.3:** Xử lý nút "AI Suggest": Gọi `GeminiService` (trong `SwingWorker`), hiện loading, sau đó điền kết quả vào bảng SubTask.

## Giai đoạn 5: Nâng cao (Kanban & Optimization)
- [ ] **Task 5.1:** Logic Drag & Drop: Cập nhật trường `Status` trong DB khi thả Task sang cột khác.
- [ ] **Task 5.2:** Thêm `TrayIcon`: Thông báo đẩy khi ứng dụng chạy nền.