# Powertools for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Powertools for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/powertools-for-lambda.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** link tài liệu Powertools của Python, TypeScript và .NET.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lợi ích chính của Powertools for AWS](#1-lợi-ích-chính-của-powertools-for-aws)
2. [Tích hợp Powertools với AWS](#2-tích-hợp-powertools-với-aws)
3. [Các bước tiếp theo](#3-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Powertools for AWS Lambda (còn gọi là Powertools for AWS) cung cấp các hàm tiện ích, decorator và middleware xử lý các tác vụ Lambda thường gặp như structured logging, tracing, thu thập metric và kiểm tra đầu vào. Dùng Powertools for AWS Lambda để hiện thực các thực hành tốt nhất về serverless và đẩy nhanh việc phát triển trên nhiều Lambda Event Function. Việc này đơn giản hóa các tác vụ phát triển thường gặp trong Lambda function.

## 1. Lợi ích chính của Powertools for AWS

**📘 Theo docs AWS**

Dù có thể phát triển Lambda mà không cần Powertools for AWS, việc dùng nó mang lại một số lợi thế:

- Khả năng quan sát dựng sẵn: Structured logging, tracing và custom metric
- Quản lý secret: Lấy parameter, xử lý secret và idempotency
- Cải tiến dần dần: Chọn các tiện ích phù hợp nhất với nhu cầu của bạn
- Phát triển nhanh hơn: Parse event, kiểm tra dữ liệu và xử lý batch
- Thực hành tốt nhất: Hiện thực các mẫu serverless của AWS Well-Architected

## 2. Tích hợp Powertools với AWS

**📘 Theo docs AWS**

Powertools for AWS giúp bạn xây dựng ứng dụng serverless sẵn sàng cho production với ít code tùy chỉnh hơn. Có sẵn cho Python, TypeScript/Node.js, .NET và Java, Powertools for AWS có thể được đưa vào qua Lambda layer, hoặc bằng trình quản lý package của ngôn ngữ. Mỗi bản hiện thực theo ngôn ngữ cung cấp các tính năng cốt lõi như structured logging, tracing, thu thập metric và xử lý event, trong khi vẫn giữ phong cách tự nhiên của từng ngôn ngữ lập trình. Các bản hiện thực này được bổ sung bằng các thành phần chuyên biệt để tích hợp AWS service, hỗ trợ lấy parameter, xử lý batch và xử lý API, cùng các thực hành tốt nhất như truyền correlation ID, xử lý lỗi và các mẫu idempotency. Kết hợp lại, các tính năng này cho phép lập trình viên xây dựng ứng dụng serverless vững chắc, dễ bảo trì trong khi giảm lượng code tùy chỉnh.

- [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java/latest/)

**💡 Giải thích thêm**

Với Java, bạn thêm từng module Powertools cần dùng vào `pom.xml` hoặc `build.gradle`. Nên bắt đầu theo thứ tự:

| Module | Khi nào cần |
| --- | --- |
| Logging | Gần như luôn luôn: log JSON kèm sẵn request ID |
| Metrics | Khi cần đo chỉ số nghiệp vụ, như số đơn hàng |
| Idempotency | Khi xử lý trùng gây hại, như thanh toán |
| Batch | Khi đọc từ SQS, Kinesis hoặc DynamoDB Streams |

## 3. Các bước tiếp theo

**📘 Theo docs AWS**

Để tìm hiểu thêm về cách làm việc với Powertools for AWS, xem các tài nguyên sau:

- [Powertools for AWS Lambda workshop](https://catalog.workshops.aws/powertools-for-aws-lambda)
- [Serverless patterns that use Powertools for AWS](https://serverlessland.com/search?search=powertools)
- [AWS well-architected serverless lens](https://docs.aws.amazon.com/wellarchitected/latest/serverless-applications-lens/welcome.html)
- [Building Serverless APIs with Powertools for AWS Lambda](https://catalog.workshops.aws/powertools-for-aws-lambda-event-handler)
