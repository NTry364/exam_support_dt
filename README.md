# 🎓 DTU Exam Support System (DTU Crawler)

Hệ thống hỗ trợ tra cứu lịch thi và quản lý tài liệu dành cho sinh viên Đại học Duy Tân (DTU). Dự án được thiết kế theo tiêu chuẩn chuyên nghiệp, dễ dàng triển khai và mở rộng.

---

## 🛠 Công nghệ sử dụng
- **Backend**: Spring Boot 3.x (Java 17)
- **Database**: PostgreSQL 15
- **Infrastructure**: Docker & Docker Compose (Containerization)
- **Security**: Spring Security (Phân quyền: `ADMIN`, `STUDENT`)
- **Template Engine**: Thymeleaf
- **Styling**: Vanilla CSS, FontAwesome 6, Google Fonts (Inter)
- **AI Integration**: Google Gemini AI (Hỗ trợ giải đáp thắc mắc)

---

## 🚀 Hướng dẫn cài đặt nhanh (Plug & Play)

### 1. Yêu cầu hệ thống
- **Docker Desktop** (Bắt buộc để chạy Database).
- **JDK 17** hoặc cao hơn.
- **Maven** (Nếu muốn build thủ công).

### 2. Khởi động Cơ sở dữ liệu (Docker)
Bạn không cần cài đặt PostgreSQL trên máy. Hãy sử dụng Docker để dựng môi trường tự động:
1. Mở Terminal/PowerShell tại thư mục:
   `src/main/resources/database/migration`
2. Chạy lệnh:
   ```bash
   docker-compose up -d
   ```
*Hệ thống sẽ tự động khởi tạo Database `Exam`, Schema `exam_sp` và nạp dữ liệu từ file `init.sql`.*

### 3. Chạy ứng dụng Spring Boot
Quay lại thư mục gốc của dự án và thực hiện lệnh:
```bash
mvn spring-boot:run
```
Sau khi khởi động thành công, truy cập: [http://localhost:8080](http://localhost:8080)

---

## 📂 Cấu trúc dự án
- `src/main/java`: Chứa logic nghiệp vụ (Controller, Service, Repository, Entity).
- `src/main/resources/templates`: Giao diện người dùng (Thymeleaf Fragments & Pages).
- `src/main/resources/static`: Tài nguyên tĩnh (CSS, JS, Images).
- `src/main/resources/database/migration`: Chứa `docker-compose.yml` và script khởi tạo DB.
- `uploads/`: Thư mục lưu trữ tài liệu và ảnh đại diện (Đường dẫn tương đối).

---

## ✨ Tính năng nổi bật
1. **Robot Crawler**: Tự động quét và thu thập lịch thi từ cổng thông tin DTU.
2. **Quản lý Lịch thi**: Tra cứu lịch thi thông minh, lọc theo môn học, phòng thi.
3. **Cá nhân hóa**: Sinh viên có thể theo dõi "Lịch thi quan tâm" và quản lý hồ sơ cá nhân.
4. **AI Assistant**: Tích hợp Gemini AI giúp giải đáp thắc mắc về lịch trình và tài liệu.
5. **Quản trị hệ thống**: Dashboard thống kê, quản lý người dùng, quản lý file và logs hệ thống.

---

## 🔒 Tài khoản truy cập mẫu
- **Vai trò Admin**: `trung@gmail.com` / `123456` (Ví dụ)
- **Vai trò Sinh viên**: Đăng ký trực tiếp qua trang `Register` hoặc đăng nhập bằng tài khoản sinh viên.

---
*Phát triển bởi Đội ngũ Exam Support DTU - 2026*
