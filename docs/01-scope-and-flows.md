# Phạm vi MVP và luồng nghiệp vụ

## Mốc bàn giao

- **01–28/01/2027** — phát triển và triển khai MVP.
- **29/01/2027** — demo tại trường và xin dấu. Dùng hai tài khoản seed, một giáo viên và một học sinh, qua luồng đăng nhập thường.
- Dùng thử thực tế với học sinh (nếu có) diễn ra sau demo. Các mốc dùng giờ Việt Nam.

## Phạm vi

| Vai trò | Chức năng MVP |
| --- | --- |
| Học sinh | Tự đăng ký bằng họ tên, email, lớp và mật khẩu. Tìm đề đang mở theo tên, khối hoặc môn. Làm bài trên desktop và mobile, theo dõi giờ, đánh dấu câu, lưu nháp, nộp bài, xem kết quả và lịch sử từng lượt. |
| Giáo viên | Tạo từng câu hoặc nhập nhanh từ văn bản vào ngân hàng chung của trường. Tải PDF và nhập bảng đáp án để luyện đề ngay, hoặc ghép đề từ ngân hàng và in/lưu PDF. Cấu hình thời lượng và quyền xem đáp án, mở/đóng thủ công. Xem lượt thi và thống kê đề mình tạo. Reset mật khẩu học sinh trong trường. |
| Admin trường | Quản lý tên, logo, thông báo trang chủ, danh mục khối/lớp/môn, tài khoản giáo viên và reset mật khẩu học sinh. Xem và sửa/xóa câu hỏi trong ngân hàng trường, xem kết quả các đề toàn trường. |

Pilot một trường. Dữ liệu, tài khoản và quyền đều có `school_id` từ đầu. Trang trường được xác định bằng `slug`; học sinh vào danh sách đề sau khi đăng nhập. Với phiên hợp lệ, luồng chính gồm chọn đề và bấm bắt đầu hoặc tiếp tục.

### Hoãn sau MVP

- Thi khách, xác minh hoặc reset qua email, SSO và giao diện tạo trường/quản trị toàn hệ thống.
- Import Excel/JSON vào ngân hàng, bóc câu trực tiếp từ file PDF/ảnh trong Aora Exam, OCR và soạn công thức nâng cao.
- Chấm Đúng/Sai, trả lời ngắn, tự luận, trọng số theo câu, trộn câu/đáp án và chấm lại. Sau 29/01 có thể mở rộng loại câu trên cấu trúc dữ liệu đã chuẩn bị.
- Giao đề theo lớp, giới hạn số lượt, hẹn giờ mở/đóng, giám sát thi và thi chính thức có kiểm soát.

## Đăng ký, đăng nhập và quản trị tài khoản

