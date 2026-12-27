# Lambda sample applications

> Nguồn: **AWS Lambda Developer Guide — Lambda sample applications**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-samples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ứng dụng mẫu của Node.js, Python, Ruby, Go, C# và PowerShell.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

GitHub repository của hướng dẫn này có các ứng dụng mẫu minh họa cách dùng nhiều ngôn ngữ và AWS service khác nhau. Mỗi ứng dụng mẫu có các script để deploy và dọn dẹp dễ dàng, cùng các tài nguyên hỗ trợ.

**Ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một đối tượng event đầu vào tùy chỉnh, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Một tập hợp các Java function tối giản có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Một tập hợp các Java function chứa code khung về cách xử lý event từ nhiều service như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](03-04-05-02-java-package.md) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý các event thông báo từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách khỏi code chính của function.

**Chạy các Java framework phổ biến trên Lambda**

- [spring-cloud-function-samples](https://github.com/spring-cloud/spring-cloud-function/tree/3.2.x/spring-cloud-function-samples/function-sample-aws) – Một ví dụ từ Spring cho thấy cách dùng framework [Spring Cloud Function](https://spring.io/projects/spring-cloud-function) để tạo AWS Lambda Event Function.
- [Serverless Spring Boot Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/springboot) – Một ví dụ cho thấy cách thiết lập một ứng dụng Spring Boot điển hình trong một managed Java runtime có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime.
- [Serverless Micronaut Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/micronaut) – Một ví dụ cho thấy cách dùng Micronaut trong một managed Java runtime có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime. Tìm hiểu thêm trong [Micronaut/Lambda guides](https://guides.micronaut.io/latest/tag-lambda.html).
- [Serverless Quarkus Application Demo](https://github.com/aws-samples/serverless-java-frameworks-samples/tree/main/quarkus) – Một ví dụ cho thấy cách dùng Quarkus trong một managed Java runtime có và không có SnapStart, hoặc dưới dạng GraalVM native image với custom runtime. Tìm hiểu thêm trong [Quarkus/Lambda guide](https://quarkus.io/guides/aws-lambda) và [Quarkus/SnapStart guide](https://quarkus.io/guides/aws-lambda-snapstart).

Để deploy một ứng dụng mẫu, làm theo hướng dẫn trong file README của nó.

**💡 Giải thích thêm**

Thứ tự nên xem:

1. `java-basic` để nắm các dạng handler.
2. `example-java` để thấy một function gần với thực tế, có gọi AWS SDK.
3. `java-events` khi cần xử lý event của một service cụ thể.
4. Demo Spring Boot nếu bạn đã có ứng dụng Spring và muốn đưa lên Lambda.

Link `spring-cloud-function-samples` của AWS trỏ tới nhánh cũ 3.2.x. Hãy chọn nhánh khớp với phiên bản Spring Boot bạn dùng.
