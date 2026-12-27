# Log and monitor Java Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Log and monitor Java Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-logging.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo function xuất log](#1-tạo-function-xuất-log)
2. [Dùng advanced logging controls của Lambda với Java](#2-dùng-advanced-logging-controls-của-lambda-với-java)
3. [Logging nâng cao với Log4j2 và SLF4J](#3-logging-nâng-cao-với-log4j2-và-slf4j)
4. [Dùng công cụ và thư viện logging khác](#4-dùng-công-cụ-và-thư-viện-logging-khác)
5. [Structured logging với Powertools và AWS SAM](#5-structured-logging-với-powertools-và-aws-sam)
6. [Xem log trong Lambda console](#6-xem-log-trong-lambda-console)
7. [Xem log trong CloudWatch console](#7-xem-log-trong-cloudwatch-console)
8. [Xem log bằng AWS CLI](#8-xem-log-bằng-aws-cli)
9. [Xóa log](#9-xóa-log)
10. [Code logging mẫu](#10-code-logging-mẫu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda tự động giám sát Lambda function và gửi các log entry tới Amazon CloudWatch. Lambda function của bạn đi kèm một CloudWatch Logs log group và một log stream cho mỗi instance của function. Môi trường runtime của Lambda gửi chi tiết về mỗi invocation và các output khác từ code function tới log stream. Để biết thêm về CloudWatch Logs, xem [Sending Lambda Event Function logs to CloudWatch Logs](03-10-02-03-00-monitoring-cloudwatchlogs.md).

Để xuất log từ code function, bạn có thể dùng các method của [java.lang.System](https://docs.oracle.com/javase/8/docs/api/java/lang/System.html), hoặc bất kỳ logging module nào ghi ra stdout hoặc stderr.

## 1. Tạo function xuất log

**📘 Theo docs AWS**

Để xuất log từ code function, bạn có thể dùng các method của [java.lang.System](https://docs.oracle.com/javase/8/docs/api/java/lang/System.html), hoặc bất kỳ logging module nào ghi ra `stdout` hoặc `stderr`. Thư viện [aws-lambda-java-core](03-04-05-02-java-package.md) cung cấp một logger class tên `LambdaLogger`, truy cập được từ context object. Logger class này hỗ trợ log nhiều dòng.

Ví dụ sau dùng logger `LambdaLogger` do context object cung cấp.

**Ví dụ Handler.java**

```
// Handler value: example.Handler
public class Handler implements RequestHandler<Object, String>{
  Gson gson = new GsonBuilder().setPrettyPrinting().create();
  @Override
  public String handleRequest(Object event, Context context)
  {
    LambdaLogger logger = context.getLogger();
    String response = new String("SUCCESS");
    // log execution details
    logger.log("ENVIRONMENT VARIABLES: " + gson.toJson(System.getenv()));
    logger.log("CONTEXT: " + gson.toJson(context));
    // process event
    logger.log("EVENT: " + gson.toJson(event));
    return response;
  }
}
```

**Ví dụ định dạng log**

```
START RequestId: 6bc28136-xmpl-4365-b021-0ce6b2e64ab0 Version: $LATEST
ENVIRONMENT VARIABLES: 
{
    "_HANDLER": "example.Handler",
    "AWS_EXECUTION_ENV": "AWS_Lambda_java8",
    "AWS_LAMBDA_FUNCTION_MEMORY_SIZE": "512",
    ...
}
CONTEXT: 
{
    "memoryLimit": 512,
    "awsRequestId": "6bc28136-xmpl-4365-b021-0ce6b2e64ab0",
    "functionName": "java-console",
    ...
}
EVENT:
{
  "records": [
    {
      "messageId": "19dd0b57-xmpl-4ac1-bd88-01bbb068cb78",
      "receiptHandle": "MessageReceiptHandle",
      "body": "Hello from SQS!",
       ...
    }
  ]
}
END RequestId: 6bc28136-xmpl-4365-b021-0ce6b2e64ab0
REPORT RequestId: 6bc28136-xmpl-4365-b021-0ce6b2e64ab0	Duration: 198.50 ms	Billed Duration: 724 ms	Memory Size: 512 MB	Max Memory Used: 90 MB	Init Duration: 524.75 ms
```

Java runtime ghi các dòng `START`, `END` và `REPORT` cho mỗi invocation. Dòng report cung cấp các chi tiết sau:

**Các trường dữ liệu trong dòng REPORT**

- **RequestId** – Request ID duy nhất của invocation.
- **Duration** – Lượng thời gian handler method của function dùng để xử lý event.
- **Billed Duration** – Lượng thời gian tính tiền cho invocation.
- **Memory Size** – Lượng memory cấp cho function.
- **Max Memory Used** – Lượng memory function đã dùng. Khi các invocation dùng chung một execution environment, Lambda báo lượng memory tối đa đã dùng qua tất cả invocation. Vì vậy giá trị báo cáo có thể cao hơn mong đợi.
- **Init Duration** – Với request đầu tiên được phục vụ, đây là lượng thời gian runtime cần để nạp function và chạy code bên ngoài handler method.
- **XRAY TraceId** – Với các request được trace, đây là [AWS X-Ray trace ID](03-10-04-services-xray.md).
- **SegmentId** – Với các request được trace, đây là X-Ray segment ID.
- **Sampled** – Với các request được trace, đây là kết quả lấy mẫu.

## 2. Dùng advanced logging controls của Lambda với Java

**📘 Theo docs AWS**

Để kiểm soát tốt hơn cách log của function được thu thập, xử lý và tiêu thụ, bạn có thể cấu hình các tùy chọn logging sau cho những Java runtime được hỗ trợ:

- **Log format** - chọn giữa định dạng plain text và structured JSON cho log của function
- **Log level** - với log ở định dạng JSON, chọn mức chi tiết của log mà Lambda gửi tới CloudWatch, như ERROR, DEBUG hoặc INFO
- **Log group** - chọn CloudWatch log group mà function gửi log tới

Để biết thêm về các tùy chọn này và cách cấu hình function, xem [Configuring advanced logging controls for Lambda Event Functions](03-10-02-00-monitoring-logs.md).

Để dùng các tùy chọn log format và log level với Java Lambda function, xem hướng dẫn trong các phần sau.

### 2.1 Dùng định dạng log structured JSON với Java

Nếu bạn chọn JSON làm log format của function, Lambda gửi log xuất qua class `LambdaLogger` dưới dạng structured JSON. Mỗi JSON log object chứa ít nhất bốn cặp key-value với các key sau:

- `"timestamp"` - thời điểm log message được tạo
- `"level"` - log level gán cho message
- `"message"` - nội dung của log message
- `"AWSrequestId"` - request ID duy nhất của invocation

Tùy phương pháp logging bạn dùng, log output của function ở định dạng JSON cũng có thể chứa thêm các cặp key-value khác.

Để gán level cho log tạo bằng logger `LambdaLogger`, bạn cần truyền tham số `LogLevel` trong lệnh logging, như ví dụ sau.

**Ví dụ code logging bằng Java**

```Java
LambdaLogger logger = context.getLogger();
logger.log("This is a debug log", LogLevel.DEBUG);
```

Log output của code ví dụ này sẽ được ghi vào CloudWatch Logs như sau:

**Ví dụ bản ghi log JSON**

```JSON
{
    "timestamp":"2023-11-01T00:21:51.358Z",
    "level":"DEBUG",
    "message":"This is a debug log",
    "AWSrequestId":"93f25699-2cbf-4976-8f94-336a0aa98c6f"
}
```

Nếu bạn không gán level cho log output, Lambda tự động gán level INFO.

Nếu code của bạn đã dùng một thư viện logging khác để tạo structured log dạng JSON, bạn không cần thay đổi gì. Lambda không mã hóa lại lần nữa những log đã ở dạng JSON. Kể cả khi bạn cấu hình function dùng log format JSON, log output vẫn xuất hiện trong CloudWatch theo cấu trúc JSON bạn định nghĩa.

### 2.2 Dùng log-level filtering với Java

Để AWS Lambda lọc application log theo log level, function phải dùng log định dạng JSON. Bạn có thể đạt được điều này bằng hai cách:

- Tạo log output bằng `LambdaLogger` tiêu chuẩn và cấu hình function dùng log format JSON. Khi đó Lambda lọc log output bằng cặp key-value "level" trong JSON object mô tả ở [mục 2.1](#21-dùng-định-dạng-log-structured-json-với-java). Để biết cách cấu hình log format của function, xem [Configuring advanced logging controls for Lambda Event Functions](03-10-02-00-monitoring-logs.md).
- Dùng thư viện hoặc phương pháp logging khác để tạo structured log dạng JSON trong code, có cặp key-value "level" định nghĩa level của log output. Bạn có thể dùng bất kỳ thư viện logging nào ghi được log JSON ra `stdout` hoặc `stderr`. Ví dụ, bạn có thể dùng Powertools for AWS Lambda hoặc package Log4j2 để tạo log output dạng JSON có cấu trúc. Tìm hiểu thêm ở [mục 5](#5-structured-logging-với-powertools-và-aws-sam) và [mục 3](#3-logging-nâng-cao-với-log4j2-và-slf4j).

Khi cấu hình function dùng log-level filtering, bạn phải chọn một trong các mức sau cho log mà bạn muốn Lambda gửi tới CloudWatch Logs:

| Log level | Cách dùng tiêu chuẩn |
| --- | --- |
| TRACE (chi tiết nhất) | Thông tin chi tiết nhất, dùng để lần theo đường thực thi của code |
| DEBUG | Thông tin chi tiết để debug hệ thống |
| INFO | Thông báo ghi lại hoạt động bình thường của function |
| WARN | Thông báo về lỗi tiềm ẩn, có thể dẫn đến hành vi ngoài ý muốn nếu không xử lý |
| ERROR | Thông báo về vấn đề khiến code không hoạt động như mong đợi |
| FATAL (ít chi tiết nhất) | Thông báo về lỗi nghiêm trọng khiến ứng dụng ngừng hoạt động |

Để Lambda lọc log của function, bạn cũng phải đưa cặp key-value `"timestamp"` vào JSON log output. Thời gian phải ở định dạng timestamp [RFC 3339](https://www.ietf.org/rfc/rfc3339.txt) hợp lệ. Nếu bạn không cung cấp timestamp hợp lệ, Lambda gán cho log level INFO và thêm timestamp cho bạn.

Lambda gửi log ở level đã chọn và thấp hơn tới CloudWatch. Ví dụ, nếu bạn cấu hình log level là WARN, Lambda gửi log ở các level WARN, ERROR và FATAL.

**💡 Giải thích thêm**

- "Level thấp hơn" ở đây nghĩa là **ít chi tiết hơn**, tức các dòng nằm **bên dưới** trong bảng. Chọn WARN thì nhận WARN, ERROR, FATAL, và bỏ TRACE, DEBUG, INFO.
- Lọc theo level chỉ hoạt động khi log là JSON có đủ `level` và `timestamp`.

## 3. Logging nâng cao với Log4j2 và SLF4J

**📘 Theo docs AWS**

> **Lưu ý**
>
> AWS Lambda không kèm Log4j2 trong managed runtime hoặc base container image. Vì vậy chúng không bị ảnh hưởng bởi các vấn đề mô tả trong CVE-2021-44228, CVE-2021-45046 và CVE-2021-45105.
>
> Với trường hợp function của khách hàng có phiên bản Log4j2 bị ảnh hưởng, chúng tôi đã áp dụng một thay đổi cho Java [managed runtime](03-05-00-lambda-runtimes.md) và [base container image](03-04-05-03-java-image.md) của Lambda, giúp giảm thiểu các vấn đề trong CVE-2021-44228, CVE-2021-45046 và CVE-2021-45105. Do thay đổi này, khách hàng dùng Log4J2 có thể thấy thêm một log entry tương tự "`Transforming org/apache/logging/log4j/core/lookup/JndiLookup (java.net.URLClassLoader@...)`". Mọi chuỗi log tham chiếu tới jndi mapper trong output của Log4J2 được thay bằng "`Patched JndiLookup::lookup()`".
>
> Độc lập với thay đổi này, chúng tôi đặc biệt khuyến khích mọi khách hàng có function dùng Log4j2 cập nhật lên phiên bản mới nhất. Cụ thể, khách hàng dùng thư viện aws-lambda-java-log4j2 trong function nên cập nhật lên phiên bản 1.5.0 (trở lên) và deploy lại function. Phiên bản này cập nhật các dependency Log4j2 bên dưới lên 2.17.0 (trở lên). Bản binary aws-lambda-java-log4j2 đã cập nhật có tại [Maven repository](https://repo1.maven.org/maven2/com/amazonaws/aws-lambda-java-log4j2/), và source code có trên [Github](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-log4j2).
>
> Cuối cùng, lưu ý rằng **không** được dùng các thư viện liên quan tới **aws-lambda-java-log4j (v1.0.0 hoặc 1.0.1)** trong **bất kỳ** hoàn cảnh nào. Các thư viện này liên quan tới log4j phiên bản 1.x, đã hết vòng đời từ năm 2015. Chúng không được hỗ trợ, không được bảo trì, không được vá, và có các lỗ hổng bảo mật đã biết.

Để tùy chỉnh log output, hỗ trợ logging trong unit test và ghi log các lời gọi AWS SDK, hãy dùng Apache Log4j2 với SLF4J. Log4j là thư viện logging cho chương trình Java, cho phép bạn cấu hình log level và dùng các thư viện appender. SLF4J là thư viện facade, cho phép bạn đổi thư viện đang dùng mà không phải sửa code function.

Để thêm request ID vào log của function, dùng appender trong thư viện [aws-lambda-java-log4j2](03-04-05-02-java-package.md).

**Ví dụ [src/main/resources/log4j2.xml](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java/src/main/resources/log4j2.xml) – Cấu hình appender**

```
<Configuration>
  <Appenders>
    <Lambda name="Lambda" format="${env:AWS_LAMBDA_LOG_FORMAT:-TEXT}">
       <LambdaTextFormat>
         <PatternLayout>
             <pattern>%d{yyyy-MM-dd HH:mm:ss} %X{AWSRequestId} %-5p %c{1} - %m%n </pattern>
         </PatternLayout>
       </LambdaTextFormat>
       <LambdaJSONFormat>
         <JsonTemplateLayout eventTemplateUri="classpath:LambdaLayout.json" />
       </LambdaJSONFormat>
     </Lambda>
   </Appenders>
   <Loggers>
     <Root level="${env:AWS_LAMBDA_LOG_LEVEL:-INFO}">
       <AppenderRef ref="Lambda"/>
     </Root>
     <Logger name="software.amazon.awssdk" level="WARN" />
     <Logger name="software.amazon.awssdk.request" level="DEBUG" />
   </Loggers>
 </Configuration>
```

Bạn có thể quyết định cách cấu hình log Log4j2 cho output dạng plain text hoặc JSON bằng cách chỉ định layout bên trong tag `<LambdaTextFormat>` và `<LambdaJSONFormat>`.

Trong ví dụ này, ở chế độ text, mỗi dòng được thêm vào phía trước ngày, giờ, request ID, log level và tên class. Ở chế độ JSON, `<JsonTemplateLayout>` được dùng với một cấu hình đi kèm thư viện `aws-lambda-java-log4j2`.

SLF4J là thư viện facade cho logging trong code Java. Trong code function, bạn dùng SLF4J logger factory để lấy một logger có các method theo log level như `info()` và `warn()`. Trong cấu hình build, bạn đưa thư viện logging và SLF4J adapter vào classpath. Bằng cách đổi thư viện trong cấu hình build, bạn đổi được loại logger mà không cần sửa code function. SLF4J là bắt buộc để thu log từ SDK for Java.

Trong code ví dụ sau, handler class dùng SLF4J để lấy logger.

**Ví dụ [src/main/java/example/HandlerS3.java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events/src/main/java/example/HandlerS3.java) – Logging với SLF4J**

```java
package example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.S3Event;

import static org.apache.logging.log4j.CloseableThreadContext.put;


public class HandlerS3 implements RequestHandler<S3Event, String>{
    private static final Logger logger = LoggerFactory.getLogger(HandlerS3.class);

    @Override
    public String handleRequest(S3Event event, Context context) {
        for(var record : event.getRecords()) {
            try (var loggingCtx = put("awsRegion", record.getAwsRegion())) {
                loggingCtx.put("eventName", record.getEventName());
                loggingCtx.put("bucket", record.getS3().getBucket().getName());
                loggingCtx.put("key", record.getS3().getObject().getKey());

                logger.info("Handling s3 event");
            }
        }

        return "Ok";
    }
}
```

Code này tạo log output như sau:

**Ví dụ định dạng log**

```JSON
{
    "timestamp": "2023-11-15T16:56:00.815Z",
    "level": "INFO",
    "message": "Handling s3 event",
    "logger": "example.HandlerS3",
    "AWSRequestId": "0bced576-3936-4e5a-9dcd-db9477b77f97",
    "awsRegion": "eu-south-1",
    "bucket": "java-logging-test-input-bucket",
    "eventName": "ObjectCreated:Put",
    "key": "test-folder/"
}
```

Cấu hình build dùng runtime dependency cho Lambda appender và SLF4J adapter, và implementation dependency cho Log4j2.

**Ví dụ build.gradle – Dependency cho logging**

```
dependencies {
    ...
    'com.amazonaws:aws-lambda-java-log4j2:[1.6.0,)',
    'com.amazonaws:aws-lambda-java-events:[3.11.3,)',
    'org.apache.logging.log4j:log4j-layout-template-json:[2.17.1,)',
    'org.apache.logging.log4j:log4j-slf4j2-impl:[2.19.0,)',
    ...
}
```

Khi bạn chạy code ở local để test, context object với Lambda logger không có sẵn, và không có request ID để Lambda appender dùng. Để xem các cấu hình test ví dụ, xem các ứng dụng mẫu ở phần tiếp theo.

**💡 Giải thích thêm**

- **SLF4J** là "ổ cắm" chung mà code của bạn gọi tới. **Log4j2** là "thiết bị" thật sự ghi log. Đổi thiết bị thì chỉ sửa dependency, không sửa code.
- **Appender** là phần quyết định log được ghi ra đâu và định dạng thế nào. `aws-lambda-java-log4j2` là appender dành cho Lambda, có thêm request ID.
- Đoạn `build.gradle` của docs thiếu từ khóa `implementation`/`runtimeOnly` trước mỗi dòng, nên không copy chạy nguyên văn được.

## 4. Dùng công cụ và thư viện logging khác

**📘 Theo docs AWS**

[Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java/) là bộ công cụ cho developer để triển khai các best practice Serverless và tăng tốc độ phát triển. [Logging utility](https://docs.aws.amazon.com/powertools/java/latest/core/logging/) cung cấp một logger tối ưu cho Lambda, chứa thêm thông tin về context của function trên tất cả function, với output có cấu trúc dạng JSON. Dùng utility này để:

- Thu các trường chính từ Lambda context, cold start, và cấu trúc hóa log output thành JSON
- Ghi log các invocation event khi được yêu cầu (mặc định tắt)
- Chỉ in toàn bộ log cho một tỷ lệ phần trăm invocation thông qua log sampling (mặc định tắt)
- Thêm key bổ sung vào structured log ở bất kỳ thời điểm nào
- Dùng log formatter tự viết (Bring Your Own Formatter) để xuất log theo cấu trúc tương thích với Logging RFC của tổ chức bạn

## 5. Structured logging với Powertools và AWS SAM

**📘 Theo docs AWS**

Làm theo các bước dưới đây để tải, build và deploy một ứng dụng Java Hello World mẫu, có tích hợp các module [Powertools for AWS Lambda (Java)](https://docs.aws.amazon.com/powertools/java/latest/), bằng AWS SAM. Ứng dụng này triển khai một API backend cơ bản và dùng Powertools để phát log, metric và trace. Nó gồm một Amazon API Gateway endpoint và một Lambda Event Function. Khi bạn gửi GET request tới API Gateway endpoint, Lambda function được gọi, gửi log và metric tới CloudWatch bằng Embedded Metric Format, và gửi trace tới AWS X-Ray. Function trả về thông điệp `hello world`.

**Điều kiện tiên quyết**

Để hoàn thành các bước trong phần này, bạn phải có:

- Java 11
- [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)
- [AWS SAM CLI version 1.75 trở lên](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-install.html). Nếu bạn có phiên bản AWS SAM CLI cũ hơn, xem [Upgrading the AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/manage-sam-cli-versions.html#manage-sam-cli-versions-upgrade).

**Deploy ứng dụng AWS SAM mẫu**

1. Khởi tạo ứng dụng bằng template Hello World Java.

```
sam init --app-template hello-world-powertools-java --name sam-app --package-type Zip --runtime java11 --no-tracing
```

2. Build ứng dụng.

```
cd sam-app && sam build
```

3. Deploy ứng dụng.

```
sam deploy --guided
```

4. Làm theo các câu hỏi trên màn hình. Để chấp nhận các tùy chọn mặc định, nhấn `Enter`.

   > **Lưu ý**
   >
   > Với câu hỏi **HelloWorldFunction may not have authorization defined, Is this okay?**, hãy nhớ nhập `y`.

5. Lấy URL của ứng dụng đã deploy:

```
aws cloudformation describe-stacks --stack-name sam-app --query 'Stacks[0].Outputs[?OutputKey==`HelloWorldApi`].OutputValue' --output text
```

6. Gọi API endpoint:

```
curl -X GET <URL_FROM_PREVIOUS_STEP>
```

   Nếu thành công, bạn sẽ thấy response sau:

```
{"message":"hello world"}
```

7. Để lấy log của function, chạy [sam logs](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-logs.html). Xem thêm [Working with logs](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-logging.html) trong *AWS Serverless Application Model Developer Guide*.

```
sam logs --stack-name sam-app
```

   Log output trông như sau:

```
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:34.095000 INIT_START Runtime Version: java:11.v15    Runtime Version ARN: arn:aws:lambda:eu-central-1::runtime:0a25e3e7a1cc9ce404bc435eeb2ad358d8fa64338e618d0c224fe509403583ca
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:34.114000 Picked up JAVA_TOOL_OPTIONS: -XX:+TieredCompilation -XX:TieredStopAtLevel=1
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:34.793000 Transforming org/apache/logging/log4j/core/lookup/JndiLookup (lambdainternal.CustomerClassLoader@1a6c5a9e)
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:35.252000 START RequestId: 7fcf1548-d2d4-41cd-a9a8-6ae47c51f765 Version: $LATEST
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:36.531000 {
  "_aws": {
    "Timestamp": 1675416276051,
    "CloudWatchMetrics": [
      {
        "Namespace": "sam-app-powerools-java",
        "Metrics": [
          {
            "Name": "ColdStart",
            "Unit": "Count"
          }
        ],
        "Dimensions": [
          [
            "Service",
            "FunctionName"
          ]
        ]
      }
    ]
  },
  "function_request_id": "7fcf1548-d2d4-41cd-a9a8-6ae47c51f765",
  "traceId": "Root=1-63dcd2d1-25f90b9d1c753a783547f4dd;Parent=e29684c1be352ce4;Sampled=1",
  "FunctionName": "sam-app-HelloWorldFunction-y9Iu1FLJJBGD",
  "functionVersion": "$LATEST",
  "ColdStart": 1.0,
  "Service": "service_undefined",
  "logStreamId": "2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81",
  "executionEnvironment": "AWS_Lambda_java11"
}
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:36.974000 Feb 03, 2023 9:24:36 AM com.amazonaws.xray.AWSXRayRecorder <init>
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:36.993000 Feb 03, 2023 9:24:36 AM com.amazonaws.xray.config.DaemonConfiguration <init>
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:36.993000 INFO: Environment variable AWS_XRAY_DAEMON_ADDRESS is set. Emitting to daemon on address XXXX.XXXX.XXXX.XXXX:2000.
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:37.331000 09:24:37.294 [main] INFO  helloworld.App - {"version":null,"resource":"/hello","path":"/hello/","httpMethod":"GET","headers":{"Accept":"*/*","CloudFront-Forwarded-Proto":"https","CloudFront-Is-Desktop-Viewer":"true","CloudFront-Is-Mobile-Viewer":"false","CloudFront-Is-SmartTV-Viewer":"false","CloudFront-Is-Tablet-Viewer":"false","CloudFront-Viewer-ASN":"16509","CloudFront-Viewer-Country":"IE","Host":"XXXX.execute-api.eu-central-1.amazonaws.com","User-Agent":"curl/7.86.0","Via":"2.0 f0300a9921a99446a44423d996042050.cloudfront.net (CloudFront)","X-Amz-Cf-Id":"t9W5ByT11HaY33NM8YioKECn_4eMpNsOMPfEVRczD7T1RdhbtiwV1Q==","X-Amzn-Trace-Id":"Root=1-63dcd2d1-25f90b9d1c753a783547f4dd","X-Forwarded-For":"XX.XXX.XXX.XX, XX.XXX.XXX.XX","X-Forwarded-Port":"443","X-Forwarded-Proto":"https"},"multiValueHeaders":{"Accept":["*/*"],"CloudFront-Forwarded-Proto":["https"],"CloudFront-Is-Desktop-Viewer":["true"],"CloudFront-Is-Mobile-Viewer":["false"],"CloudFront-Is-SmartTV-Viewer":["false"],"CloudFront-Is-Tablet-Viewer":["false"],"CloudFront-Viewer-ASN":["16509"],"CloudFront-Viewer-Country":["IE"],"Host":["XXXX.execute-api.eu-central-1.amazonaws.com"],"User-Agent":["curl/7.86.0"],"Via":["2.0 f0300a9921a99446a44423d996042050.cloudfront.net (CloudFront)"],"X-Amz-Cf-Id":["t9W5ByT11HaY33NM8YioKECn_4eMpNsOMPfEVRczD7T1RdhbtiwV1Q=="],"X-Amzn-Trace-Id":["Root=1-63dcd2d1-25f90b9d1c753a783547f4dd"],"X-Forwarded-For":["XXX, XXX"],"X-Forwarded-Port":["443"],"X-Forwarded-Proto":["https"]},"queryStringParameters":null,"multiValueQueryStringParameters":null,"pathParameters":null,"stageVariables":null,"requestContext":{"accountId":"XXX","stage":"Prod","resourceId":"at73a1","requestId":"ba09ecd2-acf3-40f6-89af-fad32df67597","operationName":null,"identity":{"cognitoIdentityPoolId":null,"accountId":null,"cognitoIdentityId":null,"caller":null,"apiKey":null,"principalOrgId":null,"sourceIp":"54.240.197.236","cognitoAuthenticationType":null,"cognitoAuthenticationProvider":null,"userArn":null,"userAgent":"curl/7.86.0","user":null,"accessKey":null},"resourcePath":"/hello","httpMethod":"GET","apiId":"XXX","path":"/Prod/hello/","authorizer":null},"body":null,"isBase64Encoded":false}
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:37.351000 09:24:37.351 [main] INFO  helloworld.App - Retrieving https://checkip.amazonaws.com
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:39.313000 {
  "function_request_id": "7fcf1548-d2d4-41cd-a9a8-6ae47c51f765",
  "traceId": "Root=1-63dcd2d1-25f90b9d1c753a783547f4dd;Parent=e29684c1be352ce4;Sampled=1",
  "xray_trace_id": "1-63dcd2d1-25f90b9d1c753a783547f4dd",
  "functionVersion": "$LATEST",
  "Service": "service_undefined",
  "logStreamId": "2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81",
  "executionEnvironment": "AWS_Lambda_java11"
}
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:39.371000 END RequestId: 7fcf1548-d2d4-41cd-a9a8-6ae47c51f765
2025/09/03/[$LATEST]851411a899b545eea2cffeba4cfbec81 2023-02-03T09:24:39.371000 REPORT RequestId: 7fcf1548-d2d4-41cd-a9a8-6ae47c51f765    Duration: 4118.98 ms    Billed Duration: 5275 ms    Memory Size: 512 MB    Max Memory Used: 152 MB    Init Duration: 1155.47 ms    
XRAY TraceId: 1-63dcd2d1-25f90b9d1c753a783547f4dd    SegmentId: 3a028fee19b895cb    Sampled: true
```

8. Đây là một API endpoint public, truy cập được qua internet. Chúng tôi khuyến nghị xóa endpoint sau khi test.

```
sam delete
```

### Quản lý thời gian giữ log

Log group không tự động bị xóa khi bạn xóa function. Để tránh lưu log vô thời hạn, hãy xóa log group, hoặc cấu hình một khoảng thời gian giữ log (retention period), sau đó CloudWatch tự động xóa log. Để thiết lập log retention, thêm nội dung sau vào AWS SAM template:

```yaml
Resources:
  HelloWorldFunction:
    Type: AWS::Serverless::Function
    Properties:
      # Omitting other properties

  LogGroup:
    Type: AWS::Logs::LogGroup
    Properties:
      LogGroupName: !Sub "/aws/lambda/${HelloWorldFunction}"
      RetentionInDays: 7
```

## 6. Xem log trong Lambda console

**📘 Theo docs AWS**

Bạn có thể dùng Lambda console để xem log output sau khi gọi một Lambda Event Function.

Nếu code của bạn test được từ trình soạn thảo **Code** nhúng sẵn, bạn sẽ thấy log trong **execution results**. Khi dùng tính năng test của console để gọi function, bạn sẽ thấy **Log output** trong phần **Details**.

## 7. Xem log trong CloudWatch console

**📘 Theo docs AWS**

Bạn có thể dùng Amazon CloudWatch console để xem log của mọi invocation.

**Để xem log trên CloudWatch console**

1. Mở [trang Log groups](https://console.aws.amazon.com/cloudwatch/home?#logs:) trên CloudWatch console.
2. Chọn log group của function (**/aws/lambda/your-function-name**).
3. Chọn một log stream.

Mỗi log stream tương ứng với một [instance của function](03-01-01-02-lambda-runtime-environment.md). Một log stream xuất hiện khi bạn cập nhật Lambda function, và khi có thêm instance được tạo để xử lý các invocation đồng thời. Để tìm log của một invocation cụ thể, chúng tôi khuyến nghị instrument function bằng AWS X-Ray. X-Ray ghi chi tiết về request và log stream vào trace.

## 8. Xem log bằng AWS CLI

**📘 Theo docs AWS**

AWS CLI là công cụ mã nguồn mở để tương tác với các dịch vụ AWS bằng lệnh trong command line shell. Để hoàn thành các bước trong phần này, bạn phải có [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

Bạn có thể dùng [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/cli-chap-welcome.html) để lấy log của một invocation bằng tùy chọn lệnh `--log-type`. Response chứa trường `LogResult` với tối đa 4 KB log của invocation, mã hóa base64.

**Ví dụ: lấy log ID**

Ví dụ sau cho thấy cách lấy *log ID* từ trường `LogResult` của function tên `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 200,
    "LogResult": "U1RBUlQgUmVxdWVzdElkOiA4N2QwNDRiOC1mMTU0LTExZTgtOGNkYS0yOTc0YzVlNGZiMjEgVmVyc2lvb...",
    "ExecutedVersion": "$LATEST"
}
```

**Ví dụ: giải mã log**

Trong cùng command prompt, dùng tiện ích `base64` để giải mã log. Ví dụ sau cho thấy cách lấy log mã hóa base64 của `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail \
--query 'LogResult' --output text --cli-binary-format raw-in-base64-out | base64 --decode
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

Bạn sẽ thấy output sau:

```
START RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8 Version: $LATEST
"AWS_SESSION_TOKEN": "AgoJb3JpZ2luX2VjELj...", "_X_AMZN_TRACE_ID": "Root=1-5d02e5ca-f5792818b6fe8368e5b51d50;Parent=191db58857df8395;Sampled=0"",ask/lib:/opt/lib",
END RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8
REPORT RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8  Duration: 79.67 ms      Billed Duration: 80 ms         Memory Size: 128 MB     Max Memory Used: 73 MB
```

Tiện ích `base64` có sẵn trên Linux, macOS và [Ubuntu on Windows](https://docs.microsoft.com/en-us/windows/wsl/install-win10). Người dùng macOS có thể cần dùng `base64 -D`.

**Ví dụ: script get-logs.sh**

Trong cùng command prompt, dùng script sau để tải năm log event gần nhất. Script dùng `sed` để xóa dấu ngoặc kép khỏi file output, và chờ 15 giây để log kịp xuất hiện. Output gồm response từ Lambda và output của lệnh `get-log-events`.

Copy nội dung code mẫu sau và lưu trong thư mục project Lambda với tên `get-logs.sh`.

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2, như đã nói ở trên.

```
#!/bin/bash
aws lambda invoke --function-name my-function --cli-binary-format raw-in-base64-out --payload '{"key": "value"}' out
sed -i'' -e 's/"//g' out
sleep 15
aws logs get-log-events --log-group-name /aws/lambda/my-function --log-stream-name stream1 --limit 5
```

**Ví dụ: chỉ dành cho macOS và Linux**

Trong cùng command prompt, người dùng macOS và Linux có thể cần chạy lệnh sau để đảm bảo script thực thi được.

```
chmod -R 755 get-logs.sh
```

**Ví dụ: lấy năm log event gần nhất**

Trong cùng command prompt, chạy script sau để lấy năm log event gần nhất.

```
./get-logs.sh
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 200,
    "ExecutedVersion": "$LATEST"
}
{
    "events": [
        {
            "timestamp": 1559763003171,
            "message": "START RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf Version: $LATEST\n",
            "ingestionTime": 1559763003309
        },
        {
            "timestamp": 1559763003173,
            "message": "2019-06-05T19:30:03.173Z\t4ce9340a-b765-490f-ad8a-02ab3415e2bf\tINFO\tENVIRONMENT VARIABLES\r{\r  \"AWS_LAMBDA_FUNCTION_VERSION\": \"$LATEST\",\r ...",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003173,
            "message": "2019-06-05T19:30:03.173Z\t4ce9340a-b765-490f-ad8a-02ab3415e2bf\tINFO\tEVENT\r{\r  \"key\": \"value\"\r}\n",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003218,
            "message": "END RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf\n",
            "ingestionTime": 1559763018353
        },
        {
            "timestamp": 1559763003218,
            "message": "REPORT RequestId: 4ce9340a-b765-490f-ad8a-02ab3415e2bf\tDuration: 26.73 ms\tBilled Duration: 27 ms \tMemory Size: 128 MB\tMax Memory Used: 75 MB\t\n",
            "ingestionTime": 1559763018353
        }
    ],
    "nextForwardToken": "f/34783877304859518393868359594929986069206639495374241795",
    "nextBackwardToken": "b/34783877303811383369537420289090800615709599058929582080"
}
```

## 9. Xóa log

**📘 Theo docs AWS**

Log group không tự động bị xóa khi bạn xóa function. Để tránh lưu log vô thời hạn, hãy xóa log group, hoặc [cấu hình retention period](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html#SettingLogRetention), sau thời gian đó log tự động bị xóa.

## 10. Code logging mẫu

**📘 Theo docs AWS**

GitHub repository của guide này có các ứng dụng mẫu minh họa nhiều cấu hình logging khác nhau. Mỗi ứng dụng mẫu có script để deploy và dọn dẹp dễ dàng, một AWS SAM template và các tài nguyên hỗ trợ.

**Các ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một input event object tự tạo, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Tập hợp các Java function tối giản, có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Tập hợp các Java function chứa code khung cho việc xử lý event từ nhiều dịch vụ như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](03-04-05-02-java-package.md) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý notification event từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách biệt khỏi code function chính.

Ứng dụng mẫu `java-basic` cho thấy một cấu hình logging tối giản, có hỗ trợ test logging. Handler code dùng logger `LambdaLogger` do context object cung cấp. Khi test, ứng dụng dùng class `TestLogger` tự viết, implement interface `LambdaLogger` bằng logger Log4j2. Nó dùng SLF4J làm facade để tương thích với AWS SDK. Các thư viện logging bị loại khỏi output của bản build để giữ deployment package nhỏ.
