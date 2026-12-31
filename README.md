# Aora Exam

Aora Exam là hệ thống luyện đề cho trường học. Giáo viên có thể mở đề từ PDF hoặc ngân hàng câu hỏi. Học sinh làm bài có tính giờ và xem kết quả sau khi nộp.

## Chạy trên máy local

Yêu cầu Java 21, Docker Compose và phiên bản Node.js ghi trong [`aora-exam-frontend/.nvmrc`](aora-exam-frontend/.nvmrc).

1. Từ gốc repo, tạo `.env` từ mẫu nếu chưa có, sau đó khởi động PostgreSQL.

   ```powershell
   if (-not (Test-Path .env)) { Copy-Item .env.example .env }
   docker compose -f docker-compose.local.yml up -d
   ```

2. Mở terminal ở gốc repo và chạy backend. Profile `local` đọc `.env` từ gốc repo; backend phải được chạy với thư mục làm việc `aora-exam-backend`.

   ```powershell
   cd aora-exam-backend
   $env:SPRING_PROFILES_ACTIVE = 'local'
   .\mvnw.cmd spring-boot:run
   ```

   Điểm kiểm tra sức khỏe backend là `http://localhost:8080/actuator/health`.

3. Mở terminal khác ở gốc repo và chạy frontend. Mở địa chỉ Vite in trong terminal.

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

Với backend, dùng `mvnw verify` khi PostgreSQL thử nghiệm đã sẵn sàng và profile `local` đã được chọn. CI dùng PostgreSQL riêng cho job backend.

## Triển khai và nghiệm thu

- Cấp `SPRING_PROFILES_ACTIVE=prod`, `DATABASE_URL`, `DATABASE_USER` và `DATABASE_PASSWORD` qua môi trường chạy backend. Cấu hình máy chủ frontend trả `index.html` ở route con và chỉ dùng biến `VITE_*` cho giá trị công khai. Repo hiện có Compose local và CI; triển khai production chưa tự động hóa.
- Trước buổi demo, thử khôi phục bản sao lưu vào cơ sở dữ liệu thử, ghi lại bản phát hành và migration, rồi kiểm tra các luồng chính qua URL thật.
- Khi đo tải, chạy các kịch bản trong [tiêu chí kiểm tải](docs/04-tech-stack.md#kiểm-tải-và-dung-lượng). Ghi độ trễ p95, tỷ lệ lỗi, thời gian chờ kết nối DB, CPU, RAM, swap và số lượt quá hạn chưa chốt. Thử riêng các tình huống mất mạng, gửi lại yêu cầu và chốt đồng thời.
- Ước lượng dung lượng từ đề và bản nháp điển hình. Dùng `pg_total_relation_size` cho bảng, index và TOAST; tính thêm WAL, tệp triển khai và nhật ký trên ổ đĩa dùng chung.

## Tài liệu dự án

- [Kế hoạch MVP](docs/00-tasks.md)
- [Phạm vi và luồng nghiệp vụ](docs/01-scope-and-flows.md)
- [Thiết kế cơ sở dữ liệu](docs/02-database.md)
- [API và bảo mật](docs/03-api-and-security.md)
- [Công nghệ và hạ tầng](docs/04-tech-stack.md)
