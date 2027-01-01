# API và bảo mật

## Quy ước API chung

Trong DTO phản hồi, trường chuỗi thiếu giá trị vẫn xuất hiện với giá trị `null`, ví dụ `"logoUrl": null`. Trường kiểu mảng hoặc danh sách luôn là mảng JSON, dùng `[]` khi không có phần tử. Khi ánh xạ DTO, chuẩn hóa danh sách vắng thành danh sách rỗng và giữ nguyên các trường chuỗi nullable trong JSON.

Prefix `/api/v1/schools/{schoolSlug}` áp dụng cho mọi đường dẫn trong bảng. Slug được server ánh xạ sang trường. Với request xác thực, trường trên URL phải khớp trường của phiên. Tên tài nguyên dùng số nhiều, định danh UUID. Request/response JSON dùng `camelCase`; thời gian dùng ISO 8601 UTC. Tài nguyên mới trả `201`; thao tác trả trạng thái/kết quả trả `200`; thao tác rỗng dùng `204`.

Danh sách dùng `page` từ 0, `size` mặc định 20 và tối đa 100, trả `items`, `page`, `size`, `total`. Sort có danh sách được phép và khóa phụ ổn định. Lỗi JSON trả `timestamp` theo UTC (ISO 8601), `status`, `errorCode`, `message` và `path`. Lỗi kiểm tra dữ liệu đầu vào trả `400 VALIDATION_FAILED` và thêm `errors`, một object ánh xạ tên trường tới thông báo. Khi không có lỗi theo trường, bỏ `errors`. `400` cho request sai hình dạng, `401` khi thiếu/hết xác thực, `403` với thao tác bị cấm trong phạm vi đã biết, `404` nếu tài nguyên không tồn tại hoặc nằm ngoài phạm vi được đọc, `409` khi xung đột trạng thái/phiên bản, `413` cho file quá lớn, `429` khi vượt giới hạn.

## Trường và xác thực

| Method | Đường dẫn | Quyền và hành vi |
| --- | --- | --- |
| `GET` | `/profile` | Công khai tên, logo và thông báo trường. |
| `GET` | `/registration/classes` | Công khai ID, tên lớp đang hoạt động và khối để chọn lúc đăng ký. |
| `POST` | `/auth/register` | Công khai. Họ tên, email, mật khẩu, lớp, mã lớp. Server gán `STUDENT`. |
| `GET` | `/auth/csrf` | Cấp token CSRF để gọi các thao tác auth liên quan cookie. |
| `POST` | `/auth/login` | Email + mật khẩu trong trường hiện tại. Trả JWT và cấp cookie phiên. |
| `POST` | `/auth/refresh` | Cookie phiên hợp lệ và CSRF. Kiểm `auth_sessions`, trạng thái và quyền hiện tại của tài khoản trước khi cấp JWT access mới. |
| `POST` | `/auth/logout` | Cookie phiên và CSRF. Thu hồi quyền refresh của phiên hiện tại, xóa cookie, hỗ trợ gọi lại. JWT access đã cấp vẫn hết hiệu lực theo `exp`. |
| `GET` | `/auth/me` | Tài khoản hiện tại, vai trò và cờ bắt buộc đổi mật khẩu. |
| `PUT` | `/auth/password` | Tài khoản hiện tại. Kiểm mật khẩu hiện tại, ghi hash mới, thu hồi phiên cũ và yêu cầu đăng nhập lại. |

## Danh mục, tài khoản và cài đặt trường

| Method | Đường dẫn | Quyền và hành vi |
| --- | --- | --- |
| `GET` | `/grades`, `/subjects` | Tài khoản cùng trường. Mặc định lấy mục đang hoạt động. |
| `GET` | `/classes` | Admin, Giáo viên. Lọc theo khối, trạng thái. |
| `POST` | `/grades`, `/classes`, `/subjects` | Admin. Tạo danh mục. Khối giới hạn 10–12. |
| `PATCH` | `/grades/{id}`, `/classes/{id}`, `/subjects/{id}` | Admin. Sửa tên/trạng thái, giữ các tham chiếu lịch sử. |
| `POST` | `/classes/{id}/invite-code/reset` | Admin. Cấp mã đăng ký mới, trả một lần. |
| `GET`, `POST` | `/teachers` | Admin. Liệt kê hoặc tạo tài khoản giáo viên với mật khẩu tạm. |
| `PATCH` | `/teachers/{id}/status` | Admin. Khóa hoặc mở khóa giáo viên. |
| `POST` | `/teachers/{id}/reset-password` | Admin. Cấp mật khẩu tạm dùng để vào màn hình đổi mật khẩu. |
| `GET` | `/students` | Giáo viên và Admin. Tìm theo tên/email/lớp để reset, chỉ trả thông tin định danh tối thiểu. |
| `POST` | `/students/{id}/reset-password` | Giáo viên và Admin. Chỉ áp dụng cho học sinh cùng trường. |
| `PATCH` | `/profile` | Admin. Cập nhật tên, `logoAssetId` và thông báo trang chủ. |

