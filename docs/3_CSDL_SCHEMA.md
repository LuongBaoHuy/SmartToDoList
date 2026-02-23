# Database Schema Design (SQL Server)

## 1. Bảng: Categories (Danh mục)
Lưu trữ các nhóm công việc (Học tập, Cá nhân, Công ty).
```sql
CREATE TABLE Categories (
    CategoryID INT PRIMARY KEY IDENTITY(1,1),
    Name NVARCHAR(100) NOT NULL UNIQUE,
    Description NVARCHAR(255),
    ColorCode VARCHAR(7) DEFAULT '#3498db', -- Mã màu Hex để hiển thị trên Kanban
    CreatedAt DATETIME DEFAULT GETDATE()
);

CREATE TABLE Tasks (
    TaskID INT PRIMARY KEY IDENTITY(1,1),
    Title NVARCHAR(200) NOT NULL,
    Description NVARCHAR(MAX), -- Hỗ trợ mô tả dài
    DueDate DATETIME,
    PriorityLevel INT DEFAULT 2, -- 1: Low, 2: Medium, 3: High
    Status NVARCHAR(20) DEFAULT 'TODO', -- Các giá trị: 'TODO', 'IN_PROGRESS', 'DONE'
    CategoryID INT,
    IsDeleted BIT DEFAULT 0, -- Soft delete (Xóa mềm)
    CreatedAt DATETIME DEFAULT GETDATE(),
    UpdatedAt DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (CategoryID) REFERENCES Categories(CategoryID)
);

CREATE TABLE SubTasks (
    SubTaskID INT PRIMARY KEY IDENTITY(1,1),
    TaskID INT NOT NULL,
    Content NVARCHAR(500) NOT NULL,
    IsCompleted BIT DEFAULT 0,
    FOREIGN KEY (TaskID) REFERENCES Tasks(TaskID) ON DELETE CASCADE
);

-- Tăng tốc độ tìm kiếm theo trạng thái để load Kanban nhanh hơn
CREATE INDEX IDX_Task_Status ON Tasks(Status);
-- Tăng tốc độ query các task sắp hết hạn
CREATE INDEX IDX_Task_DueDate ON Tasks(DueDate);

-- Thêm bảng Users
CREATE TABLE Users (
UserID INT PRIMARY KEY IDENTITY(1,1),
Username NVARCHAR(50) NOT NULL UNIQUE,
PasswordHash NVARCHAR(255) NOT NULL,
FullName NVARCHAR(100),
CreatedAt DATETIME DEFAULT GETDATE()
);

-- Tasks sẽ thuộc về 1 User
ALTER TABLE Tasks ADD UserID INT REFERENCES Users(UserID);