# Getting started with example applications and patterns

> Nguồn: **AWS Lambda Developer Guide — Getting started with example applications and patterns**
> <https://docs.aws.amazon.com/lambda/latest/dg/example-apps.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng các tài nguyên sau để nhanh chóng tạo và deploy những ứng dụng serverless triển khai một số use case phổ biến của Lambda. Với mỗi ứng dụng ví dụ, chúng tôi cung cấp hướng dẫn để tạo và cấu hình tài nguyên thủ công bằng AWS Management Console, hoặc dùng AWS Serverless Application Model để deploy tài nguyên bằng IaC. Làm theo hướng dẫn console để hiểu thêm về cách cấu hình từng tài nguyên AWS, hoặc dùng AWS SAM để deploy tài nguyên nhanh như cách bạn làm trong môi trường production.

## 1. Xử lý file

**📘 Theo docs AWS**

- **[PDF Encryption Application](https://docs.aws.amazon.com/lambda/latest/dg/file-processing-app.html)**: Tạo ứng dụng serverless mã hóa file PDF khi chúng được upload lên một Amazon Simple Storage Service bucket và lưu chúng vào bucket khác. Ứng dụng này hữu ích để bảo vệ tài liệu nhạy cảm ngay khi upload.
- **[Image Analysis Application](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-example-s3.html)**: Tạo ứng dụng serverless trích xuất văn bản từ ảnh bằng Amazon Rekognition, hữu ích cho việc xử lý tài liệu, kiểm duyệt nội dung và phân tích ảnh tự động.

## 2. Tích hợp database

**📘 Theo docs AWS**

- **[Queue-to-Database Application](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-lambda-tutorial.html)**: Tạo ứng dụng serverless ghi message từ queue vào database Amazon RDS, hữu ích cho việc xử lý đăng ký người dùng và đơn hàng gửi lên.
- **[Database Event Handler](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-example-ddb.html)**: Tạo ứng dụng serverless phản hồi các thay đổi trong bảng Amazon DynamoDB, hữu ích cho audit log, nhân bản dữ liệu và workflow tự động.

## 3. Tác vụ theo lịch

**📘 Theo docs AWS**

- **[Database Maintenance Application](https://docs.aws.amazon.com/lambda/latest/dg/scheduled-task-app.html)**: Tạo ứng dụng serverless tự động xóa các mục cũ hơn 12 tháng khỏi một bảng Amazon DynamoDB theo lịch cron. Ứng dụng này hữu ích cho việc bảo trì database tự động và quản lý vòng đời dữ liệu.
- **[Create an EventBridge Scheduler schedule for Lambda functions](03-11-09-with-eventbridge-scheduler.md)**: Dùng EventBridge Scheduler để gọi Lambda function theo lịch một lần hoặc lặp lại. EventBridge Scheduler hỗ trợ biểu thức cron và rate, khung thời gian linh hoạt, retry policy và dead-letter queue. Bạn có thể tạo lịch trực tiếp từ Lambda console bằng luồng Add trigger, hoặc từ EventBridge Scheduler console.

## 4. Tài nguyên bổ sung

**📘 Theo docs AWS**

Dùng các tài nguyên sau để tìm hiểu thêm về Lambda và phát triển ứng dụng serverless:

- **[Serverless Land](https://serverlessland.com/)**: thư viện các pattern dùng ngay để xây dựng ứng dụng serverless. Nó giúp developer tạo ứng dụng nhanh hơn bằng các dịch vụ AWS như Lambda, API Gateway và EventBridge. Trang này cung cấp giải pháp dựng sẵn và best practice, giúp phát triển hệ thống serverless dễ hơn.
- **[Lambda sample applications](03-20-lambda-samples.md)**: Các ứng dụng có trong GitHub repository của guide này. Các mẫu này minh họa cách dùng nhiều ngôn ngữ và dịch vụ AWS khác nhau. Mỗi ứng dụng mẫu có script để deploy và dọn dẹp dễ dàng, cùng các tài nguyên hỗ trợ.
- **[Code examples for Lambda using AWS SDKs](https://docs.aws.amazon.com/lambda/latest/dg/service_code_examples.html)**: Các ví dụ cho thấy cách dùng Lambda với AWS SDK. Chúng gồm phần cơ bản, action, scenario và đóng góp từ cộng đồng AWS. Các ví dụ bao quát những thao tác thiết yếu, từng hàm riêng lẻ của dịch vụ, và các tác vụ cụ thể dùng nhiều function hoặc nhiều dịch vụ AWS.
