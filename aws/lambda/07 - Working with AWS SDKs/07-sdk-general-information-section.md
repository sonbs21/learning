# Using Lambda with an AWS SDK

> Nguồn: **AWS Lambda Developer Guide — Using Lambda with an AWS SDK**
> <https://docs.aws.amazon.com/lambda/latest/dg/sdk-general-information-section.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các dòng của những ngôn ngữ khác trong bảng SDK (C++, Go, JavaScript, Kotlin, .NET, PHP, PowerShell, Python, Ruby, Rust, SAP ABAP, Swift). Chỉ giữ AWS CLI và Java.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Các AWS software development kit (SDK) có sẵn cho nhiều ngôn ngữ lập trình phổ biến. Mỗi SDK cung cấp một API, các ví dụ code và tài liệu, giúp lập trình viên dễ xây dựng ứng dụng bằng ngôn ngữ họ ưa thích hơn.

| Tài liệu SDK | Ví dụ code |
| --- | --- |
| [AWS CLI](https://docs.aws.amazon.com/cli) | [AWS CLI code examples](https://docs.aws.amazon.com/code-library/latest/ug/cli_2_code_examples.html) |
| [AWS SDK for Java](https://docs.aws.amazon.com/sdk-for-java) | [AWS SDK for Java code examples](https://github.com/awsdocs/aws-doc-sdk-examples/tree/main/javav2) |

Để xem các ví dụ riêng cho Lambda, xem [Code examples for Lambda using AWS SDKs](https://docs.aws.amazon.com/lambda/latest/dg/service_code_examples.html).

**Tính sẵn có của ví dụ**

Không tìm thấy thứ bạn cần? Yêu cầu một ví dụ code bằng link **Provide feedback** ở cuối trang này.

**💡 Giải thích thêm**

Với Java, có hai nhóm thư viện dễ nhầm với nhau:

| | AWS SDK for Java 2.x | Thư viện Lambda cho Java |
| --- | --- | --- |
| Maven `groupId` | `software.amazon.awssdk` | `com.amazonaws` |
| Ví dụ artifact | `lambda`, `s3`, `dynamodb` | `aws-lambda-java-core`, `aws-lambda-java-events` |
| Dùng để | **Gọi** dịch vụ AWS từ code Java | **Viết** handler chạy trong Lambda |

Function chỉ xử lý dữ liệu rồi trả kết quả thì không cần SDK. Function đọc S3 hoặc ghi DynamoDB thì cần thêm module SDK tương ứng. Nên thêm từng module riêng thay vì cả bộ SDK, để gói deploy nhỏ hơn.

Link **Provide feedback** nằm trên trang gốc của AWS, không có trong bản dịch này.
