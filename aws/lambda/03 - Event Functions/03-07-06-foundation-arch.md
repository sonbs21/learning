# Selecting and configuring an instruction set architecture for your Lambda function

> Nguồn: **AWS Lambda Developer Guide — Selecting and configuring an instruction set architecture for your Lambda function**
> <https://docs.aws.amazon.com/lambda/latest/dg/foundation-arch.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ưu điểm của kiến trúc arm64](#1-ưu-điểm-của-kiến-trúc-arm64)
2. [Yêu cầu để chuyển sang kiến trúc arm64](#2-yêu-cầu-để-chuyển-sang-kiến-trúc-arm64)
3. [Tính tương thích của code function với kiến trúc arm64](#3-tính-tương-thích-của-code-function-với-kiến-trúc-arm64)
4. [Cách chuyển sang kiến trúc arm64](#4-cách-chuyển-sang-kiến-trúc-arm64)
5. [Cấu hình instruction set architecture](#5-cấu-hình-instruction-set-architecture)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Instruction set architecture* của một Lambda function quyết định loại bộ xử lý mà Lambda dùng để chạy function. Lambda cho bạn chọn giữa các instruction set architecture sau:

- arm64 – Kiến trúc ARM 64-bit, cho bộ xử lý AWS Graviton.
- x86\_64 – Kiến trúc x86 64-bit, cho bộ xử lý dựa trên x86.

> **Lưu ý**
>
> Kiến trúc arm64 có ở hầu hết AWS Region. Xem thêm [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/#aws-element-9ccd9262-b656-4d9c-8a72-34ee6b662135). Trong bảng giá memory, chọn tab **Arm Price**, rồi mở danh sách thả xuống **Region** để xem AWS Region nào hỗ trợ arm64 với Lambda.
>
> Để xem ví dụ về cách tạo function với kiến trúc arm64, xem [AWS Lambda Functions Powered by AWS Graviton2 Processor](https://aws.amazon.com/blogs/aws/aws-lambda-functions-powered-by-aws-graviton2-processor-run-your-functions-on-arm-and-get-up-to-34-better-price-performance/).

## 1. Ưu điểm của kiến trúc arm64

**📘 Theo docs AWS**

Lambda function dùng kiến trúc arm64 (bộ xử lý AWS Graviton) có thể đạt giá và hiệu năng tốt hơn đáng kể so với function tương đương chạy trên kiến trúc x86\_64. Cân nhắc dùng arm64 cho các ứng dụng nặng về tính toán như high-performance computing, mã hóa video và mô phỏng.

Lambda quản lý phần cứng bên dưới và không đảm bảo một thế hệ bộ xử lý cụ thể: function của bạn có thể chạy trên các thế hệ khác nhau của bộ xử lý Graviton tùy phần cứng có sẵn ở Region. Code của bạn không nhắm tới một chipset cụ thể; nó chỉ cần tương thích với kiến trúc arm64 (AArch64). Mọi thế hệ Graviton đều có các lợi ích sau so với x86\_64:

- L2 cache trên mỗi vCPU lớn hơn, giúp giảm thời gian đọc bộ nhớ và cải thiện độ trễ cho web và mobile backend, microservice và hệ thống xử lý dữ liệu.
- Hiệu năng mã hóa tốt hơn nhờ các phần mở rộng mật mã của Arm.
- Hỗ trợ các instruction set giúp giảm độ trễ của machine learning inference trên CPU.

Xem thêm [AWS Graviton processors](https://aws.amazon.com/ec2/graviton).

## 2. Yêu cầu để chuyển sang kiến trúc arm64

**📘 Theo docs AWS**

Khi chọn một Lambda function để chuyển sang kiến trúc arm64, để việc chuyển đổi suôn sẻ, đảm bảo function đáp ứng các yêu cầu sau:

- Deployment package chỉ chứa thành phần mã nguồn mở và source code do bạn kiểm soát, để bạn có thể thực hiện các cập nhật cần thiết cho việc chuyển đổi.
- Nếu code function có dependency bên thứ ba, mỗi thư viện hoặc package đều có phiên bản arm64.

## 3. Tính tương thích của code function với kiến trúc arm64

**📘 Theo docs AWS**

Code của Lambda function phải tương thích với instruction set architecture của function. Trước khi chuyển function sang kiến trúc arm64, lưu ý các điểm sau về code function hiện tại:

- Nếu bạn thêm code function bằng code editor nhúng sẵn, code của bạn có lẽ chạy được trên cả hai kiến trúc mà không cần sửa.
- Nếu bạn đã upload code function, bạn phải upload code mới tương thích với kiến trúc đích.
- Nếu function dùng layer, bạn phải [kiểm tra từng layer](03-16-04-adding-layers.md) để đảm bảo nó tương thích với kiến trúc mới. Nếu một layer không tương thích, sửa function để thay layer version hiện tại bằng một layer version tương thích.
- Nếu function dùng Lambda extension, bạn phải kiểm tra từng extension để đảm bảo nó tương thích với kiến trúc mới.
- Nếu function dùng deployment package loại container image, bạn phải tạo container image mới tương thích với kiến trúc của function.

## 4. Cách chuyển sang kiến trúc arm64

**📘 Theo docs AWS**

Để chuyển một Lambda function sang kiến trúc arm64, chúng tôi khuyến nghị làm theo các bước sau:

1. Lập danh sách dependency của ứng dụng hoặc workload. Các dependency phổ biến gồm:
   - Mọi thư viện và package mà function dùng.
   - Các công cụ bạn dùng để build, deploy và test function, như trình biên dịch, test suite, pipeline continuous integration và continuous delivery (CI/CD), công cụ provisioning và script.
   - Các Lambda extension và công cụ bên thứ ba bạn dùng để giám sát function trong production.
2. Với từng dependency, kiểm tra phiên bản, rồi kiểm tra xem có phiên bản arm64 không.
3. Xây dựng một môi trường để chuyển đổi ứng dụng.
4. Bootstrap ứng dụng.
5. Test và debug ứng dụng.
6. Test hiệu năng của function arm64. So sánh hiệu năng với bản x86\_64.
7. Cập nhật infrastructure pipeline để hỗ trợ Lambda function arm64.
8. Đưa deployment lên production theo giai đoạn.

   Ví dụ, dùng [alias routing configuration](03-07-14-02-configuring-alias-routing.md) để chia traffic giữa bản x86 và bản arm64 của function, rồi so sánh hiệu năng và độ trễ.

Để biết thêm về cách tạo môi trường code cho kiến trúc arm64, gồm thông tin riêng cho Java, Go, .NET và Python, xem GitHub repository [Getting started with AWS Graviton](https://github.com/aws/aws-graviton-getting-started).

## 5. Cấu hình instruction set architecture

**📘 Theo docs AWS**

Bạn có thể cấu hình instruction set architecture cho Lambda function mới và hiện có bằng Lambda console, AWS SDK, AWS Command Line Interface (AWS CLI) hoặc CloudFormation. Làm theo các bước sau để đổi instruction set architecture của một Lambda function hiện có từ console.

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function mà bạn muốn cấu hình instruction set architecture.
3. Trên tab chính **Code**, ở mục **Runtime settings**, chọn **Edit**.
4. Dưới **Architecture**, chọn instruction set architecture mà bạn muốn function dùng.
5. Chọn **Save**.
