# Define Lambda Event Function handler in Java

> Nguồn: **AWS Lambda Developer Guide — Define Lambda Event Function handler in Java**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-handler.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thiết lập project cho Java handler](#1-thiết-lập-project-cho-java-handler)
2. [Code ví dụ Lambda function bằng Java](#2-code-ví-dụ-lambda-function-bằng-java)
3. [Các cách khai báo class hợp lệ cho handler](#3-các-cách-khai-báo-class-hợp-lệ-cho-handler)
4. [Quy ước đặt tên handler](#4-quy-ước-đặt-tên-handler)
5. [Định nghĩa và truy cập input event object](#5-định-nghĩa-và-truy-cập-input-event-object)
6. [Truy cập và dùng context object](#6-truy-cập-và-dùng-context-object)
7. [Dùng AWS SDK for Java v2 trong handler](#7-dùng-aws-sdk-for-java-v2-trong-handler)
8. [Truy cập environment variable](#8-truy-cập-environment-variable)
9. [Dùng global state](#9-dùng-global-state)
10. [Best practice khi viết code Java cho Lambda](#10-best-practice-khi-viết-code-java-cho-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Handler* của Lambda Event Function là method trong code function dùng để xử lý event. Khi function được gọi, Lambda chạy handler method. Function chạy cho tới khi handler trả về response, thoát, hoặc timeout.

Trang này mô tả cách làm việc với handler trong Java, gồm các lựa chọn thiết lập project, quy ước đặt tên và best practice. Trang này cũng có ví dụ một Lambda function viết bằng Java, nhận thông tin về đơn hàng, tạo biên nhận dạng file text và đưa file này vào Amazon Simple Storage Service (Amazon S3) bucket. Để biết cách deploy function sau khi viết xong, xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md) hoặc [Deploy Java Lambda Event Functions with container images](03-04-05-03-java-image.md).

## 1. Thiết lập project cho Java handler

**📘 Theo docs AWS**

Khi làm việc với Lambda function trong Java, quy trình gồm viết code, biên dịch và deploy artifact đã biên dịch lên Lambda. Bạn có thể khởi tạo project Java Lambda theo nhiều cách. Ví dụ, dùng các công cụ như [Maven Archetype for Lambda functions](https://github.com/aws/aws-sdk-java-v2/tree/master/archetypes/archetype-lambda), [lệnh sam init](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-init.html) của AWS SAM CLI, hoặc tạo project Java thông thường trong IDE bạn thích, như IntelliJ IDEA hay Visual Studio Code. Bạn cũng có thể tạo cấu trúc file cần thiết bằng tay.

Một project Java Lambda function điển hình có cấu trúc chung như sau:

```
/project-root
    └ src
        └ main
            └ java
                └ example
                    └ OrderHandler.java (contains main handler)
                    └ <other_supporting_classes>
     └ build.gradle OR pom.xml
```

Bạn có thể dùng Maven hoặc Gradle để build project và quản lý dependency.

Logic handler chính của function nằm trong một file Java ở thư mục `src/main/java/example`. Trong ví dụ ở trang này, file đó tên là `OrderHandler.java`. Ngoài file này, bạn có thể thêm các class Java khác khi cần. Khi deploy function lên Lambda, hãy đảm bảo bạn chỉ định class Java chứa handler method chính mà Lambda cần gọi khi có invocation.

## 2. Code ví dụ Lambda function bằng Java

**📘 Theo docs AWS**

Code Lambda function Java 21 sau nhận thông tin về một đơn hàng, tạo biên nhận dạng file text và đưa file này vào Amazon S3 bucket.

**Ví dụ: Lambda Event Function `OrderHandler.java`**

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.charset.StandardCharsets;

/**
 * Lambda handler for processing orders and storing receipts in S3.
 */
public class OrderHandler implements RequestHandler<OrderHandler.Order, String> {

    private static final S3Client S3_CLIENT = S3Client.builder().build();

    /**
     * Record to model the input event.
     */
    public record Order(String orderId, double amount, String item) {}

    @Override
    public String handleRequest(Order event, Context context) {
        try {
            // Access environment variables
            String bucketName = System.getenv("RECEIPT_BUCKET");
            if (bucketName == null || bucketName.isEmpty()) {
                throw new IllegalArgumentException("RECEIPT_BUCKET environment variable is not set");
            }

            // Create the receipt content and key destination
            String receiptContent = String.format("OrderID: %s\nAmount: $%.2f\nItem: %s",
                    event.orderId(), event.amount(), event.item());
            String key = "receipts/" + event.orderId() + ".txt";

            // Upload the receipt to S3
            uploadReceiptToS3(bucketName, key, receiptContent);

            context.getLogger().log("Successfully processed order " + event.orderId() +
                    " and stored receipt in S3 bucket " + bucketName);
            return "Success";

        } catch (Exception e) {
            context.getLogger().log("Failed to process order: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void uploadReceiptToS3(String bucketName, String key, String receiptContent) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            // Convert the receipt content to bytes and upload to S3
            S3_CLIENT.putObject(putObjectRequest, RequestBody.fromBytes(receiptContent.getBytes(StandardCharsets.UTF_8)));
        } catch (S3Exception e) {
            throw new RuntimeException("Failed to upload receipt to S3: " + e.awsErrorDetails().errorMessage(), e);
        }
    }
}
```

File `OrderHandler.java` này gồm các phần code sau:

- `package example`: Trong Java, tên này có thể là bất kỳ, nhưng phải khớp với cấu trúc thư mục của project. Ở đây dùng `package example` vì cấu trúc thư mục là `src/main/java/example`.
- Các câu lệnh `import`: Dùng để import những class Java mà Lambda function cần.
- `public class OrderHandler ...`: Định nghĩa class Java của bạn, và phải là [khai báo class hợp lệ](#3-các-cách-khai-báo-class-hợp-lệ-cho-handler).
- `private static final S3Client S3_CLIENT ...`: Khởi tạo S3 client bên ngoài mọi method của class. Nhờ vậy Lambda chạy code này trong [pha khởi tạo](03-01-01-02-lambda-runtime-environment.md).
- `public record Order ...`: Định nghĩa hình dạng của input event mong đợi, bằng một Java [record](https://openjdk.org/jeps/395) tự tạo.
- `public String handleRequest(Order event, Context context)`: Đây là **handler method chính**, chứa logic chính của ứng dụng.
- `private void uploadReceiptToS3(...) {}`: Đây là helper method được handler method chính `handleRequest` gọi tới.

### File build.gradle và pom.xml mẫu

File `build.gradle` hoặc `pom.xml` sau đi kèm function này.

**build.gradle**

```
plugins {
    id 'java'
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'com.amazonaws:aws-lambda-java-core:1.2.3'
    implementation 'software.amazon.awssdk:s3:2.28.29'
    implementation 'org.slf4j:slf4j-nop:2.0.16'
}

task buildZip(type: Zip) {
    from compileJava
    from processResources
    into('lib') {
        from configurations.runtimeClasspath
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

build.dependsOn buildZip
```

**pom.xml**

```
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/maven-v4_0_0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>example-java</artifactId>
    <packaging>jar</packaging>
    <version>1.0-SNAPSHOT</version>
    <name>example-java-function</name>
    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>
    <dependencies>
        <dependency>
            <groupId>com.amazonaws</groupId>
            <artifactId>aws-lambda-java-core</artifactId>
            <version>1.2.3</version>
        </dependency>
        <dependency>
            <groupId>software.amazon.awssdk</groupId>
            <artifactId>s3</artifactId>
            <version>2.28.29</version>
        </dependency>
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-nop</artifactId>
            <version>2.0.16</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.4.1</version>
                <configuration>
                    <createDependencyReducedPom>false</createDependencyReducedPom>
                    <filters>
                        <filter>
                            <artifact>*:*</artifact>
                            <excludes>
                                <exclude>META-INF/*</exclude>
                                <exclude>META-INF/versions/**</exclude>
                            </excludes>
                        </filter>
                    </filters>
                </configuration>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <release>21</release>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

Để function này hoạt động đúng, [execution role](03-23-01-00-lambda-intro-execution-role.md) của nó phải cho phép action `s3:PutObject`. Ngoài ra, hãy đảm bảo bạn định nghĩa environment variable `RECEIPT_BUCKET`. Sau một invocation thành công, Amazon S3 bucket sẽ chứa một file biên nhận.

> **Lưu ý**
>
> Function này có thể cần thêm cấu hình để chạy thành công mà không bị timeout. Chúng tôi khuyến nghị cấu hình 256 MB memory và timeout 10 giây. Invocation đầu tiên có thể lâu hơn do [cold start](03-01-01-02-lambda-runtime-environment.md). Các invocation sau sẽ chạy nhanh hơn nhiều nhờ tái sử dụng execution environment.

## 3. Các cách khai báo class hợp lệ cho handler

**📘 Theo docs AWS**

Để định nghĩa class, thư viện [aws-lambda-java-core](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-core) định nghĩa hai interface cho handler method. Hãy dùng các interface có sẵn này để đơn giản hóa cấu hình handler và kiểm tra method signature ngay lúc biên dịch.

- [com.amazonaws.services.lambda.runtime.RequestHandler](https://github.com/aws/aws-lambda-java-libs/blob/master/aws-lambda-java-core/src/main/java/com/amazonaws/services/lambda/runtime/RequestHandler.java)
- [com.amazonaws.services.lambda.runtime.RequestStreamHandler](https://github.com/aws/aws-lambda-java-libs/blob/master/aws-lambda-java-core/src/main/java/com/amazonaws/services/lambda/runtime/RequestStreamHandler.java)

Interface `RequestHandler` là một generic type nhận hai tham số: kiểu input và kiểu output. Cả hai phải là object. Trong ví dụ này, class `OrderHandler` implement `RequestHandler<OrderHandler.Order, String>`. Kiểu input là record `Order` định nghĩa trong class, còn kiểu output là `String`.

```
public class OrderHandler implements RequestHandler<OrderHandler.Order, String> {
    ...
}
```

Khi bạn dùng interface này, Java runtime deserialize event thành object có kiểu input, và serialize output thành text. Dùng interface này khi cơ chế serialization có sẵn hoạt động được với kiểu input và output của bạn.

Để dùng cơ chế serialization của riêng mình, bạn có thể implement interface `RequestStreamHandler`. Với interface này, Lambda truyền cho handler một input stream và một output stream. Handler đọc byte từ input stream, ghi vào output stream và trả về void. Xem ví dụ dùng runtime Java 21 tại [HandlerStream.java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic/src/main/java/example/HandlerStream.java).

Nếu Java function chỉ làm việc với các kiểu cơ bản và generic (như `String`, `Integer`, `List` hoặc `Map`), bạn không cần implement interface nào. Ví dụ, nếu function nhận input `Map<String, String>` và trả về `String`, khai báo class và handler signature có thể như sau:

```
public class ExampleHandler {
    public String handleRequest(Map<String, String> input, Context context) {
        ...
    }
}
```

Ngoài ra, khi không implement interface, [context](03-04-05-07-java-context.md) object là tùy chọn. Ví dụ, khai báo class và handler signature có thể như sau:

```
public class NoContextHandler {
   public String handleRequest(Map<String, String> input) {
        ...
   }
}
```

**💡 Giải thích thêm**

| Cách khai báo | Ai lo serialization | Context object |
| --- | --- | --- |
| `implements RequestHandler<I, O>` | Java runtime | Bắt buộc |
| `implements RequestStreamHandler` | Bạn tự đọc và ghi stream | Bắt buộc |
| Không implement interface | Java runtime, với các kiểu cơ bản và generic | Tùy chọn |

Lợi thế của việc dùng interface: viết sai signature thì compiler báo lỗi ngay, không phải đợi tới lúc chạy.

## 4. Quy ước đặt tên handler

**📘 Theo docs AWS**

Với Lambda function trong Java, nếu bạn implement interface `RequestHandler` hoặc `RequestStreamHandler`, handler method chính phải tên là `handleRequest`. Ngoài ra, hãy đặt annotation `@Override` phía trên method `handleRequest`. Khi deploy function lên Lambda, chỉ định handler chính trong cấu hình function theo định dạng:

- `<package>.<Class>` – Ví dụ, `example.OrderHandler`.

Với Lambda function trong Java không implement interface `RequestHandler` hoặc `RequestStreamHandler`, bạn có thể đặt tên handler tùy ý. Khi deploy function lên Lambda, chỉ định handler chính trong cấu hình function theo định dạng:

- `<package>.<Class>::<handler_method_name>` – Ví dụ, `example.Handler::mainHandler`.

## 5. Định nghĩa và truy cập input event object

**📘 Theo docs AWS**

JSON là định dạng input phổ biến và chuẩn nhất cho Lambda function. Trong ví dụ này, function mong đợi input tương tự như sau:

```
{
    "orderId": "12345",
    "amount": 199.99,
    "item": "Wireless Headphones"
}
```

Khi làm việc với Lambda function trong Java 17 trở lên, bạn có thể định nghĩa hình dạng của input event mong đợi bằng Java record. Trong ví dụ này, chúng tôi định nghĩa một record bên trong class `OrderHandler` để biểu diễn object `Order`:

```
public record Order(String orderId, double amount, String item) {}
```

Record này khớp với hình dạng input mong đợi. Sau khi định nghĩa record, bạn có thể viết handler signature nhận JSON input tuân theo định nghĩa của record. Java runtime tự động deserialize JSON này thành Java object. Sau đó bạn có thể truy cập các field của object. Ví dụ, `event.orderId` lấy giá trị `orderId` từ input ban đầu.

> **Lưu ý**
>
> Java record chỉ là tính năng của runtime Java 17 trở lên. Ở mọi Java runtime, bạn có thể dùng class để biểu diễn event data. Khi đó, bạn có thể dùng thư viện như [jackson](https://github.com/FasterXML/jackson) để deserialize JSON input.

### Các kiểu input event khác

Có nhiều kiểu input event cho Lambda function trong Java:

- `Integer`, `Long`, `Double` và các kiểu số khác – Event là một số, không có định dạng gì thêm, ví dụ `3.5`. Java runtime chuyển giá trị này thành object có kiểu được chỉ định.
- `String` – Event là một chuỗi JSON, gồm cả dấu ngoặc kép, ví dụ `"My string"`. Runtime chuyển giá trị thành object `String` không có dấu ngoặc kép.
- `List<Integer>`, `List<String>`, `List<Object>` và các kiểu tương tự – Event là một mảng JSON. Runtime deserialize nó thành object có kiểu hoặc interface được chỉ định.
- `InputStream` – Event là kiểu JSON bất kỳ. Runtime truyền luồng byte của tài liệu vào handler mà không chỉnh sửa. Bạn tự deserialize input và ghi output vào output stream.
- Kiểu của thư viện – Với event do các dịch vụ AWS khác gửi, hãy dùng các kiểu trong thư viện [aws-lambda-java-events](https://github.com/aws/aws-lambda-java-libs/tree/main/aws-lambda-java-events). Ví dụ, nếu Lambda function được Amazon Simple Queue Service (SQS) gọi, hãy dùng object `SQSEvent` làm input.

**💡 Giải thích thêm**

Docs viết `event.orderId`, nhưng `Order` là **record**, nên từ class khác phải gọi accessor `event.orderId()`, đúng như trong code mẫu ở mục 2.

## 6. Truy cập và dùng context object

**📘 Theo docs AWS**

[Context object](03-04-05-07-java-context.md) của Lambda chứa thông tin về invocation, function và execution environment. Trong ví dụ này, context object có kiểu `com.amazonaws.services.lambda.runtime.Context` và là tham số thứ hai của handler function chính.

```
public String handleRequest(Order event, Context context) {
    ...
}
```

Nếu class của bạn implement interface [RequestHandler](https://github.com/aws/aws-lambda-java-libs/blob/master/aws-lambda-java-core/src/main/java/com/amazonaws/services/lambda/runtime/RequestHandler.java) hoặc [RequestStreamHandler](https://github.com/aws/aws-lambda-java-libs/blob/master/aws-lambda-java-core/src/main/java/com/amazonaws/services/lambda/runtime/RequestStreamHandler.java), context object là tham số bắt buộc. Nếu không, nó là tùy chọn. Để biết thêm về các handler signature được chấp nhận, xem [Các cách khai báo class hợp lệ cho handler](#3-các-cách-khai-báo-class-hợp-lệ-cho-handler).

Nếu bạn gọi các dịch vụ khác bằng AWS SDK, context object là bắt buộc ở một vài chỗ quan trọng. Ví dụ, để tạo function log cho Amazon CloudWatch, bạn có thể dùng method `context.getLogger()` để lấy một object `LambdaLogger` dùng cho logging. Trong ví dụ này, có thể dùng logger để ghi thông báo lỗi nếu việc xử lý thất bại vì bất kỳ lý do nào:

```
context.getLogger().log("Failed to process order: " + e.getMessage());
```

Ngoài logging, bạn cũng có thể dùng context object để giám sát function. Để biết thêm về context object, xem [Using the Lambda context object to retrieve Java Event Function information](03-04-05-07-java-context.md).

## 7. Dùng AWS SDK for Java v2 trong handler

**📘 Theo docs AWS**

Bạn sẽ thường dùng Lambda function để tương tác hoặc cập nhật các tài nguyên AWS khác. Cách đơn giản nhất để giao tiếp với các tài nguyên này là dùng AWS SDK for Java v2.

> **Lưu ý**
>
> AWS SDK for Java (v1) đang ở chế độ bảo trì, và sẽ ngừng được hỗ trợ vào ngày 31/12/2025. Chúng tôi khuyến nghị từ nay chỉ dùng AWS SDK for Java v2.

Để thêm SDK dependency vào function, hãy khai báo trong `build.gradle` với Gradle hoặc `pom.xml` với Maven. Chúng tôi khuyến nghị chỉ thêm những thư viện mà function cần. Trong code ví dụ ở trên, chúng tôi dùng thư viện `software.amazon.awssdk.services.s3`. Với Gradle, bạn thêm dependency này bằng dòng sau trong phần dependencies của `build.gradle`:

```
implementation 'software.amazon.awssdk:s3:2.28.29'
```

Với Maven, thêm các dòng sau vào phần `<dependencies>` của `pom.xml`:

```
    <dependency>
        <groupId>software.amazon.awssdk</groupId>
        <artifactId>s3</artifactId>
        <version>2.28.29</version>
    </dependency>
```

> **Lưu ý**
>
> Đây có thể không phải phiên bản mới nhất của SDK. Hãy chọn phiên bản SDK phù hợp cho ứng dụng của bạn.

Sau đó, import trực tiếp các dependency trong class Java:

```
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
```

Code ví dụ sau đó khởi tạo Amazon S3 client như sau:

```
private static final S3Client S3_CLIENT = S3Client.builder().build();
```

Trong ví dụ này, chúng tôi khởi tạo Amazon S3 client bên ngoài handler function chính để không phải khởi tạo lại mỗi lần gọi function. Sau khi khởi tạo SDK client, bạn có thể dùng nó để tương tác với các dịch vụ AWS khác. Code ví dụ gọi API `PutObject` của Amazon S3 như sau:

```
PutObjectRequest putObjectRequest = PutObjectRequest.builder()
    .bucket(bucketName)
    .key(key)
    .build();

// Convert the receipt content to bytes and upload to S3
S3_CLIENT.putObject(putObjectRequest, RequestBody.fromBytes(receiptContent.getBytes(StandardCharsets.UTF_8)));
```

## 8. Truy cập environment variable

**📘 Theo docs AWS**

Trong handler code, bạn có thể tham chiếu mọi [environment variable](03-07-08-00-configuration-envvars.md) bằng method `System.getenv()`. Trong ví dụ này, chúng tôi tham chiếu environment variable `RECEIPT_BUCKET` đã định nghĩa bằng các dòng code sau:

```
String bucketName = System.getenv("RECEIPT_BUCKET");
if (bucketName == null || bucketName.isEmpty()) {
    throw new IllegalArgumentException("RECEIPT_BUCKET environment variable is not set");
}
```

## 9. Dùng global state

**📘 Theo docs AWS**

Lambda chạy static code và constructor của class trong [pha khởi tạo](03-01-01-02-lambda-runtime-environment.md), trước khi gọi function lần đầu. Các tài nguyên tạo trong lúc khởi tạo được giữ trong memory giữa các invocation, nên bạn không phải tạo lại chúng mỗi lần gọi function.

Trong code ví dụ, code khởi tạo S3 client nằm ngoài handler method chính. Runtime khởi tạo client trước khi function xử lý event đầu tiên, và client vẫn sẵn sàng để tái sử dụng cho mọi invocation.

## 10. Best practice khi viết code Java cho Lambda

**📘 Theo docs AWS**

Hãy theo các hướng dẫn sau khi xây dựng Lambda function:

- **Tách Lambda handler khỏi core logic.** Cách này giúp function dễ unit test hơn.

- **Kiểm soát các dependency trong deployment package.** Lambda execution environment có sẵn một số thư viện. Để có các tính năng và bản cập nhật bảo mật mới nhất, Lambda định kỳ cập nhật các thư viện này. Những cập nhật đó có thể gây ra thay đổi nhỏ khó nhận thấy trong hành vi của function. Để kiểm soát hoàn toàn các dependency mà function dùng, hãy đóng gói tất cả dependency cùng deployment package.

- **Giảm thiểu độ phức tạp của dependency.** Ưu tiên các framework đơn giản, nạp nhanh khi [execution environment](03-01-01-02-lambda-runtime-environment.md) khởi động. Ví dụ, ưu tiên các framework dependency injection (IoC) đơn giản của Java như [Dagger](https://google.github.io/dagger/) hoặc [Guice](https://github.com/google/guice) hơn các framework phức tạp như [Spring Framework](https://github.com/spring-projects/spring-framework).

- **Giảm kích thước deployment package xuống chỉ còn những gì cần lúc chạy.** Việc này giảm thời gian tải về và giải nén deployment package trước khi invocation. Với function viết bằng Java, tránh upload toàn bộ thư viện AWS SDK trong deployment package. Thay vào đó, chỉ phụ thuộc có chọn lọc vào các module chứa thành phần SDK bạn cần (ví dụ, các SDK module DynamoDB, Amazon S3 và [Lambda core libraries](https://github.com/aws/aws-lambda-java-libs) trên GitHub).

- **Tận dụng việc tái sử dụng execution environment để cải thiện hiệu năng function.** Khởi tạo SDK client và kết nối database bên ngoài function handler, và cache các tài nguyên tĩnh ở local trong thư mục `/tmp`. Các invocation sau được xử lý bởi cùng instance của function có thể tái sử dụng những tài nguyên này. Việc này tiết kiệm chi phí nhờ giảm thời gian chạy function.

  Để tránh nguy cơ rò rỉ dữ liệu giữa các invocation, đừng dùng execution environment để lưu dữ liệu người dùng, event hoặc thông tin khác có ảnh hưởng tới bảo mật. Nếu function phụ thuộc vào một mutable state không thể lưu trong memory bên trong handler, hãy cân nhắc tạo một function riêng, hoặc các version riêng của function, cho từng người dùng.

- **Dùng chỉ thị keep-alive để duy trì các kết nối lâu dài.** Lambda dọn dẹp các kết nối nhàn rỗi theo thời gian. Cố tái sử dụng một kết nối nhàn rỗi khi gọi function sẽ dẫn đến lỗi kết nối. Để duy trì kết nối lâu dài, hãy dùng chỉ thị keep-alive của runtime. Xem ví dụ tại [Reusing Connections with Keep-Alive in Node.js](https://docs.aws.amazon.com/sdk-for-javascript/v3/developer-guide/node-reusing-connections.html).

- **Dùng [environment variable](03-07-08-00-configuration-envvars.md) để truyền tham số vận hành vào function.** Ví dụ, nếu bạn ghi vào một Amazon S3 bucket, thay vì hard-code tên bucket, hãy cấu hình tên bucket thành một environment variable.

- **Tránh dùng invocation đệ quy** trong Lambda function, tức là function tự gọi chính nó hoặc khởi động một quy trình có thể gọi lại function. Việc này có thể dẫn đến lượng invocation ngoài ý muốn và chi phí tăng vọt. Nếu bạn thấy lượng invocation ngoài ý muốn, hãy đặt reserved concurrency của function về `0` ngay lập tức để throttle mọi invocation, trong lúc bạn cập nhật code.

- **Không dùng các API không có tài liệu, không public** trong code Lambda function. Với các managed runtime, Lambda định kỳ áp dụng các cập nhật bảo mật và chức năng cho các API nội bộ. Các cập nhật này có thể không tương thích ngược, gây hậu quả ngoài ý muốn như invocation thất bại nếu function phụ thuộc vào các API không public đó. Xem [API reference](https://docs.aws.amazon.com/lambda/latest/api/welcome.html) để biết danh sách API công khai.

- **Viết code idempotent.** Viết code idempotent cho function đảm bảo các event trùng lặp được xử lý theo cùng một cách. Code nên kiểm tra event đúng cách và xử lý event trùng lặp êm đẹp. Xem thêm [How do I make my Lambda function idempotent?](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-function-idempotent/).

- **Tránh dùng Java DNS cache.** Lambda function đã cache sẵn các DNS response. Nếu bạn dùng thêm một DNS cache khác, bạn có thể gặp connection timeout.

  Class `java.util.logging.Logger` có thể gián tiếp bật JVM DNS cache. Để ghi đè thiết lập mặc định, đặt [networkaddress.cache.ttl](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/InetAddress.html#inetaddress-caching-heading) về 0 trước khi khởi tạo `logger`. Ví dụ:

```
public class MyHandler {
  // first set TTL property
  static{
   java.security.Security.setProperty("networkaddress.cache.ttl" , "0");
  }
 // then instantiate logger
  var logger = org.apache.logging.log4j.LogManager.getLogger(MyHandler.class);
}
```

- **Giảm thời gian Lambda giải nén deployment package** viết bằng Java bằng cách đặt các file `.jar` dependency vào thư mục /lib riêng. Cách này nhanh hơn việc đặt toàn bộ code function vào một jar duy nhất với rất nhiều file `.class`. Xem hướng dẫn tại [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
