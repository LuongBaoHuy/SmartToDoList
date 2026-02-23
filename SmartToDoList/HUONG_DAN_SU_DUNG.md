# HƯỚNG DẪN SỬ DỤNG SMART TO-DO LIST

## 📋 Tổng quan

Smart To-Do List là ứng dụng quản lý công việc thông minh với tích hợp AI Google Gemini để gợi ý phân tách công việc.

## 🎯 Các chức năng chính

### 1. Kanban Board
- **3 cột trạng thái**: TODO, IN PROGRESS, DONE
- **Hiển thị task**: Tiêu đề, độ ưu tiên (màu), deadline
- **Cảnh báo**: Tasks quá hạn hiển thị màu đỏ

### 2. Quản lý Tasks

#### Thêm Task Mới
1. Click nút **"➕ Thêm Task"** ở sidebar
2. Điền thông tin:
   - **Tiêu đề** (bắt buộc, tối đa 200 ký tự)
   - **Mô tả** (tùy chọn, tối đa 500 ký tự)
   - **Deadline**: Định dạng `dd/MM/yyyy HH:mm` (VD: `25/02/2026 14:30`)
   - **Độ ưu tiên**: Thấp / Trung bình / Cao
   - **Danh mục**: Chọn từ danh sách có sẵn

3. **AI Gợi ý Subtasks** (tùy chọn):
   - Click nút **"🤖 AI Gợi ý Subtasks"**
   - AI sẽ tự động phân tích và tạo danh sách công việc con
   - Bạn có thể chỉnh sửa, thêm, xóa subtasks trong bảng

4. Click **"💾 Lưu"** để hoàn tất

#### Di chuyển Task (Thay đổi trạng thái)
- **Cách 1**: Click chuột **PHẢI** vào task card → Chọn trạng thái mới
  - 📋 Chuyển sang TODO
  - ⚙️ Chuyển sang IN PROGRESS
  - ✅ Chuyển sang DONE

#### Xem chi tiết Task
- Click chuột **TRÁI** vào task card
- Hiển thị popup với đầy đủ thông tin task

#### Xóa Task
- Click chuột **PHẢI** vào task card → Chọn **"🗑️ Xóa task"**
- Xác nhận trước khi xóa vĩnh viễn

### 3. Tìm kiếm & Lọc

#### Tìm kiếm
- Nhập từ khóa vào ô **"🔍 Tìm kiếm..."** ở header
- Nhấn **Enter** hoặc click vào ô tìm kiếm
- Hệ thống tìm trong tiêu đề và mô tả task

#### Lọc theo Danh mục
- Chọn danh mục từ **ComboBox** bên cạnh ô tìm kiếm
- Hiển thị chỉ các tasks thuộc danh mục đó

### 4. Bộ lọc nhanh (Sidebar)

- **📋 Tất cả Tasks**: Hiển thị toàn bộ tasks
- **✅ Hoàn thành**: Chỉ hiển thị tasks DONE
- **⏰ Quá hạn**: Chỉ hiển thị tasks quá deadline

## 🚀 Cách chạy ứng dụng

### Yêu cầu hệ thống
- **Java**: JDK 17 trở lên
- **Database**: SQL Server 2019+
- **IDE**: NetBeans 12+ hoặc IntelliJ IDEA
- **Internet**: Để sử dụng chức năng AI

### Bước 1: Chuẩn bị Database

1. Mở **SQL Server Management Studio (SSMS)**

2. Tạo database:
```sql
CREATE DATABASE SmartToDoListDB;
```

3. Chạy file `database/schema.sql` để tạo bảng và dữ liệu mẫu:
   - Click phải vào database → **New Query**
   - Paste nội dung file `schema.sql`
   - Click **Execute** (F5)

4. Kiểm tra kết nối:
   - Mở file `src/main/resources/config.properties`
   - Chỉnh sửa thông tin kết nối nếu cần:
   ```properties
   # Database Configuration
   db.url=jdbc:sqlserver://localhost:1433;databaseName=SmartToDoListDB;encrypt=true;trustServerCertificate=true
   db.username=sa
   db.password=1
   
   # Gemini AI Configuration
   gemini.api.key=AIzaSyCKVtg7f4QZ7IlKuQBXKtqL6XeLG1QP8RE
   ```

### Bước 2: Build & Run

#### Trên NetBeans:
1. Mở project: **File → Open Project** → Chọn folder `SmartToDoList`
2. Chờ Maven download dependencies (lần đầu tiên sẽ hơi lâu)
3. Nhấn **F6** hoặc click nút **Run** màu xanh

#### Trên IntelliJ IDEA:
1. Mở project: **File → Open** → Chọn folder `SmartToDoList`
2. Maven sẽ tự động import
3. Chạy class `SmartToDoList.java` (Ctrl+Shift+F10)

#### Trên Terminal (Maven):
```bash
cd SmartToDoList
mvn clean compile
mvn exec:java
```

### Bước 3: Test hệ thống

Chạy file test để kiểm tra toàn bộ hệ thống:

#### Trên NetBeans:
1. Mở file `SystemTest.java` trong `src/main/java/com/mycompany/smarttodolist/`
2. Click phải vào file → **Run File** (Shift+F6)

