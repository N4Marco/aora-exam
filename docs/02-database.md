# Thiết kế CSDL

PostgreSQL giữ tài khoản, nội dung đề và kết quả. R2 giữ nội dung file. Thiết kế phục vụ các luồng tại [phạm vi MVP](01-scope-and-flows.md) và các quyền tại [API và bảo mật](03-api-and-security.md).

## Bảng và quyền sở hữu dữ liệu

Các bảng dùng `id UUID` làm khóa chính, trừ bảng `attempt_start_requests` dùng khóa ghép. Bảng nghiệp vụ theo trường có `school_id NOT NULL`, FK tới `schools` và `UNIQUE(school_id, id)` khi được bảng khác tham chiếu qua khóa ghép. Dùng `timestamptz` cho thời điểm.

| Bảng | Nội dung và cột chính |
| --- | --- |
| `schools` | `slug`, `name`, `logo_asset_id` tùy chọn, `announcement`. `slug` chuẩn hóa và duy nhất toàn hệ thống. |
| `grades` | Danh mục khối của trường. `code` là 10, 11 hoặc 12 trong MVP. `UNIQUE(school_id, code)`, `active`. |
| `classes` | Lớp đăng ký của học sinh. `grade_id`, `name`, `active`, `invite_code_hash`. `UNIQUE(school_id, grade_id, name)` trên tên đã chuẩn hóa. |
| `subjects` | Danh mục môn của trường. `code`, `name`, `active`. `UNIQUE(school_id, code)`. |
| `chapters` | Chương trong một môn. `subject_id`, `name`, `active`. `UNIQUE(school_id, subject_id, name)` trên tên đã chuẩn hóa. Giáo viên được tạo chương, Admin quản lý danh mục. |
| `users` | `email`, `display_name`, `password_hash`, `role`, `status`, `must_change_password`, `class_id` tùy vai trò. `UNIQUE(school_id, email)` trên email đã trim và lowercase. `STUDENT` bắt buộc có lớp, `TEACHER` và `ADMIN` để trống lớp. Một vai trò cho mỗi tài khoản của một trường. |
| `auth_sessions` | `user_id`, `refresh_token_hash`, `created_at`, `expires_at`, `revoked_at`. Lưu giá trị băm của mã làm mới phiên, với `UNIQUE(refresh_token_hash)`. Xem [quy tắc xác thực](03-api-and-security.md#quy-tắc-bắt-buộc). |
| `media_assets` | `created_by_user_id`, `kind` (`LOGO`, `QUESTION_IMAGE`, `EXAM_PDF`), `object_key`, `content_type`, `size_bytes`, `status`, thời điểm tạo. `UNIQUE(object_key)`. Dùng `PENDING`, `READY`, `FAILED` để kiểm soát file R2 trước khi gắn vào nội dung. |
| `questions` | Chủ sở hữu `created_by_user_id`, `subject_id`, `chapter_id` tùy chọn, `prompt`, `image_asset_id` tùy chọn, `explanation` tùy chọn, `question_type`, `options JSONB`, `answer_key JSONB`, `archived_at` tùy chọn. Chương phải thuộc môn của câu. |
| `exams` | Đề thi, gồm người tạo (`created_by_user_id`), khối (`grade_id`), môn (`subject_id`), tên (`title`), thời lượng (`duration_seconds`), nguồn (`source_type`, `BANK` hoặc `PDF`), trạng thái (`status`), quyền xem đáp án (`show_answers`), `pdf_asset_id` nếu dùng PDF, `frozen_at` và thời điểm tạo/cập nhật. |
| `exam_questions` | Cấu phần của đề. `exam_id`, `position`, `source_question_id` tùy nguồn, bản sao `question_type`, `prompt`, `image_asset_id`, `options JSONB`, `answer_key JSONB`, `explanation`. `UNIQUE(school_id, exam_id, position)` và `position > 0`. Đề PDF lưu dòng phiếu trả lời theo thứ tự, không cần `prompt` hay tham chiếu ngân hàng. |
| `attempts` | `exam_id`, `user_id NOT NULL`, `status`, `started_at`, `expires_at`, `revision`, `responses JSONB`, `submitted_at`, `finalization_reason`, `score NUMERIC(4,2)`, `correct_count`, `incorrect_count`, `skipped_count`, `duration_seconds`. `responses` là bản nháp được xác nhận cuối và được giữ nguyên sau khi chốt. |
| `attempt_start_requests` | Ánh xạ yêu cầu bắt đầu sang lượt đã trả cho client. PK `(school_id, user_id, exam_id, request_id)`, kèm `attempt_id`. Cả yêu cầu bắt đầu lượt mới và yêu cầu trả lại lượt đang làm đều lưu ánh xạ. |
| `audit_events` | `school_id`, `actor_user_id`, `action`, `target_type`, `target_id`, `created_at`, `metadata JSONB` giới hạn trường. Ghi thao tác reset, khóa/mở khóa tài khoản, thay mã lớp và mở/đóng đề. Metadata chỉ chứa thông tin cần truy vết. |

## Ràng buộc quan trọng

- Khóa ngoại giữa hai thực thể theo trường dùng `(school_id, foreign_id) REFERENCES ... (school_id, id)`, kể cả chủ sở hữu, media, tài khoản–lớp và lượt–đề. Với `questions.chapter_id`, khóa ghép còn mang `subject_id` để ngăn chọn chương sai môn. Với `attempt_start_requests`, FK tới `(school_id, user_id, exam_id, id)` của `attempts` để giữ đúng trường, học sinh và đề.
- Ràng buộc `CHECK` giới hạn giá trị trạng thái, yêu cầu `duration_seconds > 0`, `expires_at > started_at`, `revision >= 0`, điểm trong phạm vi và bộ đếm không âm. Lượt `IN_PROGRESS` chưa có kết quả. Lượt `SUBMITTED` có thời điểm chốt, lý do, thời lượng, điểm và ba bộ đếm. Tổng ba bộ đếm bằng số câu của đề.
- Unique index `attempts(school_id, user_id, exam_id) WHERE status = 'IN_PROGRESS'` giới hạn số lượt đang làm. Lượt đã quá hạn được chốt trước khi tạo lượt mới. Hệ thống kiểm `startRequestId` trước khi tạo lượt hoặc cấp dữ liệu, đồng thời dùng khóa hoặc gửi lại giao dịch khi có tranh chấp để giữ đúng ánh xạ.
- `BANK` không có `pdf_asset_id` và lấy nội dung từ bản sao câu ngân hàng. `PDF` phải có PDF sẵn sàng khi mở đề và có `source_question_id` rỗng cho mọi dòng. Service kiểm thứ tự câu liên tiếp, media đúng loại và tối thiểu một dòng trước khi mở.
- Câu đã ngừng sử dụng vẫn được giữ để đề cũ có thể tham chiếu. Giữ người dùng, đề, câu và tệp còn liên quan đến lịch sử thi. Mỗi lượt giữ ID người thi và bản đề đã chốt. Tên học sinh và lớp hiển thị theo hồ sơ hiện tại. Giữ kết quả tối thiểu một năm học.

## Cấu trúc câu hỏi và đáp án

- **Đề PDF** lưu file ở `media_assets`, tham chiếu từ `exams.pdf_asset_id`. Bảng đáp án nhập bằng văn bản hoặc chọn trực tiếp cùng ghi các hàng `exam_questions` theo `position`, với `source_question_id` rỗng. Mở đề PDF không tạo bản ghi trong `questions`.
- **Ngân hàng** dùng cùng bảng `questions` cho câu tạo thủ công và câu nhập nhanh. Lưu cả lô trong một transaction, gán `school_id` và tác giả từ phiên, kiểm môn/chương và ảnh `READY` cùng trường. Văn bản dán và trạng thái xem trước nằm ở giao diện; DB giữ câu đã chuẩn hóa. File ảnh tiếp tục dùng `media_assets`.
- **In đề từ ngân hàng** đọc bản sao `exam_questions` theo `position` và ảnh đã gắn với câu. Bản PDF tạo qua chức năng in của trình duyệt nên schema hiện tại không cần bảng file xuất riêng.

`question_type` ở `questions` và `exam_questions` mặc định `SINGLE_CHOICE`. MVP chỉ ghi và chấm loại này. Thêm loại mới cần mở rộng validator, DTO, giao diện và bộ chấm tương ứng. Các bảng có thể giữ cấu trúc lựa chọn và đáp án khác thông qua JSONB.

| Dữ liệu | Ví dụ `SINGLE_CHOICE` | Ý nghĩa |
| --- | --- | --- |
| `options` | `[{"id":"A","text":"2"},{"id":"B","text":"3"},{"id":"C","text":"4"},{"id":"D","text":"5"}]` | Bốn lựa chọn đúng thứ tự A–D, mỗi ID xuất hiện một lần. Dòng PDF có bốn ID, phần chữ hiển thị theo PDF. |
| `answer_key` | `{"optionId":"C"}` | Tham chiếu ID lựa chọn hợp lệ. Chỉ dùng ở phía server và DTO được phép xem đáp án. |
| `attempts.responses` | `{"1":{"optionId":"C","flagged":false},"2":{"optionId":null,"flagged":true}}` | Key là `position` trong đề đã đóng băng. Câu vắng mặt hoặc `optionId: null` tính là bỏ qua. |

DB kiểm kiểu JSON cấp cao (`array`/`object`). Service kiểm key cho phép, kích thước, số phần tử và schema theo `question_type`. DTO học sinh đang thi được dựng từ danh sách trường cho phép. Kết quả tổng hợp nằm ở cột quan hệ để phân trang và thống kê. Chỉ đọc JSONB khi cần chấm hoặc tính thống kê theo câu, chưa tạo GIN mặc định.

## Nhất quán khi chấm và đồng bộ

1. **Đóng băng đề.** Bắt đầu lượt đầu khóa hàng `exams` trong giao dịch kiểm tra trạng thái và ghi `frozen_at`. Mở/đóng và cập nhật nội dung lấy cùng khóa để đóng đề hoặc thay câu không đua với việc tạo lượt.
2. **Lưu nháp.** Sau khi khóa hàng lượt, đo giờ bằng đồng hồ DB (`clock_timestamp()`) để thời gian chờ khóa không làm chấp nhận bản lưu muộn. Chỉ cập nhật khi còn hạn, `IN_PROGRESS` và khớp `revision`; mỗi lần cập nhật thành công tăng một phiên bản.
3. **Chốt.** Request nộp, lazy finalization và job gọi cùng nghiệp vụ. Mỗi lượt được khóa để chuyển `IN_PROGRESS` → `SUBMITTED` đúng một lần. Trước hạn, nộp tay có thể chứa bản nháp cuối khớp phiên bản. Từ hạn trở đi, chỉ chấm dữ liệu đã lưu. Ghi `MANUAL` hoặc `TIMEOUT`. Với `TIMEOUT`, `submitted_at = expires_at`; với `MANUAL`, dùng thời điểm quyết định sau khi đã giữ khóa. Trả kết quả hiện có khi request nộp được gửi lại.
4. **Lô quá hạn.** History giới hạn theo học sinh, bảng điểm theo đề và quyền trường. Xử lý lô nhỏ có thứ tự `expires_at, id` trước khi đọc kết quả và trả `pendingFinalization` nếu còn lượt quá hạn trong phạm vi. Job chạy mỗi 5–10 phút và lấy hàng quá hạn qua index, dùng `FOR UPDATE SKIP LOCKED` khi tranh khóa, giới hạn lô và số lô mỗi lần chạy. Chi tiết một lượt dùng khóa thông thường để trả kết quả nhất quán.
5. **File và DB.** R2 nằm ngoài transaction PostgreSQL. File `READY` dùng key bất biến. Asset đã gắn vào câu/đề vẫn được giữ đến khi hết tham chiếu. Thu hồi asset `PENDING` bỏ dở hoặc `FAILED` bằng cleanup có giới hạn mà không giữ khóa DB trong lúc gọi storage.

## Index và vận hành dữ liệu

| Mục đích | Index hoặc cách truy vấn |
| --- | --- |
| Đề đang mở | B-tree có điều kiện theo `school_id, grade_id, subject_id` và trạng thái `OPEN`. Đo truy vấn lọc riêng từng thuộc tính trước khi thêm index. Tìm tên giới hạn độ dài và phân trang. |
| Ngân hàng | `(school_id, subject_id, chapter_id, id)` cho câu còn sử dụng. |
| Lịch sử và bảng điểm | `(school_id, user_id, started_at DESC, id)` và `(school_id, exam_id, started_at DESC, id)`. |
| Lazy finalization / job | Index partial `(expires_at, id)` cho `IN_PROGRESS`. Bổ sung index theo trường và phạm vi nếu dữ liệu thật cần. |
| Chấm và thống kê | Đọc theo `school_id`, `exam_id`, thứ tự `position`. Thống kê mỗi đề trên lượt `SUBMITTED`, chỉ lấy các trường cần. |

Flyway quản lý các phiên bản migration. Hibernate dùng `ddl-auto=validate` và tắt `open-in-view`. [Dung lượng dự kiến](04-tech-stack.md#kiểm-tải-và-dung-lượng) bao gồm dữ liệu bảng, index và TOAST.

## ERD

Sơ đồ thể hiện quan hệ nghiệp vụ. Các FK trong triển khai giữ khóa ghép theo `school_id` như mô tả ở trên.

```mermaid
erDiagram
    SCHOOLS ||--o{ GRADES : defines
    SCHOOLS ||--o{ SUBJECTS : defines
    SCHOOLS ||--o{ USERS : scopes
    SCHOOLS ||--o{ MEDIA_ASSETS : owns
    MEDIA_ASSETS o|--o{ SCHOOLS : logos
    GRADES ||--o{ CLASSES : groups
    CLASSES o|--o{ USERS : enrolls
    SUBJECTS ||--o{ CHAPTERS : groups
    SUBJECTS ||--o{ QUESTIONS : classifies
    CHAPTERS o|--o{ QUESTIONS : groups
    USERS ||--o{ AUTH_SESSIONS : signs_in
    USERS ||--o{ MEDIA_ASSETS : uploads
    USERS ||--o{ QUESTIONS : authors
    MEDIA_ASSETS o|--o{ QUESTIONS : illustrates
    USERS ||--o{ EXAMS : creates
    GRADES ||--o{ EXAMS : classifies
    SUBJECTS ||--o{ EXAMS : classifies
    MEDIA_ASSETS o|--o{ EXAMS : provides_pdf
    EXAMS ||--o{ EXAM_QUESTIONS : contains
    QUESTIONS o|--o{ EXAM_QUESTIONS : supplies_snapshot
    MEDIA_ASSETS o|--o{ EXAM_QUESTIONS : illustrates
    USERS ||--o{ ATTEMPTS : takes
    EXAMS ||--o{ ATTEMPTS : receives
    ATTEMPTS ||--o{ ATTEMPT_START_REQUESTS : maps
    SCHOOLS ||--o{ AUDIT_EVENTS : scopes
    USERS ||--o{ AUDIT_EVENTS : acts
```