1. Học sinh mở trang trường, nhập họ tên, email, mật khẩu, chọn lớp đang hoạt động và nhập mã đăng ký của lớp. Admin cấp mã cho lớp. Đăng ký chỉ cấp vai trò `STUDENT`.
2. Email được trim và chuyển về chữ thường. Email trùng trong một trường không tạo tài khoản mới. Cùng email có thể được dùng ở trường khác.
3. Admin tạo tài khoản giáo viên, cấp mật khẩu tạm và có thể khóa hoặc mở khóa. Admin hoặc giáo viên có thể đặt lại mật khẩu cho học sinh cùng trường. Xác minh đúng học sinh trước khi cấp mật khẩu tạm. Người dùng phải đổi mật khẩu ở lần đăng nhập tiếp theo. Xem [quy tắc xử lý phiên đăng nhập](03-api-and-security.md#quy-tắc-bắt-buộc).
4. Một Admin đầu tiên được tạo qua quy trình triển khai. Hai tài khoản demo tạo riêng bằng seed có kiểm soát, dùng dữ liệu giả và thông tin đăng nhập lấy từ môi trường triển khai. Sau demo, khóa tài khoản nếu không còn dùng.
5. Danh mục đã được tham chiếu thì ngừng sử dụng thay vì xóa cứng. Lớp ngừng hoạt động không nhận đăng ký mới. Lượt làm và kết quả cũ vẫn tra cứu được.

## Soạn đề và mở đề

### Luồng 1 · Tải PDF để học sinh luyện đề ngay

1. Trong **Tạo đề mới**, mặc định chọn **Tải đề PDF**. Giáo viên kéo thả hoặc chọn một file PDF, nhập tên đề, khối, môn và thời lượng (ví dụ 45 phút).
2. Giáo viên dán `1A 2C 3D 4B` vào ô **Đáp án** hoặc chọn A/B/C/D trên từng dòng của bảng. Khi dán, hệ thống điền bảng để giáo viên xem và sửa lại. Cả hai thao tác cập nhật cùng bảng đáp án dùng để chấm.
3. Trước khi mở đề, kiểm các câu được đánh số liên tiếp từ 1, mỗi số có đúng một đáp án A–D. Đánh dấu dòng thiếu, trùng hoặc sai cú pháp. Giữ bản nháp đã lưu nếu dữ liệu mới chưa hợp lệ. Giáo viên đối chiếu số câu/đáp án với PDF và kiểm tra nội dung file chưa chứa lời giải. Hệ thống dùng PDF gốc để hiển thị, cùng bảng đáp án để tạo phiếu trả lời.
4. Giáo viên bấm **Mở đề**. Khi tài liệu đã sẵn sàng và dữ liệu hợp lệ, học sinh thấy đề trong danh sách, mở PDF và chọn đáp án. Trên điện thoại, học sinh có thể chuyển giữa PDF và phiếu trả lời trong cùng lượt. Mục tiêu thao tác khoảng 30 giây nếu giáo viên đã chuẩn bị PDF và bảng đáp án.

### Ngân hàng câu hỏi và ghép đề

- Ngân hàng là kho dùng lại của trường. Giáo viên vẫn có thể **Tạo câu hỏi mới**, nhập nội dung, bốn lựa chọn, đáp án, lời giải tùy chọn và gắn ảnh hoặc LaTeX cơ bản. Mọi giáo viên trong trường lọc theo môn/chương, xem và chọn câu. Tác giả hoặc Admin được sửa/xóa; câu đã tham chiếu chuyển sang ngừng sử dụng khi bị xóa.
- Để ghép đề mới, chọn một môn và khối, chọn các câu cùng môn, sắp thứ tự và lưu đề nháp. Đề giữ bản sao của câu tại thời điểm đưa vào đề. Sửa câu gốc về sau không đổi đề đã tạo. Ghép câu thủ công dùng để tái sử dụng nội dung; tính năng xáo ngẫu nhiên nằm ngoài phạm vi MVP đã chốt.
- Với đề ghép từ kho, giáo viên mở **In đề** trên đề đã lưu, xem bố cục A4 rồi in hoặc lưu thành PDF bằng trình duyệt. Bản in dùng bản sao câu theo thứ tự trong đề, có ảnh và công thức, mặc định chỉ in đề và lựa chọn. Có thể in đề nháp đã có câu mà không cần mở cho học sinh. Khi ảnh/công thức chưa tải xong, báo đang chuẩn bị bản in để tránh in thiếu nội dung.

### Luồng 2 · Nhập nhanh từ văn bản vào ngân hàng

Đây là công cụ nâng cao trong MVP cho giáo viên muốn tái sử dụng câu hỏi từ đề cũ. Mục tiêu khoảng hai phút cho một lô 50 câu khi văn bản đã đúng mẫu và chỉ cần ít chỉnh sửa.

1. Trong **Ngân hàng câu hỏi**, chọn **Nhập nhanh từ văn bản**. Màn hình có ô dán văn bản và khung xem trước từng câu. Nút **Copy câu lệnh mẫu (dùng cho ChatGPT / Gemini)** sao chép hướng dẫn định dạng kèm ví dụ.
2. Giáo viên tự mở ChatGPT hoặc Gemini trên tài khoản của mình, tải file đề lên đó và dán câu lệnh mẫu. Aora Exam chỉ nhận phần văn bản giáo viên dán lại. Câu lệnh yêu cầu giữ nội dung và thứ tự, chỉ đánh dấu đáp án đã có trong tài liệu, ghi lời giải khi có và đánh dấu câu cần bổ sung hình. Chỉ sử dụng tài liệu được phép chia sẻ với dịch vụ bên ngoài.
3. Khi giáo viên dán văn bản vào Aora Exam, khung xem trước tách nội dung thành từng thẻ. Thẻ hợp lệ có trạng thái màu xanh kèm nhãn **Hợp lệ**. Thẻ lỗi có viền đỏ và ghi rõ vấn đề, ví dụ thiếu lựa chọn, không có nội dung, thiếu dấu `*` hoặc có nhiều đáp án được đánh dấu. Giáo viên sửa trực tiếp trên thẻ và dán ảnh chụp hình hoặc đồ thị vào đúng câu.
4. Nút **Lưu toàn bộ vào kho** sẵn sàng khi giáo viên đã chọn môn, chương, mọi thẻ đều hợp lệ và ảnh đính kèm đã tải xong. Nếu còn lỗi, giao diện trỏ tới thẻ tương ứng và giữ nội dung giáo viên đã chỉnh. Các câu đã lưu xuất hiện cùng câu tạo thủ công và dùng được khi ghép đề.

```text
Câu 1: Thủ đô của Việt Nam là gì?
A. Đà Nẵng
*B. Hà Nội
C. Huế
D. Cần Thơ
Lời giải: Hà Nội là thủ đô của Việt Nam.
```

Mỗi khối có nội dung, đủ A–D và đúng một dấu `*` trước đáp án đúng. `Lời giải:` có thể bỏ qua. Parser đánh dấu câu chưa đọc được để giáo viên kiểm, thay vì đoán đáp án hoặc lặng lẽ bỏ sót câu. Giáo viên đối chiếu phần trích xuất với đề gốc trước khi lưu. Luồng tải PDF vẫn được ưu tiên trên màn hình **Tạo đề mới**, kể cả khi có tính năng nhập nhanh vào kho.

**Nội dung nút Copy câu lệnh mẫu** (kèm khối ví dụ ở trên):

```text
Đọc đề thi tôi tải lên và trả về văn bản thuần, mỗi câu cách nhau một dòng trống.
Giữ số câu, nội dung và thứ tự trong tài liệu. Dùng “Câu n:” cho đề bài.
Đặt mỗi lựa chọn trên một dòng với tiền tố A., B., C., D.
Đặt dấu * ngay trước chữ cái của đúng một đáp án nếu tài liệu chỉ rõ đáp án.
Nếu thiếu hoặc không chắc đáp án, để các lựa chọn không có dấu *. Không đoán.
Nếu tài liệu có lời giải, chép dưới dòng “Lời giải:”. Nếu không có thì bỏ dòng đó.
Nếu cần hình hoặc đồ thị, thêm [CẦN ẢNH] vào đề bài để tôi bổ sung ảnh sau.
Giữ lại câu chưa đọc đủ; đánh dấu phần không đọc được bằng [CẦN KIỂM TRA].
Không thêm phần giới thiệu, khối code Markdown (dấu ```) hoặc ghi chú ngoài các câu.
```

Thẻ có `[CẦN ẢNH]` yêu cầu giáo viên bổ sung ảnh hoặc xác nhận câu dùng được khi không có ảnh. Thẻ có `[CẦN KIỂM TRA]` cần được sửa trước khi lưu. Hai nhãn dùng cho bước xem trước và được loại khỏi nội dung câu lưu trong kho.

### Trạng thái đề

1. Đề bắt đầu ở `DRAFT`, sau đó chuyển `OPEN` ↔ `CLOSED` thủ công. Lần mở đầu kiểm tra tiêu đề, khối/môn, thời lượng dương, bảng câu/đáp án đầy đủ và PDF sẵn sàng nếu có. Với đề PDF, thời lượng phải nằm trong giới hạn cấp link đọc cả lượt. Có thể chỉnh nội dung ở `DRAFT` hoặc `CLOSED` trước lượt thi đầu. Từ lượt đầu, nội dung, PDF, thời lượng và chế độ xem đáp án được cố định. Muốn thay đổi, tạo đề mới từ bản sao.
2. Chỉ đề `OPEN` mới vào danh sách và nhận lượt mới. Đóng đề giữ nguyên khả năng lưu, nộp và xem kết quả những lượt đã bắt đầu. Mở lại dùng cùng đề và cấu hình. Khi không còn đề phù hợp, trang trả trạng thái rỗng và cho đổi bộ lọc.

## Bắt đầu, lưu và nộp bài

1. Học sinh chọn đề và bắt đầu. Mỗi học sinh chỉ có một lượt đang làm trên cùng một đề. Bấm bắt đầu lại sẽ mở lượt đang làm. Sau khi nộp, học sinh có thể chủ động bắt đầu lượt mới nếu đề còn mở.
2. Đồng hồ đếm ngược theo giờ máy chủ. Phiếu trả lời phân biệt câu đã làm và câu bỏ trống. Học sinh có thể gắn cờ để quay lại câu bất kỳ.
3. Trình duyệt giữ bản nháp để phục hồi sau khi tải lại trang. Giao diện cho biết **đã lưu trên thiết bị**, **đã đồng bộ** hoặc **cần thử lại**. Khi đổi tài khoản, đăng xuất hoặc nộp bài xong, bản nháp tương ứng được dọn đi.
4. Khi làm bài ở hai tab hoặc hai thiết bị, nếu thay đổi xung đột, học sinh được báo và có thể tải bản máy chủ để đối chiếu. Bản nháp trên thiết bị vẫn được giữ trong lúc đối chiếu.
5. Học sinh có thể nộp trước khi hết giờ. Nếu gửi lại sau khi bài đã chốt, hệ thống hiển thị kết quả của lượt đó. Khi hết giờ, trình duyệt tự gửi yêu cầu chốt nếu còn kết nối. Hệ thống chấm theo đáp án đã nhận và báo nếu còn đáp án chỉ lưu trên thiết bị. Học sinh đã tắt trình duyệt vẫn nhận kết quả sau đó.

Xem [cách lưu và chốt lượt](02-database.md#nhất-quán-khi-chấm-và-đồng-bộ) để biết quy tắc xử lý ở máy chủ.

## Kết quả và ôn tập

- A–D, mỗi câu một đáp án. Điểm = `10 × số đúng / tổng số câu`, làm tròn 2 chữ số theo `HALF_UP`. Sai và bỏ trống được 0 điểm. Mỗi lượt đã chốt có đúng/sai/bỏ qua và thời gian làm bài.
- Học sinh luôn thấy điểm và ba số đếm. Nếu đề bật xem đáp án, học sinh thấy lựa chọn của mình, đáp án đúng và lời giải nếu có. Nếu tắt, chỉ thấy tổng hợp. Lịch sử sắp lượt mới nhất trước và giữ từng lần thử.
- Giáo viên xem bảng điểm và thống kê đề mình tạo. Admin xem cùng thông tin cho mọi đề trong trường. Thống kê tính theo lượt đã chốt, gồm số lượt, điểm trung bình, phổ điểm theo khoảng một điểm và các câu có số lượt chọn sai nhiều nhất. Bỏ trống được đếm riêng. Chưa có lượt thì điểm trung bình để trống.
- Khi nhiều lượt cùng hết giờ, API chốt một lô trong phạm vi đang xem và báo còn chờ tổng hợp nếu chưa xử lý hết. Khi xem chi tiết một lượt đã hết giờ, kết quả của lượt đó được chốt ngay.

Xem [hạ tầng và tiêu chí kiểm tải](04-tech-stack.md#kiểm-tải-và-dung-lượng) cho bản luyện đề tại nhà.
