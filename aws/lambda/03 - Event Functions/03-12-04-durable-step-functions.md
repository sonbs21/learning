# Durable functions or Step Functions

> Nguồn: **AWS Lambda Developer Guide — Durable functions or Step Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-step-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng durable functions](#1-khi-nào-dùng-durable-functions)
2. [Khi nào dùng Step Functions](#2-khi-nào-dùng-step-functions)
3. [Khung ra quyết định](#3-khung-ra-quyết-định)
4. [So sánh tính năng](#4-so-sánh-tính-năng)
5. [Kiến trúc kết hợp](#5-kiến-trúc-kết-hợp)
6. [Cân nhắc khi chuyển đổi](#6-cân-nhắc-khi-chuyển-đổi)
7. [Tài nguyên liên quan](#7-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Cả Lambda durable functions và AWS Step Functions đều cho phép điều phối workflow một cách đáng tin cậy, với việc quản lý trạng thái và phục hồi sau lỗi tự động. Chúng phục vụ các sở thích lập trình và kiểu kiến trúc khác nhau. Durable functions được tối ưu cho việc phát triển ứng dụng bên trong Lambda, còn Step Functions được xây dựng để điều phối workflow qua nhiều AWS service.

## 1. Khi nào dùng durable functions

**📘 Theo docs AWS**

Dùng durable functions khi:

- Nhóm của bạn thích các ngôn ngữ lập trình thông thường và công cụ phát triển quen thuộc
- Logic ứng dụng của bạn chủ yếu nằm trong Lambda function
- Bạn muốn kiểm soát chi tiết trạng thái execution bằng code
- Bạn đang xây dựng ứng dụng lấy Lambda làm trung tâm, với workflow gắn chặt vào business logic
- Bạn muốn lặp lại nhanh mà không phải chuyển qua lại giữa code và công cụ thiết kế trực quan/JSON

## 2. Khi nào dùng Step Functions

**📘 Theo docs AWS**

Dùng Step Functions khi:

- Bạn cần biểu diễn workflow trực quan để nhiều nhóm cùng nhìn thấy
- Bạn đang điều phối nhiều AWS service và muốn có tích hợp sẵn mà không cần viết code SDK riêng
- Bạn cần hạ tầng không phải bảo trì (không vá lỗi, không cập nhật runtime)
- Những người liên quan không thuộc khối kỹ thuật cần hiểu và xác nhận logic của workflow

## 3. Khung ra quyết định

**📘 Theo docs AWS**

Dùng các câu hỏi sau để xác định service nào hợp với use case của bạn:

- **Trọng tâm chính của bạn là gì?** Phát triển ứng dụng trong Lambda → durable functions. Điều phối workflow trên toàn AWS → Step Functions.
- **Bạn thích mô hình lập trình nào?** Ngôn ngữ lập trình thông thường → durable functions. DSL dạng đồ thị hoặc công cụ thiết kế trực quan → Step Functions.
- **Có bao nhiêu AWS service tham gia?** Chủ yếu là Lambda → durable functions. Nhiều AWS service → Step Functions.
- **Bạn dùng công cụ phát triển nào?** Trải nghiệm phát triển của Lambda, IDE với LLM agent, framework unit test riêng của ngôn ngữ, AWS SAM, AWS CDK, AWS Toolkit → durable functions. Công cụ dựng workflow trực quan, AWS CDK để mô hình hóa workflow → Step Functions.
- **Ai quản lý hạ tầng?** Muốn linh hoạt trong Lambda → durable functions. Muốn được quản lý hoàn toàn, không cần bảo trì → Step Functions.

## 4. So sánh tính năng

**📘 Theo docs AWS**

Bảng sau so sánh các tính năng chính giữa Step Functions và Lambda durable functions:

| Tính năng | AWS Step Functions | Lambda durable functions |
| --- | --- | --- |
| Trọng tâm chính | Điều phối workflow trên toàn AWS | Phát triển ứng dụng trong Lambda |
| Loại service | Service workflow độc lập, chuyên dụng | Chạy bên trong Lambda |
| Mô hình lập trình | Dạng đồ thị, Amazon States Language DSL hoặc AWS CDK | Ngôn ngữ lập trình thông thường (JavaScript/TypeScript, Python) |
| Công cụ phát triển | Công cụ dựng trực quan trong Console / IDE extension AWS Toolkit, AWS CDK | Trải nghiệm phát triển Lambda trong IDE và LLM agent, framework unit test, AWS SAM, IDE extension AWS Toolkit |
| Tích hợp | Hơn 220 AWS service, 16 nghìn API | Phần mở rộng của mô hình lập trình hướng event của Lambda (các event source) |
| Quản lý | Quản lý hoàn toàn, không phụ thuộc runtime, không cần bảo trì (không vá lỗi, không cập nhật runtime) | Được quản lý trong môi trường Lambda |
| Phù hợp nhất cho | Tự động hóa quy trình nghiệp vụ và IT, xử lý dữ liệu, AI workflow | Giao dịch phân tán, logic ứng dụng có trạng thái, điều phối function, xử lý dữ liệu, AI workflow |

**💡 Giải thích thêm**

Ô "mô hình lập trình" chỉ nêu JavaScript/TypeScript và Python, nhưng trang [Lambda durable functions](03-12-00-durable-functions.md) ghi SDK có cả cho Java, Go, Rust và C#. Vì vậy Java vẫn dùng durable functions được.

## 5. Kiến trúc kết hợp

**📘 Theo docs AWS**

Nhiều ứng dụng hưởng lợi từ việc dùng cả hai service. Một pattern phổ biến là dùng durable functions cho logic ở mức ứng dụng bên trong Lambda, còn Step Functions phối hợp các workflow cấp cao qua nhiều AWS service ngoài Lambda function.

## 6. Cân nhắc khi chuyển đổi

**📘 Theo docs AWS**

**Bắt đầu đơn giản, tiến tới phức tạp:** Bắt đầu với durable functions cho các workflow lấy Lambda làm trung tâm. Thêm Step Functions khi bạn cần điều phối nhiều service hoặc thiết kế workflow trực quan.

**Người đang dùng Step Functions:** Giữ Step Functions cho các workflow liên service đã ổn định. Cân nhắc durable functions cho logic ứng dụng Lambda mới cần độ tin cậy.

## 7. Tài nguyên liên quan

**📘 Theo docs AWS**

- [Lambda durable functions](03-12-00-durable-functions.md)
- [Orchestrating Lambda functions with Step Functions](03-11-18-with-step-functions.md)
- [Getting started with durable functions](03-12-02-00-durable-getting-started.md)