## Ngân hàng và quản lý đề

| Method | Đường dẫn | Quyền và hành vi |
| --- | --- | --- |
| `GET` | `/chapters`, `/chapters/{id}` | Giáo viên, Admin. Danh sách lọc theo môn. |
| `POST` | `/chapters` | Giáo viên, Admin. Tạo chương trong môn của trường. |
| `PATCH` | `/chapters/{id}` | Admin. Đổi tên hoặc ngừng sử dụng chương. |
| `GET` | `/questions`, `/questions/{id}` | Giáo viên, Admin. Ngân hàng chung của trường, lọc theo môn, chương và tên/nội dung khi cần. |
| `POST` | `/questions` | Giáo viên, Admin. Tạo câu, backend gán tác giả. |
| `POST` | `/questions/batch` | Giáo viên, Admin. Lưu lô câu đã sửa và xác nhận ở màn hình nhập văn bản. Dùng chung quy tắc với tạo câu thủ công, lưu toàn bộ hoặc không lưu câu nào. |
| `PUT`, `DELETE` | `/questions/{id}` | Tác giả hoặc Admin. Sửa câu hoặc đánh dấu ngừng sử dụng. Đề đã dùng câu vẫn giữ bản sao. |
| `GET`, `POST` | `/teacher/exams` | Giáo viên. Xem đề mình tạo hoặc tạo bản nháp theo `sourceType=BANK\|PDF`. |
| `GET`, `PATCH` | `/teacher/exams/{id}` | Giáo viên sở hữu đề. `GET` trả cấu hình và danh sách bản sao câu theo thứ tự để xem/in đề ngân hàng. `PATCH` sửa cấu hình khi đủ điều kiện. |
| `PUT` | `/teacher/exams/{id}/questions` | Giáo viên sở hữu đề dạng `BANK`. Thay danh sách câu theo thứ tự và cập nhật các bản sao trong cùng giao dịch. |
| `PUT` | `/teacher/exams/{id}/pdf-content` | Giáo viên sở hữu đề dạng `PDF`. Nhận `pdfAssetId` và `answers` gồm `{ position, optionId }`. Khi có lỗi, trả vị trí lỗi và giữ cấu hình đã lưu. |
| `PUT` | `/teacher/exams/{id}/status` | Giáo viên sở hữu đề. Chuyển sang `OPEN` hoặc `CLOSED`. Kiểm tra đề đã đủ dữ liệu trước khi mở. |
| `POST` | `/teacher/exams/{id}/copies` | Giáo viên sở hữu đề. Tạo đề `DRAFT` mới từ nội dung hiện tại, không kèm lượt thi. |

**Nhập nhanh.** Giao diện phân tích văn bản để xem trước. API batch nhận `subjectId`, `chapterId` và `items` đã chuẩn hóa, gồm nội dung, bốn lựa chọn, một đáp án đúng, lời giải/ảnh tùy chọn. Giới hạn lô ban đầu 100 câu. Backend kiểm lại cấu trúc, quyền, môn/chương và `imageAssetId` trước khi lưu. Lỗi gắn với chỉ số và field như `items[2].options`. Khi mất phản hồi, giữ bản xem trước và kiểm kho trước khi gửi lại để tránh tạo trùng.

**In đề.** Trang in tái sử dụng chi tiết đề `BANK` và quyền sở hữu đề của giáo viên. Bố cục chỉ render tên đề, nội dung, lựa chọn và ảnh được cấp quyền, giữ thứ tự từ snapshot. Giáo viên dùng nút in/lưu PDF của trình duyệt. Ảnh đề vẫn dùng endpoint media đã kiểm quyền.

## Làm bài và kết quả

