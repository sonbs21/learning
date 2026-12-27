# Response streaming for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Response streaming for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-response-streaming.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giới hạn băng thông của response streaming](#1-giới-hạn-băng-thông-của-response-streaming)
2. [Tính tương thích của VPC với response streaming](#2-tính-tương-thích-của-vpc-với-response-streaming)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda function có thể stream response payload về client một cách tự nhiên qua [Lambda function URL](03-08-09-00-urls-configuration.md) hoặc bằng API [InvokeWithResponseStream](https://docs.aws.amazon.com/lambda/latest/api/API_InvokeWithResponseStream.html) (qua AWS SDK hoặc gọi API trực tiếp). Lambda function cũng có thể stream response payload qua [Amazon API Gateway proxy integration](https://docs.aws.amazon.com/apigateway/latest/developerguide/response-transfer-mode-lambda.html), dùng API [InvokeWithResponseStream](https://docs.aws.amazon.com/lambda/latest/api/API_InvokeWithResponseStream.html) để gọi function. Response streaming có lợi cho các ứng dụng nhạy cảm với độ trễ vì cải thiện time to first byte (TTFB). Lý do là bạn có thể gửi từng phần response về client ngay khi có. Ngoài ra, function dùng response streaming có thể trả về payload tới 200 MB, so với tối đa 6 MB của buffered response.

Stream response cũng nghĩa là function không cần chứa toàn bộ response trong bộ nhớ. Với response rất lớn, việc này có thể giảm lượng memory bạn cần cấu hình cho function. Để giúp chọn giữa function URL và API Gateway cho trường hợp của bạn, xem [Select a method to invoke your Lambda Event Function using an HTTP request](03-08-09-04-furls-http-invoke-decision.md).

> **Lưu ý**
>
> Lambda response streaming chưa có ở mọi AWS Region. Để biết tính năng có ở Region nào, xem [AWS Capabilities by Region](https://builder.aws.com/build/capabilities) của Builder Center.

Tốc độ Lambda stream response phụ thuộc vào kích thước response. Tốc độ stream cho 6 MB đầu tiên của response không bị giới hạn. Với response lớn hơn 6 MB, phần còn lại chịu một giới hạn băng thông. Để biết thêm về băng thông streaming, xem [mục 1](#1-giới-hạn-băng-thông-của-response-streaming).

Streaming response có phát sinh chi phí, và response đang stream không bị gián đoạn hoặc dừng khi kết nối của client gọi bị đứt. Khách hàng bị tính phí cho toàn bộ function duration, nên cần thận trọng khi cấu hình function timeout dài.

Lambda hỗ trợ response streaming trên các Node.js managed runtime. Với các ngôn ngữ khác, gồm cả Python, bạn có thể [dùng custom runtime với tích hợp Runtime API tùy chỉnh](03-06-01-03-00-runtimes-custom.md) để stream response, hoặc dùng [Lambda Web Adapter](https://github.com/awslabs/aws-lambda-web-adapter).

> **Lưu ý**
>
> Khi test function qua Lambda console, bạn sẽ luôn thấy response ở dạng buffered.

Để tìm hiểu cách viết function streaming, xem [Writing response streaming-enabled Lambda functions](03-07-17-01-config-rs-write-functions.md). Để gọi function streaming qua function URL, xem [Invoking a response streaming enabled function using Lambda function URLs](03-07-17-02-config-rs-invoke-furls.md). Để xem hướng dẫn từng bước, xem [Tutorial: Creating a response streaming Lambda function with a function URL](03-07-17-03-response-streaming-tutorial.md).

**💡 Giải thích thêm**

| | Buffered | Streaming |
| --- | --- | --- |
| Client nhận dữ liệu | Khi payload hoàn chỉnh | Từng phần, ngay khi có |
| Payload tối đa | 6 MB | 200 MB |
| Function phải giữ cả response trong bộ nhớ | Có | Không |

**Với Java:** managed runtime của Java không có response streaming sẵn. Theo trang này, bạn cần custom runtime hoặc Lambda Web Adapter. Vì vậy code trong hai trang con [viết function](03-07-17-01-config-rs-write-functions.md) và [tutorial](03-07-17-03-response-streaming-tutorial.md) đều là Node.js.

## 1. Giới hạn băng thông của response streaming

**📘 Theo docs AWS**

6 MB đầu tiên của response payload của function có băng thông không giới hạn. Sau đợt bùng nổ ban đầu này, Lambda stream response ở tốc độ tối đa 2 MBps. Nếu response của function không bao giờ vượt 6 MB, giới hạn băng thông này không bao giờ áp dụng.

> **Lưu ý**
>
> Giới hạn băng thông chỉ áp dụng cho response payload của function, không áp dụng cho truy cập mạng của function.

Tốc độ của phần băng thông không giới hạn thay đổi tùy nhiều yếu tố, gồm tốc độ xử lý của function. Thông thường bạn có thể kỳ vọng tốc độ cao hơn 2 MBps cho 6 MB đầu tiên của response. Nếu function stream response tới đích ngoài AWS, tốc độ stream cũng phụ thuộc vào tốc độ kết nối internet bên ngoài.

## 2. Tính tương thích của VPC với response streaming

**📘 Theo docs AWS**

Khi dùng Lambda function trong môi trường VPC, có các điểm quan trọng cần cân nhắc với response streaming:

- Lambda function URL không hỗ trợ response streaming trong môi trường VPC.
- Bạn có thể dùng response streaming trong VPC bằng cách gọi Lambda function qua AWS SDK với API `InvokeWithResponseStream`. Việc này cần thiết lập các VPC endpoint phù hợp cho Lambda.
- Với môi trường VPC, bạn cần tạo một interface VPC endpoint cho Lambda để tài nguyên trong VPC giao tiếp được với dịch vụ Lambda.

Một kiến trúc điển hình cho response streaming trong VPC có thể gồm:

```
Client in VPC -> Interface VPC endpoint for Lambda -> Lambda function -> Response streaming back through the same path
```
