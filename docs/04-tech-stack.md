# Công nghệ và hạ tầng

## Frontend

| Công cụ | Vai trò |
| --- | --- |
| React + TypeScript + Vite | Ứng dụng web cho học sinh, giáo viên và quản trị viên. |
| TanStack Router | Định tuyến, bố cục theo vai trò và giữ bộ lọc, phân trang trên URL. Cây route nằm trong `src/router.tsx`. |
| TanStack Query | Tải, lưu đệm và cập nhật dữ liệu từ API. |
| Zustand | Quản lý trạng thái giao diện dùng chung và phiên đăng nhập phía trình duyệt. |
| Ant Design | Component giao diện, biểu mẫu và thiết lập giao diện chung qua `ConfigProvider`. |
| Tailwind CSS | Bố cục, khoảng cách và hiển thị theo kích thước màn hình. Dùng plugin Vite và tắt Preflight để tránh reset CSS toàn cục. |
| Axios + Zod | Axios gửi yêu cầu HTTP. Zod kiểm tra dữ liệu biểu mẫu và phản hồi từ API bên thứ ba; API nội bộ dùng Zod khi cần kiểm tra lúc chạy. |
| Prettier + ESLint | Định dạng mã nguồn và phát hiện lỗi lint. |

## Backend và dữ liệu

| Thành phần | Vai trò |
| --- | --- |
| Java 21 + Spring Boot | Ứng dụng chia thành các mô-đun theo nghiệp vụ, giao tiếp với frontend qua REST. |
| Spring Security | Xác thực và phân quyền theo [quy ước API và bảo mật](03-api-and-security.md#quy-tắc-bắt-buộc). |
| PostgreSQL + Spring Data JPA/Hibernate + Flyway | Lưu dữ liệu nghiệp vụ, truy vấn và quản lý các phiên bản lược đồ. Xem [thiết kế CSDL](02-database.md). |
| Cloudflare R2 | Lưu PDF và ảnh đề, dự trù 10 GB cho cấu hình tối thiểu. Xem [quyền đọc tệp](03-api-and-security.md#file). |
| Spring Scheduler | Chạy tác vụ định kỳ trong tiến trình backend. |
| HTML và CSS in | Tạo bố cục A4 để giáo viên in hoặc lưu PDF bằng trình duyệt. |
| Maven Wrapper + npm | Maven Wrapper quản lý build backend; npm cài dependency frontend theo `package-lock.json`. |

## Hạ tầng dự kiến khi triển khai

- **Frontend:** Vercel Free hoặc Cloudflare Pages Free. Các route con của SPA dùng `index.html` khi truy cập trực tiếp. Frontend và API nằm trên cùng site để dùng cookie phiên.
- **VPS:** 1 vCPU, RAM 2 GB, SSD 20 GB và swap 2 GB. Spring Boot chạy sau Nginx, dùng Java 21 và virtual threads. Thông số JVM khởi điểm `-Xms256m -Xmx768m`.
- **PostgreSQL:** Dự kiến chạy bằng Docker Compose trên cùng VPS, với volume bền vững. Backend kết nối qua mạng nội bộ; cổng `5432` chỉ dùng nội bộ. Cấu hình ban đầu gồm pool JDBC 5 kết nối và `shared_buffers=128MB`. Bản sao lưu nằm ngoài VPS.
- **Môi trường và CI:** Backend có hai profile `local` và `prod`. Repo có Compose local và GitHub Actions kiểm tra mã nguồn. Chưa có phát hành tự động.

## Kiểm tải và dung lượng

- Mốc nghiệm thu là **100 lượt đang làm đồng thời**. Mốc **300 lượt** là tải đỉnh để quan sát giới hạn và khả năng phục hồi. Kịch bản gồm bắt đầu làm, tự lưu nháp, nhiều lượt nộp hoặc hết giờ gần nhau, và giáo viên mở bảng điểm.
- Trong kịch bản tải, các yêu cầu lưu nháp chỉ phát sinh khi có thay đổi, theo khoảng 15 giây với độ lệch ngẫu nhiên.
- Dung lượng dự kiến phụ thuộc số câu, tần suất cập nhật nháp và [thời hạn lưu kết quả](02-database.md#ràng-buộc-quan-trọng). Cơ sở dữ liệu, tệp triển khai và nhật ký dùng chung ổ đĩa của VPS.
