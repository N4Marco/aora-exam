# Aora Exam

Aora Exam là hệ thống luyện đề cho trường học. Giáo viên có thể mở đề từ PDF hoặc ngân hàng câu hỏi. Học sinh làm bài có tính giờ và xem kết quả sau khi nộp.

## Chạy trên máy local

Yêu cầu Java 21, Docker Compose và phiên bản Node.js ghi trong [`aora-exam-frontend/.nvmrc`](aora-exam-frontend/.nvmrc).

1. Từ gốc repo, tạo `.env.local` cho Docker Compose từ mẫu rồi khởi động PostgreSQL.

   ```powershell
   if (-not (Test-Path .env.local)) { Copy-Item .env.local.example .env.local }
   docker compose --env-file .env.local -f docker-compose.local.yml up -d
   ```

2. Mở terminal ở gốc repo và chạy backend. File `aora-exam-backend/.env.local` đặt `spring.profiles.active=local`. Nếu chạy bằng IDE, chọn `aora-exam-backend` làm thư mục làm việc để Spring đọc đúng file.

   ```powershell
   cd aora-exam-backend
   if (-not (Test-Path .env.local)) { Copy-Item .env.local.example .env.local }
   .\mvnw.cmd spring-boot:run
   ```

   Điểm kiểm tra sức khỏe backend là `http://localhost:8080/actuator/health`.
   Swagger UI ở `http://localhost:8080/swagger-ui/index.html` trong profile `local`.

3. Mở terminal khác ở gốc repo và chạy frontend. Trình duyệt gọi đường dẫn tương đối `/api/v1/...` trên địa chỉ Vite. Proxy trong `vite.config.ts` chuyển các yêu cầu `/api` tới `http://localhost:8080`, vì vậy frontend local chạy được với cấu hình hiện tại. Mở địa chỉ Vite in trong terminal.

   ```powershell
   cd aora-exam-frontend
   npm ci
   npm run dev
   ```

## Kiểm tra thay đổi

Chạy từ `aora-exam-frontend` sau khi sửa frontend:

```powershell
npm run lint -- --fix
npm run typecheck
```

Với backend, `mvnw test` chạy cả unit test và integration test. Integration test cần Docker để Testcontainers tạo PostgreSQL riêng, chạy migration chính và dùng dữ liệu do test tạo. Chạy riêng unit test bằng `mvnw "-Dtest=*ServiceTest" test`. CI dùng `mvnw verify`.

## Tài liệu dự án

- [Kế hoạch MVP](docs/00-tasks.md)
- [Phạm vi và luồng nghiệp vụ](docs/01-scope-and-flows.md)
- [Thiết kế cơ sở dữ liệu](docs/02-database.md)
- [API và bảo mật](docs/03-api-and-security.md)
- [Công nghệ và hạ tầng](docs/04-tech-stack.md)
- [Quy trình Git và GitHub](docs/05-git-workflow.md)
