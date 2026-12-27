# Building Lambda Event Functions with Java

> Nguồn: **AWS Lambda Developer Guide — Building Lambda Event Functions with Java**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-java.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Các Java runtime được hỗ trợ

**📘 Theo docs AWS**

Bạn có thể chạy code Java trong AWS Lambda Event Functions. Lambda cung cấp các [runtime](03-05-00-lambda-runtimes.md) cho Java để chạy code xử lý event. Code của bạn chạy trong môi trường Amazon Linux, có sẵn AWS credential từ một AWS Identity and Access Management (IAM) role do bạn quản lý.

Lambda hỗ trợ các Java runtime sau.

| Tên | Identifier | Hệ điều hành | Ngày deprecate | Chặn tạo function | Chặn cập nhật function |
| --- | --- | --- | --- | --- | --- |
| Java 25 | `java25` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 21 | `java21` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 17 | `java17.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 11 | `java11.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 8 | `java8.al2023` | Amazon Linux 2023 | 30/06/2029 | 31/07/2029 | 31/08/2029 |
| Java 17 | `java17` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| Java 11 | `java11` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |
| Java 8 | `java8.al2` | Amazon Linux 2 | 30/06/2027 | 29/07/2027 | 31/08/2027 |

**💡 Giải thích thêm**

Cùng là Java 17 nhưng có hai identifier: `java17` chạy trên Amazon Linux 2, còn `java17.al2023` chạy trên Amazon Linux 2023 và được hỗ trợ lâu hơn hai năm. Java 8 và Java 11 cũng vậy.

## 1. Các thư viện cho Java function

**📘 Theo docs AWS**

AWS cung cấp các thư viện sau cho Java function. Chúng có trên [Maven Central Repository](https://search.maven.org/search?q=g:com.amazonaws).

- [com.amazonaws:aws-lambda-java-core](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-core) (bắt buộc) – Định nghĩa các interface cho handler method và context object mà runtime truyền vào handler. Nếu bạn tự định nghĩa kiểu input, đây là thư viện duy nhất bạn cần.
- [com.amazonaws:aws-lambda-java-events](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-events) – Các kiểu input cho event từ những dịch vụ gọi Lambda Event Function.
- [com.amazonaws:aws-lambda-java-log4j2](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-log4j2) – Thư viện appender cho Apache Log4j 2, dùng để thêm request ID của invocation hiện tại vào [function log](03-04-05-08-java-logging.md).
- [AWS SDK for Java 2.0](https://github.com/aws/aws-sdk-java-v2) – AWS SDK chính thức cho ngôn ngữ Java.
- [AWS Lambda Durable Execution SDK for Java](https://github.com/aws/aws-durable-execution-sdk-java) – Xây dựng ứng dụng nhiều bước và AI workflow đáng tin cậy, có thể checkpoint tiến độ, tự phục hồi sau lỗi và tạm dừng thực thi. Xem thêm [Lambda durable functions](03-12-00-durable-functions.md).

Thêm các thư viện này vào build definition như sau:

**Gradle**

```groovy
dependencies {
    implementation 'com.amazonaws:aws-lambda-java-core:1.2.2'
    implementation 'com.amazonaws:aws-lambda-java-events:3.11.1'
    runtimeOnly 'com.amazonaws:aws-lambda-java-log4j2:1.5.1'
    implementation 'software.amazon.lambda.durable:aws-durable-execution-sdk-java:1.0.1'
}
```

**Maven**

```xml
  <dependencies>
    <dependency>
      <groupId>com.amazonaws</groupId>
      <artifactId>aws-lambda-java-core</artifactId>
      <version>1.2.2</version>
    </dependency>
    <dependency>
      <groupId>com.amazonaws</groupId>
      <artifactId>aws-lambda-java-events</artifactId>
      <version>3.11.1</version>
    </dependency>
    <dependency>
      <groupId>com.amazonaws</groupId>
      <artifactId>aws-lambda-java-log4j2</artifactId>
      <version>1.5.1</version>
    </dependency>
    <dependency>
      <groupId>software.amazon.lambda.durable</groupId>
      <artifactId>aws-durable-execution-sdk-java</artifactId>
      <version>1.0.1</version>
    </dependency>
  </dependencies>
```

> **Quan trọng**
>
> Đừng dùng các thành phần private của JDK API, như field, method hoặc class private. Các thành phần API không public có thể thay đổi hoặc bị gỡ bỏ trong bất kỳ bản cập nhật nào, khiến ứng dụng của bạn hỏng.

Để biết về custom serialization, xem [Customize serialization for Lambda Java Event Functions](03-04-05-05-java-custom-serialization.md).

## 2. Tạo một Java Event Function

**📘 Theo docs AWS**

1. Mở [Lambda console](https://console.aws.amazon.com/lambda).
2. Chọn **Create Event Function**.
3. Cấu hình các thiết lập sau:
   - **Function name**: Nhập tên cho function.
   - **Runtime**: Chọn **Java 25**.
4. Chọn **Create Event Function**.

Console tạo một Lambda function với handler class tên `Hello`. Vì Java là ngôn ngữ biên dịch, bạn không thể xem hoặc sửa source code trong Lambda console, nhưng có thể sửa cấu hình, gọi function và cấu hình trigger.

> **Lưu ý**
>
> Để bắt đầu phát triển ứng dụng trong môi trường local, hãy deploy một trong các [ứng dụng mẫu](03-04-05-10-java-samples.md) có trong GitHub repository của guide này.

Class `Hello` có một function tên `handleRequest`, nhận một event object và một context object. Đây là [handler function](03-04-05-01-java-handler.md) mà Lambda gọi khi function được invoke. Java function runtime nhận các invocation event từ Lambda và truyền chúng cho handler. Trong cấu hình function, giá trị handler là `example.Hello::handleRequest`.

Để cập nhật code của function, bạn tạo một deployment package, là file nén .zip chứa code function. Khi việc phát triển function tiến triển, bạn sẽ muốn lưu code trong source control, thêm thư viện và tự động hóa deployment. Hãy bắt đầu bằng việc [tạo deployment package](03-04-05-02-java-package.md) và cập nhật code bằng dòng lệnh.

Ngoài invocation event, function runtime còn truyền một context object vào handler. [Context object](03-04-05-07-java-context.md) chứa thông tin bổ sung về invocation, function và execution environment. Các environment variable cung cấp thêm thông tin khác.

Lambda function của bạn đi kèm một CloudWatch Logs log group. Function runtime gửi chi tiết về mỗi invocation tới CloudWatch Logs. Nó chuyển tiếp mọi [log mà function xuất ra](03-04-05-08-java-logging.md) trong lúc invocation. Nếu function trả về lỗi, Lambda định dạng lỗi đó và trả về cho bên gọi.

**Các chủ đề**

- [Define Lambda Event Function handler in Java](03-04-05-01-java-handler.md)
- [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md)
- [Deploy Java Lambda Event Functions with container images](03-04-05-03-java-image.md)
- [Working with layers for Java Lambda Event Functions](03-04-05-04-java-layers.md)
- [Customize serialization for Lambda Java Event Functions](03-04-05-05-java-custom-serialization.md)
- [Customize Java runtime startup behavior for Lambda Event Functions](03-04-05-06-java-customization.md)
- [Using the Lambda context object to retrieve Java Event Function information](03-04-05-07-java-context.md)
- [Log and monitor Java Lambda Event Functions](03-04-05-08-java-logging.md)
- [Instrumenting Java code in AWS Lambda](03-04-05-09-java-tracing.md)
- [Java sample applications for AWS Lambda](03-04-05-10-java-samples.md)
