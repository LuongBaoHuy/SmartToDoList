-- ============================================
-- Smart To-Do List Database Schema
-- SQL Server 2019+
-- ============================================

-- Tạo Database (chạy riêng lần đầu nếu chưa có)
-- CREATE DATABASE SmartToDoListDB;
-- GO
-- USE SmartToDoListDB;
-- GO

-- ============================================
-- 1. Bảng Categories (Danh mục công việc)
-- ============================================
IF OBJECT_ID('SubTasks', 'U') IS NOT NULL DROP TABLE SubTasks;
IF OBJECT_ID('Tasks', 'U') IS NOT NULL DROP TABLE Tasks;
IF OBJECT_ID('Categories', 'U') IS NOT NULL DROP TABLE Categories;
GO

CREATE TABLE Categories (
    CategoryID INT PRIMARY KEY IDENTITY(1,1),
    Name NVARCHAR(100) NOT NULL UNIQUE,
    Description NVARCHAR(255),
    ColorCode VARCHAR(7) DEFAULT '#3498db', -- Mã màu Hex để hiển thị trên Kanban
    CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- ============================================
-- 2. Bảng Tasks (Công việc chính)
-- ============================================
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
    CONSTRAINT FK_Tasks_Categories FOREIGN KEY (CategoryID) REFERENCES Categories(CategoryID)
);
GO

-- ============================================
-- 3. Bảng SubTasks (Công việc con)
-- ============================================
CREATE TABLE SubTasks (
    SubTaskID INT PRIMARY KEY IDENTITY(1,1),
    TaskID INT NOT NULL,
    Content NVARCHAR(500) NOT NULL,
    IsCompleted BIT DEFAULT 0,
    CONSTRAINT FK_SubTasks_Tasks FOREIGN KEY (TaskID) REFERENCES Tasks(TaskID) ON DELETE CASCADE
);
GO

-- ============================================
-- 4. Tạo Index để tăng hiệu suất truy vấn
-- ============================================
-- Tăng tốc độ tìm kiếm theo trạng thái (cho Kanban Board)
CREATE INDEX IDX_Task_Status ON Tasks(Status);
GO

-- Tăng tốc độ query các task sắp hết hạn
CREATE INDEX IDX_Task_DueDate ON Tasks(DueDate);
GO

-- Tăng tốc độ query task theo category
CREATE INDEX IDX_Task_CategoryID ON Tasks(CategoryID);
GO

-- ============================================
-- 5. Seed Data (Dữ liệu mẫu)
-- ============================================
-- Thêm các category mặc định
INSERT INTO Categories (Name, Description, ColorCode) VALUES
(N'Học tập', N'Các công việc liên quan đến học tập', '#3498db'),
(N'Cá nhân', N'Việc cá nhân, sức khỏe, thể dục', '#2ecc71'),
(N'Công việc', N'Tasks liên quan đến công ty/dự án', '#e74c3c'),
(N'Mua sắm', N'Danh sách đi chợ, mua đồ', '#f39c12');
GO

-- Thêm task mẫu
INSERT INTO Tasks (Title, Description, DueDate, PriorityLevel, Status, CategoryID) VALUES
(N'Làm đồ án tốt nghiệp', N'Hoàn thành đồ án cuối kỳ cho môn Phát triển ứng dụng', DATEADD(DAY, 30, GETDATE()), 3, 'TODO', 1),
(N'Tập gym', N'Đi tập gym 3 buổi/tuần', DATEADD(DAY, 7, GETDATE()), 2, 'IN_PROGRESS', 2),
(N'Review code dự án X', N'Kiểm tra code của team', DATEADD(DAY, 2, GETDATE()), 3, 'TODO', 3);
GO

-- Thêm subtask mẫu cho task đầu tiên
INSERT INTO SubTasks (TaskID, Content, IsCompleted) VALUES
(1, N'Tìm hiểu yêu cầu đề tài', 1),
(1, N'Thiết kế database schema', 1),
(1, N'Implement backend API', 0),
(1, N'Xây dựng giao diện người dùng', 0),
(1, N'Viết báo cáo thuyết minh', 0);
GO

-- ============================================
-- 6. View hỗ trợ (Optional)
-- ============================================
-- View xem tất cả task kèm tên category
CREATE VIEW vw_TasksWithCategory AS
SELECT 
    t.TaskID,
    t.Title,
    t.Description,
    t.DueDate,
    t.PriorityLevel,
    t.Status,
    t.CreatedAt,
    t.UpdatedAt,
    c.Name AS CategoryName,
    c.ColorCode,
    (SELECT COUNT(*) FROM SubTasks WHERE TaskID = t.TaskID) AS TotalSubTasks,
    (SELECT COUNT(*) FROM SubTasks WHERE TaskID = t.TaskID AND IsCompleted = 1) AS CompletedSubTasks
FROM Tasks t
LEFT JOIN Categories c ON t.CategoryID = c.CategoryID
WHERE t.IsDeleted = 0;
GO

-- ============================================
-- Kiểm tra kết quả
-- ============================================
SELECT 'Categories' AS TableName, COUNT(*) AS RecordCount FROM Categories
UNION ALL
SELECT 'Tasks', COUNT(*) FROM Tasks
UNION ALL
SELECT 'SubTasks', COUNT(*) FROM SubTasks;
GO

PRINT 'Database schema created successfully!';
GO
