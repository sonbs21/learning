# Running code with Lambda

> Nguồn: **AWS Lambda Developer Guide — Running code with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/concepts-how-lambda-runs-code.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi viết Lambda function, bạn đang tạo code chạy trong một môi trường serverless đặc thù. Để hiểu Lambda thực sự chạy code của bạn ra sao, cần nắm hai khía cạnh chính: [mô hình lập trình (programming model)](03-01-01-01-foundation-progmodel.md), định nghĩa cách code của bạn tương tác với Lambda, và vòng đời của execution environment, quyết định cách Lambda quản lý môi trường chạy của code.

## 1. Mô hình lập trình của Lambda

**📘 Theo docs AWS**

Mô hình lập trình đóng vai trò như một bộ quy tắc chung về cách Lambda làm việc với code của bạn, bất kể bạn viết bằng Python, Java hay ngôn ngữ được hỗ trợ nào khác. Mô hình lập trình bao gồm runtime và handler.

**Với function không dùng durable execution:**

1. Lambda nhận một event.
2. Lambda dùng runtime để chuẩn bị event ở định dạng mà code của bạn dùng được.
3. Runtime gửi event đã định dạng tới handler.
4. Handler xử lý event bằng code bạn đã viết.

Phần thiết yếu của mô hình này là *handler*, nơi Lambda gửi event tới để code của bạn xử lý. Hãy coi nó như điểm vào của code. Khi nhận được event, Lambda truyền event này cùng một số thông tin context cho handler. Handler sau đó chạy code của bạn để xử lý event — ví dụ, đọc một file khi nó được upload lên Amazon S3, phân tích một ảnh, hoặc cập nhật database. Khi code xử lý xong một event, handler sẵn sàng xử lý event tiếp theo.

## 2. Mô hình thực thi của Lambda

**📘 Theo docs AWS**

Trong khi mô hình lập trình định nghĩa cách Lambda tương tác với code của bạn, execution environment là nơi Lambda thực sự chạy function — một không gian compute an toàn, cô lập, được tạo riêng cho function của bạn.

**Mỗi environment đi theo một vòng đời:**

1. **Initialization:** Thiết lập môi trường và nạp code
2. **Invocation:** Một lần thực thi code của function
3. **Shutdown:** Dọn dẹp môi trường

Môi trường này xử lý các khía cạnh quan trọng của việc chạy function. Nó cung cấp cho function memory và thư mục `/tmp` để lưu trữ tạm thời.

**💡 Giải thích thêm**

- **Programming model** trả lời "code của tôi **nói chuyện** với Lambda thế nào?" (runtime + handler).
- **Execution model** trả lời "code của tôi **chạy ở đâu**, sống bao lâu?" (Initialization → Invocation → Shutdown).
