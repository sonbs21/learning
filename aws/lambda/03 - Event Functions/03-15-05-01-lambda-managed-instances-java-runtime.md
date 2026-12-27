# Java runtime for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Java runtime for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-java-runtime.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình concurrency](#1-cấu-hình-concurrency)
2. [Xây dựng function cho multi-concurrency](#2-xây-dựng-function-cho-multi-concurrency)
3. [Thư mục /tmp dùng chung](#3-thư-mục-tmp-dùng-chung)
4. [Ghi log](#4-ghi-log)
5. [Request context](#5-request-context)
6. [Khởi tạo và tắt](#6-khởi-tạo-và-tắt)
7. [Phiên bản dependency](#7-phiên-bản-dependency)
8. [Powertools for AWS Lambda (Java)](#8-powertools-for-aws-lambda-java)
9. [Bước tiếp theo](#9-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với runtime Java, Lambda Managed Instances dùng các OS thread để xử lý đồng thời. Lambda nạp đối tượng handler của bạn một lần cho mỗi execution environment trong lúc khởi tạo, rồi tạo nhiều thread. Các thread này thực thi song song và đòi hỏi xử lý trạng thái và tài nguyên dùng chung theo cách thread-safe. Mọi thread dùng chung cùng một đối tượng handler và mọi static field.

**💡 Giải thích thêm**

Tự thấy vấn đề bằng một chương trình nhỏ: 32 thread cùng gọi một đối tượng, tổng cộng 1.000.000 lần. Hãy đoán kết quả trước khi xem.

```java
package example;

import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadSafetyDemo {

    private static int unsafeCount = 0;
    private static final AtomicInteger safeCount = new AtomicInteger();

    // Plays the role of handleRequest: one object, many threads
    void handle() {
        unsafeCount++;
        safeCount.incrementAndGet();
    }

    public static void main(String[] args) {
        var handler = new ThreadSafetyDemo();
        try (var pool = Executors.newFixedThreadPool(32)) {
            for (int i = 0; i < 1_000_000; i++) {
                pool.submit(handler::handle);
            }
        }
        System.out.println("unsafe = " + unsafeCount);
        System.out.println("safe   = " + safeCount.get());
    }
}
```

Kết quả thật của một lần chạy:

```text
unsafe = 998115
safe   = 1000000
```

`unsafeCount++` gồm ba bước: đọc, cộng, ghi. Hai thread cùng đọc một giá trị rồi cùng ghi thì mất một lượt đếm. Số `unsafe` khác nhau ở mỗi lần chạy, và không có lỗi nào được báo ra. Ở Lambda (default), code này đúng vì mỗi lúc chỉ có một request.

## 1. Cấu hình concurrency

**📘 Theo docs AWS**

Số request đồng thời tối đa mà Lambda gửi tới mỗi execution environment được kiểm soát bởi cài đặt `PerExecutionEnvironmentMaxConcurrency` trong cấu hình function. Đây là cài đặt không bắt buộc, và giá trị mặc định thay đổi tùy runtime. Với runtime Java, mặc định là 32 request đồng thời cho mỗi vCPU, hoặc bạn có thể cấu hình giá trị của riêng mình. Giá trị này cũng quyết định số thread mà Java runtime dùng. Lambda tự động điều chỉnh số request đồng thời, tối đa bằng mức đã cấu hình, dựa trên khả năng tiếp nhận các request đó của từng execution environment.

**💡 Giải thích thêm**

Ví dụ function có 2 vCPU: mặc định tối đa 2 × 32 = 64 request đồng thời, tức 64 thread cùng gọi `handleRequest`.

## 2. Xây dựng function cho multi-concurrency

**📘 Theo docs AWS**

Khi dùng Lambda Managed Instances, bạn nên áp dụng các cách làm thread-safe giống như trong bất kỳ môi trường đa luồng nào khác. Vì đối tượng handler được dùng chung giữa mọi runtime worker thread, mọi trạng thái thay đổi được phải thread-safe. Điều này gồm collection, kết nối database và mọi đối tượng static bị sửa trong lúc xử lý request.

Các client của AWS SDK là thread-safe và không cần xử lý đặc biệt.

**Ví dụ: Database connection pool**

Code sau dùng một đối tượng kết nối database static được dùng chung giữa các thread. Tùy thư viện kết nối được dùng, việc này có thể không thread-safe.

```java
public class DBQueryHandler implements RequestHandler<Object, String> {
    // Single connection shared across all threads - NOT SAFE
    private static Connection connection;

    public DBQueryHandler() {
        this.connection = DriverManager.getConnection(jdbcUrl, username, password);
    }

    @Override
    public String handleRequest(Object input, Context context) {
        PreparedStatement stmt = connection.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();
        // Multiple threads using same connection causes issues
        return result.toString();
    }
}
```

Một cách thread-safe là dùng connection pool. Trong ví dụ sau, function handler lấy một kết nối từ pool. Kết nối chỉ được dùng trong phạm vi một request.

```java
public class DBQueryHandler implements RequestHandler<Object, String> {

    private static HikariDataSource dataSource;

    public DBQueryHandler() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/your_database");
        dataSource = new HikariDataSource(config); // Create pool once per Lambda container
    }

    @Override
    public String handleRequest(Object input, Context context) {
        String query = "SELECT column_name FROM your_table LIMIT 10";
        StringBuilder result = new StringBuilder("Data:\n");

        // try-with-resources automatically calls close() on the connection,
        // which returns it to the HikariCP pool (does NOT close the physical DB connection)
        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.append(rs.getString("column_name")).append("\n");
            }

        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            return "Error";
        }

        return result.toString();
    }
}
```

**Ví dụ: Collection**

Các collection Java tiêu chuẩn không thread-safe:

```java
public class Handler implements RequestHandler<Object, String> {
    private static List<String> items = new ArrayList<>();
    private static Map<String, Object> cache = new HashMap<>();

    @Override
    public String handleRequest(Object input, Context context) {
        items.add("list item");  // Not thread-safe
        cache.put("key", input); // Not thread-safe
        return "Success";
    }
}
```

Thay vào đó, hãy dùng các collection thread-safe:

```java
public class Handler implements RequestHandler<Object, String> {
    private static final List<String> items = 
        Collections.synchronizedList(new ArrayList<>());
    private static final ConcurrentHashMap<String, Object> cache = 
        new ConcurrentHashMap<>();

    @Override
    public String handleRequest(Object input, Context context) {
        items.add("list item");  // Thread-safe
        cache.put("key", input); // Thread-safe
        return "Success";
    }
}
```

**💡 Giải thích thêm**

- **Kích thước pool:** HikariCP mặc định chỉ có 10 kết nối, trong khi mỗi vCPU mặc định có 32 request đồng thời. Nếu request nào cũng cần database, các request còn lại phải xếp hàng chờ kết nối. Hãy đặt `config.setMaximumPoolSize(...)` có chủ đích, và nhớ tổng số kết nối = kích thước pool × số execution environment.
- **Collection thread-safe chưa đủ cho mọi trường hợp:** từng lệnh `get` và `put` an toàn, nhưng hai lệnh liền nhau thì không. Dùng method gộp:

  ```java
  // NOT safe: another thread can run between get and put
  cache.put(key, cache.getOrDefault(key, 0) + 1);

  // Safe: a single atomic operation
  cache.merge(key, 1, Integer::sum);
  ```

- **Mẫu `items.add(...)` làm rò rỉ bộ nhớ:** danh sách static này lớn dần sau mỗi request mà không bao giờ được dọn. Nó chỉ minh họa cách dùng, đừng chép vào code thật.
- **Cách an toàn nhất** là không dùng trạng thái chung: dữ liệu của một request chỉ để trong biến cục bộ của `handleRequest`.

## 3. Thư mục /tmp dùng chung

**📘 Theo docs AWS**

Thư mục `/tmp` được dùng chung giữa mọi request đồng thời trong execution environment. Việc ghi đồng thời vào cùng một file có thể làm hỏng dữ liệu, ví dụ nếu một tiến trình khác ghi đè file. Để xử lý, hãy hiện thực file locking cho các file dùng chung, hoặc dùng tên file riêng cho từng thread hoặc từng request để tránh xung đột. Nhớ dọn các file không cần nữa để tránh dùng hết dung lượng.

**💡 Giải thích thêm**

Với Java, để JDK tự đặt tên file không trùng và luôn xóa trong `finally`:

```java
Path file = Files.createTempFile("report-", ".csv"); // under /tmp by default
try {
    // Write and use the file
} finally {
    Files.deleteIfExists(file);
}
```

## 4. Ghi log

**📘 Theo docs AWS**

Việc log bị xen kẽ (các log entry của những request khác nhau nằm xen nhau trong log) là bình thường trong các hệ thống multi-concurrent.

Các function dùng Lambda Managed Instances luôn dùng định dạng log JSON có cấu trúc được giới thiệu cùng [advanced logging controls](03-10-02-00-monitoring-logs.md). Định dạng này gồm `requestId`, cho phép liên hệ các log entry với một request duy nhất. Khi bạn dùng đối tượng `LambdaLogger` từ `context.getLogger()`, `requestId` tự động được đưa vào mỗi log entry. Để biết thêm thông tin, xem [Using Lambda advanced logging controls with Java](03-04-05-08-java-logging.md).

## 5. Request context

**📘 Theo docs AWS**

Đối tượng `context` gắn với thread của request. Dùng `context.getAwsRequestId()` cho phép truy cập thread-safe tới request ID của request hiện tại.

Dùng `context.getXrayTraceId()` để truy cập X-Ray trace ID. Method này cho phép truy cập thread-safe tới trace ID của request hiện tại. Lambda không hỗ trợ biến môi trường `_X_AMZN_TRACE_ID` với Lambda Managed Instances. X-Ray trace ID được truyền tự động khi dùng AWS SDK.

Dùng `com.amazonaws.services.lambda.runtime.Context.getRemainingTimeInMillis()` để phát hiện timeout. Xem [Error handling and recovery](03-15-02-06-lambda-managed-instances-execution-environment.md) để biết thêm thông tin.

Nếu bạn dùng virtual thread trong chương trình hoặc tạo thread trong lúc khởi tạo, bạn cần truyền mọi request context cần thiết cho các thread này.

**Ví dụ: Xử lý timeout**

Kiểm tra thời gian còn lại trước mỗi đơn vị công việc và dừng xử lý trước khi timeout xảy ra. Cấu hình `BUFFER_MS` dựa trên thời lượng dự kiến của phần công việc kế tiếp.

```java
private static final int BUFFER_MS = 2000; // Configure based on your next chunk of work

public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
    for (Object item : (List<Object>) event.get("items")) {
        if (context.getRemainingTimeInMillis() < BUFFER_MS)
            return Map.of("statusCode", 206, "body", "Timeout approaching, stopping early");
        processItem(item);
    }
    return Map.of("statusCode", 200, "body", "Done");
}
```

**Ví dụ: Truyền hạn chót xuống các lời gọi downstream**

Khi gọi các service downstream, hãy truyền thời gian còn lại làm timeout để tránh bị treo ở các lời gọi mạng kéo dài hơn invocation của bạn. Dùng cách ghi đè cho từng request trên một client dùng chung, thay vì tạo client mới cho mỗi invocation:

```java
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import java.time.Duration;

private static final S3Client s3 = S3Client.create();

public String handleRequest(Map<String, Object> event, Context context) {
    Duration timeout = Duration.ofMillis(Math.max(1000, context.getRemainingTimeInMillis() - 500));

    GetObjectRequest req = GetObjectRequest.builder()
        .bucket("my-bucket").key("my-key")
        .overrideConfiguration(cfg -> cfg.apiCallTimeout(timeout))
        .build();
    s3.getObject(req);
    return "Done";
}
```

**💡 Giải thích thêm**

**Mẫu S3 ở trên làm rò rỉ kết nối:** `getObject(req)` trả về một stream mà mẫu không đọc và không đóng, nên kết nối HTTP không được trả về pool. Chạy nhiều request thì client sẽ hết kết nối. Bản sửa đầy đủ (đã biên dịch, chưa chạy với S3 thật):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.time.Duration;
import java.util.Map;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

public class S3ReadHandler implements RequestHandler<Map<String, Object>, String> {

    private static final S3Client S3 = S3Client.create();

    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        Duration timeout = Duration.ofMillis(Math.max(1000, context.getRemainingTimeInMillis() - 500));

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket("my-bucket").key("my-key")
                .overrideConfiguration(cfg -> cfg.apiCallTimeout(timeout))
                .build();

        // Reads the whole object and returns the connection to the pool
        return S3.getObjectAsBytes(request).asUtf8String();
    }
}
```

`getObjectAsBytes` đọc cả object vào bộ nhớ, nên chỉ hợp với object nhỏ. Với object lớn, dùng `getObject` trong `try (...)` và đọc dần.

## 6. Khởi tạo và tắt

**📘 Theo docs AWS**

Việc khởi tạo function diễn ra một lần cho mỗi execution environment. Các đối tượng tạo trong lúc khởi tạo được dùng chung giữa các thread.

Với các Lambda function có extension, execution environment phát tín hiệu SIGTERM trong lúc tắt. Tín hiệu này được các extension dùng để kích hoạt các tác vụ dọn dẹp, như flush buffer. Bạn có thể đăng ký nhận event SIGTERM để kích hoạt các tác vụ dọn dẹp của function, như đóng kết nối database. Để tìm hiểu thêm về vòng đời execution environment, xem [Understanding the Lambda execution environment lifecycle](03-01-01-02-lambda-runtime-environment.md).

**💡 Giải thích thêm**

Trong Java, cách bắt SIGTERM là shutdown hook. Ví dụ đóng connection pool ở mẫu trên, đặt trong constructor của handler:

```java
Runtime.getRuntime().addShutdownHook(new Thread(dataSource::close));
```

## 7. Phiên bản dependency

**📘 Theo docs AWS**

Lambda Managed Instances cần các phiên bản package tối thiểu sau:

- AWS SDK for Java 2.0: phiên bản 2.34.0 trở lên
- AWS X-Ray SDK for Java: phiên bản 2.20.0 trở lên
- AWS Distro for OpenTelemetry - Instrumentation for Java: phiên bản 2.20.0 trở lên
- Powertools for AWS Lambda (Java): phiên bản 2.8.0 trở lên

## 8. Powertools for AWS Lambda (Java)

**📘 Theo docs AWS**

Powertools for AWS Lambda (Java) tương thích với Lambda Managed Instances và cung cấp các tiện ích cho logging, tracing, metric và nhiều hơn nữa. Để biết thêm thông tin, xem [Powertools for AWS Lambda (Java)](https://github.com/aws-powertools/powertools-lambda-java).

## 9. Bước tiếp theo

**📘 Theo docs AWS**

- Xem lại [Node.js runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html)
- Xem lại [Python runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Xem lại [.NET runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-dotnet-runtime.html)
- Tìm hiểu về [scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)

**💡 Giải thích thêm**

Danh sách kiểm tra trước khi chuyển một function Java sang Managed Instances:

1. Không còn field `static` hoặc field của handler bị sửa trong `handleRequest`, trừ loại thread-safe.
2. Kết nối database lấy từ pool, pool có kích thước phù hợp với concurrency.
3. File trong `/tmp` có tên riêng cho từng request và được xóa.
4. Vòng lặp dài có kiểm tra `getRemainingTimeInMillis()`.
5. Runtime là Java 21 trở lên và các dependency đạt phiên bản tối thiểu ở mục 7.
