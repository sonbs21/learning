# Maximize Lambda SnapStart performance

> Nguồn: **AWS Lambda Developer Guide — Maximize Lambda SnapStart performance**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-best-practices.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các mục Python và .NET của phần tinh chỉnh hiệu năng; chỉ giữ Java.

---

## Mục lục

1. [Tinh chỉnh hiệu năng](#1-tinh-chỉnh-hiệu-năng)
   - [1.1. Java](#11-java)
2. [Best practice về mạng](#2-best-practice-về-mạng)

---

## 1. Tinh chỉnh hiệu năng

**📘 Theo docs AWS**

Để tận dụng tối đa SnapStart, hãy cân nhắc các khuyến nghị tối ưu code sau cho runtime của bạn.

> **Lưu ý**
>
> SnapStart hoạt động tốt nhất với các function được invoke ở quy mô lớn. Các function ít được invoke có thể không đạt được cùng mức cải thiện hiệu năng.

### 1.1. Java

**📘 Theo docs AWS**

Để tận dụng tối đa SnapStart, chúng tôi khuyến nghị bạn nạp trước các dependency và khởi tạo các tài nguyên góp vào độ trễ khởi động trong code khởi tạo thay vì trong Event Function handler. Việc này đưa độ trễ do nạp class nặng ra khỏi luồng invoke, tối ưu hiệu năng khởi động với SnapStart.

Nếu bạn không thể nạp trước dependency hoặc tài nguyên trong lúc khởi tạo, chúng tôi khuyến nghị bạn nạp trước chúng bằng các invocation giả. Để làm vậy, hãy cập nhật code function handler như trong ví dụ sau, lấy từ [function pet store](https://github.com/awslabs/aws-serverless-java-container/tree/main/samples/spring/pet-store) trong repository GitHub AWS Labs.

```
private static SpringLambdaContainerHandler<AwsProxyRequest, AwsProxyResponse> handler;
  static {
      try {
          handler = SpringLambdaContainerHandler.getAwsProxyHandler(PetStoreSpringAppConfig.class);

          // Use the onStartup method of the handler to register the custom filter
          handler.onStartup(servletContext -> {
              FilterRegistration.Dynamic registration = servletContext.addFilter("CognitoIdentityFilter", CognitoIdentityFilter.class);
              registration.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, "/*");
          });

          // Send a fake Amazon API Gateway request to the handler to load classes ahead of time
          ApiGatewayRequestIdentity identity = new ApiGatewayRequestIdentity();
          identity.setApiKey("foo");
          identity.setAccountId("foo");
          identity.setAccessKey("foo");

          AwsProxyRequestContext reqCtx = new AwsProxyRequestContext();
          reqCtx.setPath("/pets");
          reqCtx.setStage("default");
          reqCtx.setAuthorizer(null);
          reqCtx.setIdentity(identity);

          AwsProxyRequest req = new AwsProxyRequest();
          req.setHttpMethod("GET");
          req.setPath("/pets");
          req.setBody("");
          req.setRequestContext(reqCtx);

          Context ctx = new TestContext();
          handler.proxy(req, ctx);


      } catch (ContainerInitializationException e) {
          // if we fail here. We re-throw the exception to force another cold start
          e.printStackTrace();
          throw new RuntimeException("Could not initialize Spring framework", e);
      }
  }
```

**💡 Giải thích thêm**

- Khối `static { ... }` chạy trong giai đoạn khởi tạo, tức trước khi chụp snapshot. Request giả `GET /pets` buộc Spring nạp các class cần cho một request thật, nên các class đó đã nằm sẵn trong snapshot.
- Request giả chạy code thật của bạn. Hãy chọn đường dẫn chỉ đọc, không gây side effect như tạo đơn hàng hay gửi email.

## 2. Best practice về mạng

**📘 Theo docs AWS**

Trạng thái các kết nối mà Event Function của bạn thiết lập trong giai đoạn khởi tạo không được đảm bảo khi Lambda khôi phục function từ một snapshot. Trong hầu hết trường hợp, các kết nối mạng do AWS SDK thiết lập sẽ tự động tiếp tục. Với các kết nối khác, chúng tôi khuyến nghị các best practice sau.

**Thiết lập lại kết nối mạng**

Luôn thiết lập lại các kết nối mạng khi function của bạn được khôi phục từ snapshot. Chúng tôi khuyến nghị thiết lập lại kết nối mạng trong function handler. Ngoài ra, bạn có thể dùng một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục.

**Đừng dùng hostname làm định danh duy nhất của execution environment**

Chúng tôi khuyến nghị không dùng `hostname` để xác định execution environment như một node hoặc container duy nhất trong ứng dụng của bạn. Với SnapStart, một snapshot duy nhất được dùng làm trạng thái ban đầu cho nhiều execution environment. Mọi execution environment trả về cùng một giá trị `hostname` cho `InetAddress.getLocalHost()` (Java), `socket.gethostname()` (Python) và `Dns.GetHostName()` (.NET). Với các ứng dụng cần định danh execution environment hoặc giá trị `hostname` duy nhất, chúng tôi khuyến nghị bạn sinh một ID duy nhất trong function handler. Hoặc dùng một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục để sinh một ID duy nhất, rồi dùng ID đó làm định danh cho execution environment.

**Tránh gắn kết nối vào source port cố định**

Chúng tôi khuyến nghị bạn tránh gắn các kết nối mạng vào source port cố định. Các kết nối được thiết lập lại khi function được khôi phục từ snapshot, và các kết nối mạng gắn với source port cố định có thể thất bại.

**Tránh dùng DNS cache của Java**

Lambda Event Function đã cache sẵn các DNS response. Nếu bạn dùng thêm một DNS cache khác với SnapStart, bạn có thể gặp timeout kết nối khi function được khôi phục từ snapshot.

Class `java.util.logging.Logger` có thể gián tiếp bật DNS cache của JVM. Để ghi đè cài đặt mặc định, hãy đặt [networkaddress.cache.ttl](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/InetAddress.html#inetaddress-caching-heading) là 0 trước khi khởi tạo `logger`. Ví dụ:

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

Để tránh lỗi `UnknownHostException` trong runtime Java 11, chúng tôi khuyến nghị đặt `networkaddress.cache.negative.ttl` là 0. Trong runtime Java 17 trở lên, bước này không cần thiết. Bạn có thể đặt thuộc tính này cho một Lambda Event Function bằng biến môi trường `AWS_LAMBDA_JAVA_NETWORKADDRESS_CACHE_NEGATIVE_TTL=0`.

Việc tắt DNS cache của JVM không tắt DNS caching do Lambda quản lý.

**💡 Giải thích thêm**

**Mẫu `MyHandler` ở trên không biên dịch được:** `var` chỉ dùng được cho biến cục bộ, không dùng được cho field. Phần lời nói về `java.util.logging.Logger` nhưng mẫu lại dùng Log4j. Bản sửa với `java.util.logging` (đã biên dịch và chạy):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.logging.Logger;

public class MyHandler implements RequestHandler<String, String> {

    // first set TTL property
    static {
        java.security.Security.setProperty("networkaddress.cache.ttl", "0");
    }

    // then instantiate logger
    private static final Logger logger = Logger.getLogger(MyHandler.class.getName());

    @Override
    public String handleRequest(String event, Context context) {
        logger.info("Handling event");
        return "ok";
    }
}
```

Thứ tự rất quan trọng: các khối `static` và field `static` chạy từ trên xuống, nên khối đặt TTL phải nằm **trước** field `logger`.
