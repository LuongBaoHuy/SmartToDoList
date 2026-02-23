# 🚀 Smart To-Do List

Ứng dụng quản lý công việc thông minh với AI, được xây dựng bằng Java Swing và Google Gemini API.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-3.x-blue?style=flat-square)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2019+-red?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

## ✨ Tính năng

- ✅ **Kanban Board 3 cột**: TODO, IN PROGRESS, DONE
- 🤖 **AI-Powered**: Google Gemini tự động phân tách công việc thành subtasks
- 🔍 **Tìm kiếm & Lọc**: Tìm theo từ khóa, lọc theo danh mục
- 📊 **Quản lý Task**: CRUD đầy đủ với validation
- ⚡ **Di chuyển nhanh**: Context menu (chuột phải) để chuyển trạng thái
- 🎨 **Modern UI**: FlatLaf Look and Feel, responsive design
- 📅 **Cảnh báo deadline**: Tự động highlight tasks quá hạn
- 🏷️ **Categorization**: Phân loại theo danh mục với mã màu

## 🛠️ Tech Stack

### Backend
- **Language**: Java 17
- **Build Tool**: Maven 3.x
- **Database**: SQL Server 2019+
- **JDBC Driver**: Microsoft SQL Server JDBC 12.6.1

### Frontend
- **UI Framework**: Java Swing
- **Look and Feel**: FlatLaf 3.4
- **Icons**: Unicode Emoji

### AI Integration
- **API**: Google Gemini 1.5 Flash
- **HTTP Client**: OkHttp 4.12.0
- **JSON Parser**: Gson 2.10.1

### Architecture
```
smarttodolist/
├── view/           # UI Layer (Swing components)
├── service/        # Business Logic Layer
├── dao/            # Data Access Layer
├── dto/            # Data Transfer Objects
└── utils/          # Helper classes
```

## 📦 Cài đặt

### 1. Clone project
```bash
git clone <repository-url>
cd SmartToDoList
```

### 2. Cài đặt Database
```sql
-- Tạo database
CREATE DATABASE SmartToDoListDB;

-- Chạy schema.sql
-- File: database/schema.sql
```

### 3. Cấu hình
Chỉnh sửa `src/main/resources/config.properties`:
```properties
# Database
db.url=jdbc:sqlserver://localhost:1433;databaseName=SmartToDoListDB;...
db.username=sa
db.password=YOUR_PASSWORD

# Gemini AI
gemini.api.key=YOUR_API_KEY
```

### 4. Build & Run
```bash
mvn clean compile
mvn exec:java
```

Hoặc trên NetBeans: nhấn **F6**

## 🧪 Testing

Chạy test toàn bộ hệ thống:
```bash
mvn exec:java -Dexec.mainClass="com.mycompany.smarttodolist.SystemTest"
```

Hoặc trên NetBeans: **Shift+F6** trên file `SystemTest.java`

## 📖 Tài liệu

- [Hướng dẫn sử dụng chi tiết](HUONG_DAN_SU_DUNG.md)
- [Hướng dẫn tạo GUI với NetBeans Builder](HUONG_DAN_TAO_GUI.md)
- [Context dự án](../docs/1_CONTEXT_DU_AN.md)
- [Quy tắc code](../docs/2_QUY_TAC_CODE.md)
- [Schema database](../docs/3_CSDL_SCHEMA.md)
- [Lộ trình phát triển](../docs/4_LO_TRINH_DEV.md)

## 🎯 Sử dụng nhanh

### Thêm task mới
1. Click **"➕ Thêm Task"**
2. Nhập thông tin task
3. Click **"🤖 AI Gợi ý Subtasks"** (tùy chọn)
4. Click **"💾 Lưu"**

### Di chuyển task
- Click chuột **PHẢI** vào task → Chọn trạng thái mới

### Tìm kiếm
- Nhập từ khóa vào ô tìm kiếm → Nhấn **Enter**

## 🗂️ Cấu trúc Project

```
SmartToDoList/
├── src/main/java/com/mycompany/smarttodolist/
│   ├── SmartToDoList.java          # Entry point
│   ├── SystemTest.java              # Integration tests
│   ├── dao/
│   │   ├── CategoryDAO.java
│   │   ├── TaskDAO.java
│   │   └── SubTaskDAO.java
│   ├── dto/
│   │   ├── Category.java
│   │   ├── Task.java
│   │   └── SubTask.java
│   ├── service/
│   │   ├── CategoryService.java
│   │   ├── TaskService.java
│   │   └── GeminiService.java
│   ├── utils/
│   │   ├── DatabaseHelper.java      # Singleton connection manager
│   │   └── UIConstants.java         # UI styling constants
│   └── view/
│       ├── MainFrame.java           # NetBeans GUI Builder version
│       ├── MainFrameDemo.java       # Code-based runnable version
│       └── DialogAddTask.java       # Add task dialog
├── src/main/resources/
│   └── config.properties            # Configuration file
├── database/
│   └── schema.sql                   # Database schema + seed data
├── pom.xml                          # Maven dependencies
├── HUONG_DAN_SU_DUNG.md            # User guide
└── README.md                        # This file
```

## 🚧 Roadmap

- [x] CRUD operations cho Tasks, SubTasks, Categories
- [x] Kanban board UI
- [x] Google Gemini AI integration
- [x] Search & Filter
- [x] Context menu để di chuyển tasks
- [ ] Drag & Drop giữa các cột
- [ ] System Tray notifications
- [ ] Export/Import (JSON, CSV)
- [ ] Statistics & Charts
- [ ] Dark mode

## 🤝 Đóng góp

Mọi đóng góp đều được hoan nghênh! Hãy:
1. Fork project
2. Tạo feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Mở Pull Request

## 📝 License

Distributed under the MIT License. See `LICENSE` for more information.

## 👥 Team

SmartToDoList Development Team - 2026

## 🙏 Credits

- [FlatLaf](https://www.formdev.com/flatlaf/) - Modern Look and Feel
- [Google Gemini](https://ai.google.dev/) - AI API
- [OkHttp](https://square.github.io/okhttp/) - HTTP Client
- [Gson](https://github.com/google/gson) - JSON Parser

---

⭐ Nếu project hữu ích, hãy cho chúng tôi một star!
