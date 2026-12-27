# Monitor application performance with Amazon CloudWatch Application Signals

> Nguồn: **AWS Lambda Developer Guide — Monitor application performance with Amazon CloudWatch Application Signals**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-application-signals.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Application Signals tích hợp với Lambda như thế nào](#1-application-signals-tích-hợp-với-lambda-như-thế-nào)
2. [Giá](#2-giá)
3. [Các runtime được hỗ trợ](#3-các-runtime-được-hỗ-trợ)
4. [Bật Application Signals trong Lambda console](#4-bật-application-signals-trong-lambda-console)
5. [Dùng Application Signals dashboard](#5-dùng-application-signals-dashboard)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon CloudWatch Application Signals là giải pháp giám sát hiệu năng ứng dụng (APM) cho phép developer và operator giám sát tình trạng và hiệu năng của các ứng dụng serverless xây bằng Lambda. Bạn có thể bật Application Signals chỉ với một cú nhấp từ Lambda console, và không cần thêm code instrumentation hay dependency bên ngoài nào vào Lambda Event Function. Sau khi bật Application Signals, bạn có thể xem mọi metric và trace đã thu trong CloudWatch console. Trang này mô tả cách bật và xem dữ liệu telemetry của Application Signals cho ứng dụng.

## 1. Application Signals tích hợp với Lambda như thế nào

**📘 Theo docs AWS**

Application Signals tự động instrument Lambda Event Function bằng các thư viện [AWS Distro for OpenTelemetry (ADOT)](https://aws-otel.github.io/) nâng cao, cung cấp qua một [Lambda layer](03-16-00-chapter-layers.md). Application Signals đọc dữ liệu do layer thu thập và sinh dashboard với các metric hiệu năng chính của ứng dụng.

Bạn có thể gắn layer này chỉ với một cú nhấp bằng cách [bật Application Signals](#4-bật-application-signals-trong-lambda-console) trong Lambda console. Khi bạn bật Application Signals từ console, Lambda làm những việc sau thay bạn:

- Cập nhật execution role của Event Function để có `CloudWatchLambdaApplicationSignalsExecutionRolePolicy`. [Policy này](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/CloudWatchLambdaApplicationSignalsExecutionRolePolicy.html) cấp quyền ghi vào AWS X-Ray và các CloudWatch log group dùng cho Application Signals.
- Thêm một layer vào Event Function để tự động instrument Event Function, thu dữ liệu telemetry như request, availability, latency, error và fault. Để bảo đảm Application Signals hoạt động đúng, hãy gỡ mọi code instrumentation X-Ray SDK có sẵn khỏi Event Function. Code instrumentation X-Ray SDK tùy chỉnh có thể xung đột với instrumentation do layer cung cấp.
- Thêm biến môi trường `AWS_LAMBDA_EXEC_WRAPPER` vào Event Function, và đặt giá trị là `/opt/otel-instrument`. Biến môi trường này thay đổi hành vi khởi động của Event Function để dùng Application Signals layer, và cần thiết để instrument đúng. Nếu biến môi trường này đã tồn tại, hãy bảo đảm nó được đặt đúng giá trị yêu cầu.

## 2. Giá

**📘 Theo docs AWS**

Dùng Application Signals cho Lambda Event Function có tính phí. Để biết thông tin về giá, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/).

## 3. Các runtime được hỗ trợ

**📘 Theo docs AWS**

Tích hợp Application Signals với Lambda hoạt động với các runtime sau:

- .NET 8
- Java 11
- Java 17
- Java 21
- Python 3.10
- Python 3.11
- Python 3.12
- Python 3.13
- Node.js 18.x
- Node.js 20.x
- Node.js 22.x

## 4. Bật Application Signals trong Lambda console

**📘 Theo docs AWS**

Bạn có thể bật Application Signals trên bất kỳ Lambda Event Function có sẵn nào dùng [runtime được hỗ trợ](#3-các-runtime-được-hỗ-trợ). Các bước sau mô tả cách bật Application Signals chỉ với một cú nhấp trong Lambda console.

**Để bật Application Signals trong Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function.
3. Chọn tab **Configuration**.
4. Trên menu bên trái, chọn **Monitoring and operations tools**.
5. Trên khung **Additional monitoring tools**, chọn **Edit**.
6. Trong **CloudWatch Application Signals and AWS X-Ray**, ở **Application Signals**, chọn **Enable**.
7. Chọn **Save**.

Nếu đây là lần đầu bạn bật Application Signals cho Event Function, bạn cũng phải thiết lập service discovery một lần cho Application Signals trong CloudWatch console. Sau khi hoàn tất thiết lập service discovery một lần này, Application Signals tự động phát hiện mọi Lambda Event Function khác mà bạn bật Application Signals, trên mọi Region.

> **Lưu ý**
>
> Sau khi bạn gọi Event Function đã cập nhật, có thể mất tới 10 phút để dữ liệu service bắt đầu hiện trong Application Signals dashboard trên CloudWatch console.

## 5. Dùng Application Signals dashboard

**📘 Theo docs AWS**

Sau khi bật Application Signals cho Event Function, bạn có thể trực quan hóa metric của ứng dụng trong CloudWatch console. Bạn có thể xem nhanh Application Signals dashboard tương ứng từ Lambda console bằng các bước sau:

**Để xem Application Signals dashboard của Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function.
3. Chọn tab **Monitor**.
4. Chọn nút **View Application Signals**. Nút này đưa bạn thẳng tới trang tổng quan Application Signals của service trong CloudWatch console.

Ví dụ, ảnh chụp màn hình sau hiển thị metric latency, số request, availability, fault rate và error rate của một Event Function trong khoảng thời gian 10 phút.

![Application Signals dashboard của một Lambda Event Function, hiển thị latency, request, availability, fault rate và error rate.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-application-signals-dashboard.png)

Để tận dụng tối đa tích hợp với Application Signals, bạn có thể tạo service-level objective (SLO) cho ứng dụng. Ví dụ, bạn có thể tạo SLO về latency để bảo đảm ứng dụng phản hồi nhanh request của user, và SLO về availability để theo dõi uptime. SLO có thể giúp bạn phát hiện suy giảm hiệu năng hoặc gián đoạn trước khi chúng ảnh hưởng tới user. Xem thêm [Service level objectives (SLOs)](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/CloudWatch-ServiceLevelObjectives.html) trong Amazon CloudWatch User Guide.
