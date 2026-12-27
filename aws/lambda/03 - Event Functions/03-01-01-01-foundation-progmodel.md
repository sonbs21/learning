# Understanding the Lambda programming model

> Nguồn: **AWS Lambda Developer Guide — Understanding the Lambda programming model**
> <https://docs.aws.amazon.com/lambda/latest/dg/foundation-progmodel.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Event Functions chạy tối đa 30 phút mỗi invocation. Các invocation bất đồng bộ và invocation qua event source mapping (ESM) trên Lambda Managed Instances có thể chạy tới 90 phút. Durable Functions có thể chạy tới một năm. Cả hai có chung các khái niệm cốt lõi, nhưng Durable Functions bổ sung khả năng cho các workflow chạy dài, có state.

## 1. Handler, event và context

**📘 Theo docs AWS**

Lambda cung cấp một mô hình lập trình chung cho tất cả các runtime. Mô hình này định nghĩa interface giữa code của bạn và hệ thống Lambda. Bạn cho Lambda biết điểm vào của function bằng cách định nghĩa một *handler* trong cấu hình function. Runtime truyền vào handler các object chứa *event* của invocation và *context*, chẳng hạn như tên function và request ID.

**Với Durable Functions, handler còn nhận một object DurableContext, cung cấp:**

- Khả năng checkpoint thông qua step()
- Quản lý trạng thái chờ thông qua wait() và waitForCallback()
- Tự động lưu state giữa các invocation

Khi handler xử lý xong event đầu tiên, runtime gửi cho nó event khác. Với Durable Functions, handler có thể tạm dừng thực thi giữa các bước, và Lambda tự động lưu và khôi phục state khi function chạy tiếp. Class của function được giữ trong memory, nên các client và biến khai báo bên ngoài handler method, trong *initialization code*, có thể được tái sử dụng. Để tiết kiệm thời gian xử lý ở các event sau, hãy tạo các tài nguyên dùng lại được như AWS SDK client trong lúc khởi tạo. Khi đã khởi tạo, mỗi instance của function có thể xử lý hàng nghìn request.

Function của bạn cũng có quyền truy cập bộ nhớ lưu trữ local trong thư mục `/tmp`, một cache tạm thời có thể dùng cho nhiều invocation. Xem thêm [Execution environment](03-01-01-02-lambda-runtime-environment.md).

**💡 Giải thích thêm**

- **event** là dữ liệu cần xử lý. **context** là thông tin về chính lần gọi đó, như tên function và request ID.
- Code **bên ngoài** handler chạy lúc khởi tạo và kết quả được dùng lại. Code **bên trong** handler chạy lại ở mỗi event. Vì vậy docs khuyên tạo SDK client ở bên ngoài.

## 2. Tracing và logging

**📘 Theo docs AWS**

Khi [AWS X-Ray tracing](03-10-04-services-xray.md) được bật, runtime ghi lại các subsegment riêng cho phần khởi tạo và phần thực thi.

Runtime thu lại log output của function và gửi tới Amazon CloudWatch Logs. Ngoài output của function, runtime còn ghi log khi invocation bắt đầu và kết thúc. Trong đó có một report log chứa request ID, billed duration (thời lượng tính tiền), initialization duration và các chi tiết khác. Nếu function ném lỗi, runtime trả lỗi đó về cho bên gọi (invoker).

> **Lưu ý**
>
> Logging chịu các [quota của CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/cloudwatch_limits_cwl.html). Dữ liệu log có thể bị mất do throttling, hoặc trong một số trường hợp, khi một instance của function bị dừng.

**Những khác biệt chính của Durable Functions:**

- State được tự động lưu giữa các bước
- Function có thể tạm dừng thực thi mà không tiêu tốn tài nguyên
- Các bước tự động được thử lại khi lỗi
- Tiến độ được theo dõi qua các checkpoint

## 3. Scaling và ảnh hưởng tới kiến trúc

**📘 Theo docs AWS**

Lambda scale function của bạn bằng cách chạy thêm các instance khi nhu cầu tăng, và dừng bớt instance khi nhu cầu giảm. Mô hình này dẫn tới những khác biệt trong kiến trúc ứng dụng, chẳng hạn:

- Trừ khi có ghi chú khác, các request đến có thể được xử lý không theo thứ tự hoặc đồng thời.
- Đừng dựa vào việc các instance của function sẽ sống lâu; hãy lưu state của ứng dụng ở nơi khác.
- Dùng local storage và các object cấp class để tăng hiệu năng, nhưng giữ kích thước deployment package và lượng dữ liệu truyền vào execution environment ở mức tối thiểu.

Để làm quen thực hành với mô hình lập trình trong ngôn ngữ bạn thích, xem các chương sau:

- [Building Lambda Event Functions with Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-nodejs.html)
- [Building Lambda Event Functions with Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-python.html)
- [Building Lambda Event Functions with Ruby](https://docs.aws.amazon.com/lambda/latest/dg/lambda-ruby.html)
- [Building Lambda Event Functions with Java](03-04-05-00-lambda-java.md)
- [Building Lambda Event Functions with Go](https://docs.aws.amazon.com/lambda/latest/dg/lambda-golang.html)
- [Building Lambda Event Functions with C#](https://docs.aws.amazon.com/lambda/latest/dg/lambda-csharp.html)
- [Building Lambda Event Functions with PowerShell](https://docs.aws.amazon.com/lambda/latest/dg/lambda-powershell.html)

**💡 Giải thích thêm**

Hai ý dễ bị hiểu là mâu thuẫn: docs vừa khuyên **tái sử dụng** object trong memory, vừa khuyên **không dựa vào** việc instance sống lâu. Thực ra chúng bổ sung cho nhau: dùng object trong memory và `/tmp` để chạy **nhanh hơn**, nhưng dữ liệu nào mất đi sẽ làm **sai** kết quả thì phải lưu ở nơi khác.