| Method | Đường dẫn | Quyền và hành vi |
| --- | --- | --- |
| `GET` | `/exams`, `/exams/{id}` | Học sinh. Chỉ đề `OPEN`. Danh sách hỗ trợ `gradeId`, `subjectId`, `q`. Chi tiết trước giờ bắt đầu chỉ trả metadata, chưa phát nội dung câu hay PDF. |
| `POST` | `/exams/{id}/attempts` | Học sinh. Nhận UUID `startRequestId`, trả lượt mới hoặc lượt đã ánh xạ/đang làm. Hỗ trợ tiếp tục lượt đang làm khi đề đã đóng. Nếu không tạo được lượt mới do đề đóng, trả `409 EXAM_CLOSED`. |
| `GET` | `/attempts`, `/attempts/{id}` | Học sinh, phạm vi chính mình. Danh sách gồm lượt đang làm và đã chốt. Chi tiết lượt đang làm trả câu hỏi hoặc phiếu PDF, nháp hiện tại, `revision`, `serverTime`, `expiresAt`. Nếu hết hạn thì chốt trước khi trả trạng thái. |
| `PUT` | `/attempts/{id}/draft` | Chủ lượt. Nhận `revision` và bản nháp `responses`; trả phiên bản mới và mốc server. Trả `409 DRAFT_REVISION_CONFLICT` nếu bản cũ, `409 ATTEMPT_ENDED` nếu hết hạn/đã chốt. |
| `POST` | `/attempts/{id}/submit` | Chủ lượt. Có thể kèm `revision` và `responses` để lưu rồi nộp nguyên tử trước hạn. Khi hết hạn chấm bản server. Lượt đã nộp trả kết quả sẵn có. |
| `GET` | `/attempts/{id}/result` | Chủ lượt. Trả tổng hợp điểm và thời gian; chỉ trả đối chiếu/lời giải khi `showAnswers=true`. Trả `409 ATTEMPT_IN_PROGRESS` nếu còn giờ và chưa nộp. |
| `GET` | `/results/exams` | Giáo viên thấy đề mình tạo, Admin thấy đề toàn trường. |
| `GET` | `/results/exams/{examId}/attempts` | Giáo viên sở hữu đề hoặc Admin cùng trường. Bảng điểm, hỗ trợ lọc lớp và phân trang. Một dòng thể hiện một lượt. |
| `GET` | `/results/exams/{examId}/statistics` | Cùng quyền bảng điểm. Trả điểm trung bình, phổ điểm, top câu sai và số lượt đã chốt. Khi còn lượt quá hạn chưa xử lý, trả `pendingFinalization: true`. |

Các route lịch sử và bảng điểm trả `pendingFinalization` theo phạm vi được phép xem. Lazy finalization chỉ chốt lượt đã tới hạn bằng thời gian server. Một đề đóng vẫn tra được lượt đã có theo URL lịch sử. Lỗi nộp do lệch phiên bản trả `409 DRAFT_REVISION_CONFLICT` nếu còn thời gian; trước khi gửi lại cần đọc bản server và đối chiếu. Route GET có chốt quá hạn dùng `Cache-Control: no-store`.

## File

| Method | Đường dẫn | Quyền và hành vi |
| --- | --- | --- |
| `POST` | `/media` | Multipart qua Nginx và backend, giới hạn dung lượng. Giáo viên được tải ảnh câu hỏi, PDF đề. Admin được tải ảnh câu hỏi và logo. Server trả ID asset `READY` sau xác thực file và lưu R2. |
| `GET` | `/media/{id}/url` | Trả `{ url, expiresAt }` và `Cache-Control: no-store` sau khi kiểm quyền. Học sinh gửi `attemptId`; file phải thuộc lượt của mình còn hạn hoặc lượt được mở cho ôn tập. Giáo viên đọc ảnh ngân hàng cùng trường và file của đề mình sở hữu. Admin đọc asset trường theo quyền quản trị/kết quả. |

**PDF của lượt đang làm**

