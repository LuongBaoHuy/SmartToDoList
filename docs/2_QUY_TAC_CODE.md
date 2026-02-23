# Quy tắc Lập trình & Ràng buộc Kỹ thuật (Coding Standards)

Mọi đoạn code được sinh ra bởi AI (Copilot/ChatGPT) PHẢI tuân thủ tuyệt đối các quy tắc sau:

## 1. Bảo vệ Code NetBeans (CRITICAL RULE)
-   **KHÔNG BAO GIỜ** sửa đổi, xóa, hoặc refactor phương thức `private void initComponents()` trong các file thuộc package `view`. Đây là "Vùng cấm" (Guarded Block).
-   **KHÔNG** tự ý thay đổi tên biến của các component (ví dụ: `jButton1`, `txtEmail`) trừ khi người dùng yêu cầu rõ ràng.
-   Khi cần thêm logic vào sự kiện (Event), hãy áp dụng mô hình **Delegate Method**:
    -   *Sai:* Viết 50 dòng code xử lý trong `btnSaveActionPerformed`.
    -   *Đúng:* Tạo một hàm riêng `private void handleSaveAction()` và gọi nó trong sự kiện.

## 2. Xử lý Đa luồng & Bất đồng bộ (Concurrency)
-   **Quy tắc Vàng của Swing:** Không bao giờ chạy tác vụ nặng (Gọi API AI, Query Database lớn) trên luồng giao diện (EDT - Event Dispatch Thread).
-   **Giải pháp:** Phải sử dụng `SwingWorker` hoặc `CompletableFuture` cho các tác vụ:
    -   Kết nối Database.
    -   Gửi request lên Google Gemini.
-   Luôn hiển thị `Loading Dialog` hoặc `ProgressBar` khi đang xử lý ngầm.

## 3. Tiêu chuẩn Database & DAO
-   Sử dụng `PreparedStatement` cho mọi câu lệnh SQL để tránh lỗi SQL Injection.
-   Luôn đóng kết nối (`Connection`, `Statement`, `ResultSet`) trong khối `finally` hoặc dùng `try-with-resources`.
-   Không hard-code chuỗi kết nối (Connection String) trong code Java. Hãy load từ file `config.properties` hoặc biến môi trường.

## 4. Xử lý Lỗi (Error Handling)
-   Không bao giờ để trống block `catch (Exception e) {}`.
-   Với lỗi người dùng (nhập sai): Hiển thị `JOptionPane.showMessageDialog` (Warning).
-   Với lỗi hệ thống (mất mạng, lỗi DB): Log lỗi ra console (`e.printStackTrace()`) và báo lỗi chung chung cho người dùng.

## 5. Quy tắc đặt tên (Naming Convention)
-   **Class:** `PascalCase` (VD: `TaskService`, `MainFrame`).
-   **Method/Variable:** `camelCase` (VD: `getAllTasks()`, `userEmail`).
-   **Constants:** `UPPER_SNAKE_CASE` (VD: `MAX_RETRY_COUNT`, `DB_URL`).
-   **Package:** `lowercase` toàn bộ.