#### Kết quả mong đợi:
```
========================================
SMART TO-DO LIST - SYSTEM TEST
========================================

📊 Test 1: Database Connection
--------------------
✅ Kết nối database THÀNH CÔNG!
📍 Database: SmartToDoListDB
🔗 URL: jdbc:sqlserver://localhost:1433

📁 Test 2: Category DAO
--------------------
✅ Tìm thấy 4 categories:
   - Công việc (#3498db)
   - Học tập (#2ecc71)
   - Cá nhân (#e74c3c)
   - Khác (#95a5a6)

📝 Test 3: Task DAO
--------------------
✅ Tổng số tasks: 3
📊 Phân bố:
   - TODO: 1
   - IN_PROGRESS: 1
   - DONE: 1
   - OVERDUE: 0

🤖 Test 4: Gemini AI Service
--------------------
🔄 Đang gọi Gemini API...
✅ AI tạo được 5 subtasks:
   1. Tìm hiểu cú pháp Java cơ bản
   2. Học về OOP trong Java
   3. ...

🔧 Test 5: Task Service
--------------------
📋 Test validation:
✅ Validation hoạt động: Tiêu đề không được để trống!

📝 Test thêm task:
✅ Task mới đã được tạo với ID: 4
✅ Xác nhận task tồn tại:
   - Tiêu đề: Test Task từ SystemTest
   - Subtasks: 2
🗑️ Đã xóa task test

========================================
HOÀN TẤT TẤT CẢ TESTS!
========================================
```

## 🐛 Xử lý lỗi thường gặp

### Lỗi: "Cannot connect to database"
**Nguyên nhân**: SQL Server chưa chạy hoặc thông tin kết nối sai

**Giải pháp**:
1. Kiểm tra SQL Server đã chạy: **SQL Server Configuration Manager** → **SQL Server Services**
2. Kiểm tra username/password trong `config.properties`
3. Kiểm tra cổng 1433 có đang mở không

### Lỗi: "Gemini API error"
**Nguyên nhân**: API key không hợp lệ hoặc hết quota

**Giải pháp**:
1. Kiểm tra API key trong `config.properties`
2. Truy cập [Google AI Studio](https://makersuite.google.com/app/apikey) để lấy key mới
3. Kiểm tra quota tại [Google Cloud Console](https://console.cloud.google.com/)

### Lỗi: "Dependencies not found"
**Nguyên nhân**: Maven chưa download dependencies

**Giải pháp**:
```bash
mvn clean install -U
```

Hoặc trên NetBeans: Click phải project → **Clean and Build**

## 📊 Cấu trúc Database

### Bảng Categories
- `CategoryID` (PK, INT): ID danh mục
- `CategoryName` (NVARCHAR): Tên danh mục
- `ColorCode` (VARCHAR): Mã màu HEX (VD: #3498db)
- `CreatedAt` (DATETIME): Thời gian tạo

### Bảng Tasks
- `TaskID` (PK, INT): ID task
- `Title` (NVARCHAR): Tiêu đề task
- `Description` (NVARCHAR): Mô tả chi tiết
- `Status` (INT): Trạng thái (1=TODO, 2=IN_PROGRESS, 3=DONE)
- `PriorityLevel` (INT): Độ ưu tiên (1=Low, 2=Medium, 3=High)
- `DueDate` (DATETIME): Deadline
- `CategoryID` (FK): Liên kết đến Categories
- `CreatedAt` / `UpdatedAt` / `CompletedAt`: Timestamps
- `IsDeleted` (BIT): Soft delete flag

### Bảng SubTasks
- `SubTaskID` (PK, INT): ID công việc con
- `TaskID` (FK): Liên kết đến Tasks
- `Content` (NVARCHAR): Nội dung công việc
- `IsCompleted` (BIT): Trạng thái hoàn thành
- `CreatedAt` (DATETIME): Thời gian tạo

## 🎨 Tùy chỉnh giao diện

File `UIConstants.java` chứa tất cả cấu hình màu sắc, fonts:

```java
// Màu chủ đạo
public static final Color PRIMARY_COLOR = new Color(52, 152, 219);
public static final Color SECONDARY_COLOR = new Color(46, 204, 113);

// Màu trạng thái
public static final Color STATUS_TODO = new Color(149, 165, 166);
public static final Color STATUS_IN_PROGRESS = new Color(241, 196, 15);
public static final Color STATUS_DONE = new Color(39, 174, 96);
```

Bạn có thể thay đổi các giá trị này để customize giao diện.

## 🔮 Tính năng nâng cao (Coming soon)

- [ ] Drag & Drop tasks giữa các cột
- [ ] System Tray notification cho tasks sắp đến hạn
- [ ] Export/Import tasks (JSON, CSV)
- [ ] Thống kê năng suất (biểu đồ)
- [ ] Dark mode
- [ ] Multi-language support

## 📞 Hỗ trợ

Nếu gặp vấn đề, hãy:
1. Kiểm tra file `SystemTest.java` xem phần nào bị lỗi
2. Xem logs trong console
3. Kiểm tra kết nối database và API key

---

**Phiên bản**: 1.0  
**Ngày cập nhật**: 22/02/2026  
**Nhóm phát triển**: SmartToDoList Team