- API chỉ cấp URL cho đúng tệp của đề khi lượt còn `IN_PROGRESS` và giờ máy chủ chưa đến `attempt.expiresAt`.
- URL đọc có hiệu lực đến `attempt.expiresAt + 120 giây`, làm tròn lên giây. Điều kiện mở đề là `durationSeconds + 120 <= 604800` theo giới hạn của R2. [Cloudflare R2 Presigned URLs](https://developers.cloudflare.com/r2/api/s3/presigned-urls/).
- Trình đọc dùng `Range` để tải từng phần từ R2. Học sinh vẫn lật trang được khi JWT ban đầu hết hạn. Kiểm tra cả trường hợp mở lại lượt sát giờ nộp.
- Sau khi chốt lượt, chỉ cấp URL mới nếu đề cho phép ôn tập. URL đã cấp còn dùng được đến hạn, kể cả khi đã chốt lượt hoặc thu hồi phiên.

Logo gắn trang trường có thể tải qua URL công khai riêng. R2 giữ PDF và ảnh câu hỏi ở chế độ private; lượt ôn tập, in đề và các ảnh dùng URL đọc ngắn hạn. Kiểm kích thước thực, nội dung và loại file. MVP dùng PNG/JPEG và PDF; chặn file ngoài danh sách. Giới hạn triển khai ban đầu 2 MiB/ảnh, 15 MiB/PDF, cấu hình đồng bộ Nginx và Spring. Giới hạn pixel ảnh, kiểm PDF hợp lệ và không có mật khẩu; trình xem không bật nội dung chủ động. Tên file người dùng không quyết định object key. Bật CORS R2 cho origin frontend khi viewer tải trực tiếp.

## Quy tắc bắt buộc

1. **Quyền theo trường và tài nguyên.** Spring Security mặc định từ chối. Service lấy vai trò và danh tính từ JWT đã xác thực, đối chiếu trường trên URL và kiểm tra quyền với tài nguyên ở mỗi yêu cầu. Truy vấn giới hạn theo `school_id` và chủ sở hữu khi cần. [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).
2. **JWT access xác thực không tra phiên.** Dùng Spring Security kiểm thuật toán cho phép, chữ ký, issuer, audience, hạn dùng và các claim bắt buộc. Dùng `sub`, `school_id`, vai trò và cờ `must_change_password` từ JWT. Middleware xác thực API nghiệp vụ không truy vấn `auth_sessions` hoặc bảng tài khoản. Phát JWT access hiệu lực 15 phút và từ chối ngay tại `exp`. Frontend giữ JWT trong bộ nhớ; token chỉ chứa các claim cần thiết. [Spring Security JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).
   - **Làm mới và thu hồi phiên.** Mã làm mới phiên được tạo ngẫu nhiên, có hạn tối đa 7 ngày kể từ khi cấp và được gửi qua cookie `HttpOnly; Secure; SameSite=Lax`. Cookie chỉ áp dụng cho máy chủ cấp cookie và đường dẫn xác thực. `/auth/refresh` kiểm tra phiên và tài khoản trước khi cấp JWT mới. Đăng xuất, khóa tài khoản hoặc đặt lại mật khẩu chặn làm mới phiên ngay; JWT đã cấp còn dùng được đến `exp`. Tài khoản buộc đổi mật khẩu chỉ được xem trạng thái tài khoản, đổi mật khẩu hoặc đăng xuất.
3. **Cookie, CSRF và CORS.** Production dùng frontend và API trên các hostname cùng site. CORS allowlist origin cụ thể. Kiểm Origin và token CSRF cho auth làm thay đổi phiên hoặc dùng cookie, kể cả refresh/logout. Các API nghiệp vụ yêu cầu `Authorization: Bearer`. Frontend lấy lại JWT sau tải trang bằng một lượt refresh chung, dọn cache riêng tư khi đổi phiên.
4. **Mật khẩu và reset.** Dùng Spring Security `PasswordEncoder` với hash thích ứng chuẩn. Mật khẩu tạm do server sinh ngẫu nhiên, hiển thị một lần qua phản hồi `no-store`, không ghi log. Reset thu hồi quyền refresh của phiên cũ; đăng nhập bằng mật khẩu tạm nhận JWT buộc đổi mật khẩu theo quy tắc trên. Ghi audit cho người thao tác, tài khoản đích, trường và thời điểm. Rate limit đăng nhập, đăng ký, đoán mã lớp và reset theo nhóm phù hợp. [OWASP Forgot Password](https://cheatsheetseries.owasp.org/cheatsheets/Forgot_Password_Cheat_Sheet.html).
5. **Giữ kín đáp án.** Dùng DTO khác nhau cho ngân hàng, làm bài và kết quả. Đang thi chỉ trả phần câu hỏi/lựa chọn và nháp, không trả key đáp án, lời giải hoặc cờ đúng/sai. Kết quả khi `showAnswers=false` chỉ trả tổng hợp dù truy cập trực tiếp API. File đề và đáp án đi qua cùng chính sách tenant/quyền truy cập. Trang trường chỉ hiển thị dữ liệu công khai đã chọn.
6. **Giới hạn đầu vào và vận hành.** HTTPS, HSTS, `nosniff`, CSP phù hợp viewer. Validate JSON, độ dài filter, ID tham chiếu và file. Render nội dung giáo viên ở dạng an toàn, tắt thực thi HTML/macro tùy ý. Giới hạn kết nối DB, upload và request body. Phân bổ rate limit để mạng dùng chung của trường vẫn autosave được. Log `traceId`, trạng thái, độ trễ và ID cần thiết, tránh email đầy đủ, nội dung bài, mật khẩu, token và signed URL. Cất khóa ký, JDBC credential và R2 credential trong cấu hình bí mật triển khai.
