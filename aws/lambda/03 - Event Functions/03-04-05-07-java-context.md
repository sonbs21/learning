# Using the Lambda context object to retrieve Java Event Function information

> Nguồn: **AWS Lambda Developer Guide — Using the Lambda context object to retrieve Java Event Function information**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-context.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 1. Context object

**📘 Theo docs AWS**

Khi Lambda chạy function, nó truyền một context object vào [handler](03-04-05-01-java-handler.md). Object này có các method và thuộc tính cung cấp thông tin về invocation, function và execution environment.

**Các method của context**

- `getRemainingTimeInMillis()` – Trả về số mili giây còn lại trước khi lần thực thi bị timeout.
- `getFunctionName()` – Trả về tên Lambda function.
- `getFunctionVersion()` – Trả về [version](03-07-15-configuration-versions.md) của function.
- `getInvokedFunctionArn()` – Trả về Amazon Resource Name (ARN) được dùng để gọi function. Cho biết bên gọi có chỉ định số version hoặc alias hay không.
- `getMemoryLimitInMB()` – Trả về lượng memory được cấp cho function.
- `getAwsRequestId()` – Trả về identifier của invocation request.
- `getLogGroupName()` – Trả về log group của function.
- `getLogStreamName()` – Trả về log stream của function instance.
- `getIdentity()` – (ứng dụng mobile) Trả về thông tin về Amazon Cognito identity đã ủy quyền cho request.
- `getClientContext()` – (ứng dụng mobile) Trả về client context mà ứng dụng client cung cấp cho Lambda.
- `getLogger()` – Trả về [logger object](03-04-05-08-java-logging.md) của function.

Ví dụ sau cho thấy một function dùng context object để truy cập Lambda logger.

**Ví dụ [Handler.java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic/src/main/java/example/Handler.java)**

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import java.util.Map;

// Handler value: example.Handler
public class Handler implements RequestHandler<Map<String,String>, Void>{

  @Override
  public Void handleRequest(Map<String,String> event, Context context)
  {
    LambdaLogger logger = context.getLogger();
    logger.log("EVENT TYPE: " + event.getClass());
    return null;
  }
}
```

Function ghi log kiểu class của event đến trước khi trả về `null`.

**Ví dụ log output**

```
EVENT TYPE: class java.util.LinkedHashMap
```

Interface của context object có trong thư viện [aws-lambda-java-core](https://github.com/aws/aws-lambda-java-libs/tree/master/aws-lambda-java-core). Bạn có thể implement interface này để tạo một context class dùng cho test. Ví dụ sau cho thấy một context class trả về giá trị giả cho hầu hết thuộc tính, cùng một test logger hoạt động được.

**Ví dụ [src/test/java/example/TestContext.java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic/src/test/java/example/TestContext.java)**

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.CognitoIdentity;
import com.amazonaws.services.lambda.runtime.ClientContext;
import com.amazonaws.services.lambda.runtime.LambdaLogger;

public class TestContext implements Context{

  public TestContext() {}
  public String getAwsRequestId(){
    return new String("495b12a8-xmpl-4eca-8168-160484189f99");
  }
  public String getLogGroupName(){
    return new String("/aws/lambda/my-function");
  }
  public String getLogStreamName(){
    return new String("2020/02/26/[$LATEST]704f8dxmpla04097b9134246b8438f1a");
  }
  public String getFunctionName(){
    return new String("my-function");
  }
  public String getFunctionVersion(){
    return new String("$LATEST");
  }
  public String getInvokedFunctionArn(){
    return new String("arn:aws:lambda:us-east-2:123456789012:function:my-function");
  }
  public CognitoIdentity getIdentity(){
    return null;
  }
  public ClientContext getClientContext(){
    return null;
  }
  public int getRemainingTimeInMillis(){
    return 300000;
  }
  public int getMemoryLimitInMB(){
    return 512;
  }
  public LambdaLogger getLogger(){
    return new TestLogger();
  }

}
```

Để biết thêm về logging, xem [Log and monitor Java Lambda Event Functions](03-04-05-08-java-logging.md).

**💡 Giải thích thêm**

- `Context` là **interface**, nên unit test có thể tự tạo `TestContext` và gọi thẳng handler, không cần chạy trên Lambda.
- `TestContext` dùng class `TestLogger`, nhưng trang này không in code của class đó. Bạn cần xem trong ứng dụng mẫu java-basic.

## 2. Context trong các ứng dụng mẫu

**📘 Theo docs AWS**

GitHub repository của guide này có các ứng dụng mẫu minh họa cách dùng context object. Mỗi ứng dụng mẫu có script để deploy và dọn dẹp dễ dàng, một template AWS Serverless Application Model (AWS SAM) và các tài nguyên hỗ trợ.

**Các ứng dụng Lambda mẫu bằng Java**

- [example-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/example-java) – Một Java Event Function minh họa cách dùng Lambda để xử lý đơn hàng. Function này cho thấy cách định nghĩa và deserialize một input event object tự tạo, dùng AWS SDK và xuất log.
- [java-basic](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-basic) – Tập hợp các Java function tối giản, có unit test và cấu hình logging thay đổi được.
- [java-events](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/java-events) – Tập hợp các Java function chứa code khung cho việc xử lý event từ nhiều dịch vụ như Amazon API Gateway, Amazon SQS và Amazon Kinesis. Các function này dùng phiên bản mới nhất của thư viện [aws-lambda-java-events](03-04-05-02-java-package.md) (3.0.0 trở lên). Các ví dụ này không cần AWS SDK làm dependency.
- [s3-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/s3-java) – Một Java function xử lý notification event từ Amazon S3 và dùng Java Class Library (JCL) để tạo thumbnail từ các file ảnh được upload.
- [layer-java](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/layer-java) – Một Java function minh họa cách dùng Lambda layer để đóng gói dependency tách biệt khỏi code function chính.
