# Quy trình Git và GitHub

## Nhánh và commit

- `develop` là nhánh tích hợp các slice. `main` giữ các mốc sẵn sàng phát hành.
- Tạo nhánh tính năng, sửa lỗi thông thường, tài liệu và bảo trì từ `develop`. Khi `origin/develop` đã được tạo, cập nhật `develop` bằng `git pull --ff-only origin develop` trước khi tách nhánh.
- Mỗi vertical slice có nhánh riêng. Dùng `feat/<task>-<slug>` cho tính năng, `fix/<task>-<slug>` cho sửa lỗi, `docs/<slug>` cho tài liệu, `chore/<slug>` cho công việc bảo trì và `hotfix/<slug>` cho lỗi cần sửa gấp.
- Commit và tiêu đề squash theo mẫu `type(scope): nội dung`. Ví dụ `feat(school): hiển thị hồ sơ trường`. Kiểm tra diff đã stage và giữ thông tin đăng nhập, secret và dữ liệu thật ngoài Git.
- Nhánh cá nhân có thể rebase trên nhánh đích của PR, thường là `origin/develop`. Chỉ dùng `--force-with-lease` khi đã xác nhận mình là người duy nhất ghi vào nhánh đó. Nhánh chia sẻ cập nhật bằng merge.

## Pull request và merge

- Mở PR vào `develop` theo từng slice. Ghi mã task, phạm vi thay đổi, cách đã kiểm tra và migration nếu có.
- Review diff trước khi merge. Khi làm một mình, tự review trên PR. Merge sau khi các check áp dụng đã xanh và đã xử lý xung đột.
- Dùng **Squash and merge** cho PR của từng slice vào `develop`, rồi xóa nhánh đã merge.
- Khi chốt bản phát hành, mở PR từ `develop` vào `main`. Dùng **Create a merge commit** để Git giữ lịch sử chung cho các lần phát hành tiếp theo. Giữ lại nhánh `develop`.
- Với lỗi khẩn cấp trên production, tạo `hotfix/<slug>` từ `main` và mở PR vào `main`. Sau khi merge, đồng bộ `main` về `develop` qua PR để bản phát hành kế tiếp có bản sửa.

## CI và triển khai

- [GitHub Actions CI](../.github/workflows/ci.yml) lọc theo đường dẫn với PR vào `develop`. Thay đổi workflow hoặc cấu hình chung thuộc cả hai nhóm sẽ chạy cả hai job.
- Mọi PR vào `main` chạy cả hai job, gồm PR phát hành từ `develop` và PR hotfix.
- Frontend chạy `npm ci`, ESLint tích hợp Prettier và `typecheck`. Kiểm thử giao diện thực hiện thủ công.
- Backend chạy Maven `verify`. Integration test dùng PostgreSQL do Testcontainers khởi tạo trên runner.
- CD sẽ nằm trong `cd.yml` riêng để build image, push lên GHCR và triển khai theo quy trình Aora Wiki. Hiện production vẫn triển khai thủ công theo [README](../README.md#triển-khai-và-nghiệm-thu).
