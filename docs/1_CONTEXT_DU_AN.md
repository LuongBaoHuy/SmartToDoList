# Bối cảnh Dự án & Kiến trúc Hệ thống: Smart To-Do List

## 1. Tổng quan
Đây là ứng dụng Desktop quản lý công việc thông minh, kết hợp giữa quản lý tác vụ truyền thống (CRUD) và Trí tuệ nhân tạo (Generative AI).
- **Mục tiêu:** Giúp sinh viên/người đi làm quản lý thời gian, chia nhỏ công việc phức tạp bằng AI.
- **Người dùng mục tiêu:** Cá nhân muốn tối ưu hiệu suất (Productivity).

## 2. Quy trình Phát triển Lai (Hybrid Workflow) - QUAN TRỌNG
Dự án áp dụng quy trình phát triển đặc thù để tận dụng ưu điểm của cả NetBeans và VS Code:
1.  **Giao diện (Frontend/View):** Được thiết kế 100% bằng **NetBeans GUI Builder** (Matisse).
    -   *Lưu ý:* Các file trong package `view` chứa code tự sinh (`initComponents`).
2.  **Logic (Backend/Core):** Được viết 100% bằng **VS Code**.
    -   Bao gồm các package: `service`, `dao`, `dto`, `utils`.

## 3. Ngăn xếp Công nghệ (Tech Stack)
-   **Core:** Java 17+ (OpenJDK).
-   **Build Tool:** Maven (Quản lý thư viện và build cycle).
-   **GUI Library:** Java Swing (FlatLaf Look and Feel để giao diện hiện đại hơn).
-   **Database:** SQL Server 2019+ (Sử dụng thư viện `mssql-jdbc`).
-   **AI Engine:** Google Gemini 1.5 Flash API (Giao tiếp qua REST API dùng thư viện `OkHttp`).
-   **JSON Parsing:** Google Gson.

## 4. Kiến trúc Phần mềm (3-Layer Architecture)
Hệ thống tuân thủ nghiêm ngặt mô hình 3 lớp để đảm bảo tính tách biệt (Separation of Concerns):

1.  **Presentation Layer (View Package):**
    -   Nhiệm vụ: Hiển thị dữ liệu và bắt sự kiện người dùng.
    -   Quy tắc: Không chứa logic nghiệp vụ, không gọi trực tiếp SQL. Chỉ gọi `Service`.

2.  **Business Logic Layer (Service Package):**
    -   Nhiệm vụ: Xử lý nghiệp vụ (ví dụ: Tính toán deadline, Gọi API AI, Validate dữ liệu rỗng).
    -   Quy tắc: Nhận yêu cầu từ View -> Xử lý -> Gọi DAO để lấy/lưu dữ liệu.

3.  **Data Access Layer (DAO Package):**
    -   Nhiệm vụ: CRUD trực tiếp với SQL Server.
    -   Quy tắc: Chỉ chứa các câu lệnh `SELECT`, `INSERT`, `UPDATE`, `DELETE`. Mapping `ResultSet` sang `DTO`.

## 5. Các Tính năng Chính (Functional Requirements)
-   **Smart Task Parsing:** Nhập một dòng "Làm đồ án tốt nghiệp", AI tự phân rã thành 10 đầu việc nhỏ.
-   **Kanban Board:** Kéo thả task giữa các trạng thái (TODO -> IN_PROGRESS -> DONE).
-   **Deadline Guard:** Service chạy ngầm kiểm tra deadline mỗi 15 phút để thông báo.