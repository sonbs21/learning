# Java sample applications for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Java sample applications for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-samples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

**📘 Theo docs AWS**

GitHub repository của guide này cung cấp các ứng dụng mẫu minh họa cách dùng Java trong AWS Lambda. Mỗi ứng dụng mẫu có script để deploy và dọn dẹp dễ dàng, một CloudFormation template và các tài nguyên hỗ trợ.

**Các ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một input event object tự tạo, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Tập hợp các Java function tối giản, có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Tập hợp các Java function chứa code khung cho việc xử lý event từ nhiều dịch vụ như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](03-04-05-02-java-package.md) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý notification event từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách biệt khỏi code function chính.

**Chạy các Java framework phổ biến trên Lambda**

- [spring-cloud-function-samples](https://github.com/spring-cloud/spring-cloud-function/tree/3.2.x/spring-cloud-function-samples/function-sample-aws) – Ví dụ từ Spring, cho thấy cách dùng framework [Spring Cloud Function](https://spring.io/projects/spring-cloud-function) để tạo AWS Lambda Event Function.
- [Serverless Spring Boot Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/springboot) – Ví dụ cho thấy cách thiết lập một ứng dụng Spring Boot điển hình trong Java managed runtime, có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime.
- [Serverless Micronaut Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/micronaut) – Ví dụ cho thấy cách dùng Micronaut trong Java managed runtime, có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime. Tìm hiểu thêm trong [Micronaut/Lambda guides](https://guides.micronaut.io/latest/tag-lambda.html).
- [Serverless Quarkus Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/quarkus) – Ví dụ cho thấy cách dùng Quarkus trong Java managed runtime, có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime. Tìm hiểu thêm trong [Quarkus/Lambda guide](https://quarkus.io/guides/aws-lambda) và [Quarkus/SnapStart guide](https://quarkus.io/guides/aws-lambda-snapstart).

Nếu bạn mới làm quen với Lambda Event Function bằng Java, hãy bắt đầu với các ví dụ `java-basic`. Để bắt đầu với các event source của Lambda, xem các ví dụ `java-events`. Cả hai bộ ví dụ này đều cho thấy cách dùng các thư viện Java của Lambda, environment variable, AWS SDK và AWS X-Ray SDK. Các ví dụ này cần rất ít thiết lập, và bạn có thể deploy chúng từ dòng lệnh trong chưa tới một phút.
