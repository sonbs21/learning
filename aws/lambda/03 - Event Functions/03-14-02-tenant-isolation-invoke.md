# Invoking Lambda Event Functions with tenant isolation

> Nguồn: **AWS Lambda Developer Guide — Invoking Lambda Event Functions with tenant isolation**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation-invoke.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python và Node.js của ví dụ SDK; chỉ giữ Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Invoke Event Function có tenant isolation (AWS CLI)](#1-invoke-event-function-có-tenant-isolation-aws-cli)
2. [Invoke Event Function có tenant isolation (API)](#2-invoke-event-function-có-tenant-isolation-api)
3. [Invoke Event Function có tenant isolation (API Gateway)](#3-invoke-event-function-có-tenant-isolation-api-gateway)
4. [Invoke Event Function có tenant isolation (SDK)](#4-invoke-event-function-có-tenant-isolation-sdk)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi invoke một Event Function đã bật tenant isolation, bạn phải cung cấp tham số `tenant-id`. Tham số này đảm bảo invocation của Event Function được xử lý trong một execution environment dành riêng cho tenant cụ thể đó.

## 1. Invoke Event Function có tenant isolation (AWS CLI)

**📘 Theo docs AWS**

**Invocation đồng bộ**

Với invocation đồng bộ, thêm tham số `--tenant-id` vào lệnh [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html):

```bash
aws lambda invoke \
    --function-name image-analysis \
    --tenant-id blue \
    response.json
```

**Invocation bất đồng bộ**

Với invocation bất đồng bộ, kèm cả hai tham số `--tenant-id` và `--invocation-type Event`:

```bash
aws lambda invoke \
    --function-name image-analysis \
    --tenant-id blue \
    --invocation-type Event \
    response.json
```

## 2. Invoke Event Function có tenant isolation (API)

**📘 Theo docs AWS**

Khi dùng trực tiếp API action [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html), hãy đưa tenant identifier vào request bằng tham số `X-Amzn-Tenant-Id`.

**Ví dụ request API**

```
POST /2015-03-31/functions/image-analysis/invocations HTTP/1.1
Host: lambda.us-east-1.amazonaws.com
Content-Type: application/json
Authorization: AWS4-HMAC-SHA256 Credential=...
X-Amz-Tenant-Id: blue

{
    "key1": "value1",
    "key2": "value2"
}
```

**💡 Giải thích thêm**

Trang này viết tên header theo hai cách: `X-Amzn-Tenant-Id` ở câu trên, nhưng `X-Amz-Tenant-Id` trong request mẫu và toàn bộ phần API Gateway bên dưới. Hãy dùng `X-Amz-Tenant-Id`.

## 3. Invoke Event Function có tenant isolation (API Gateway)

**📘 Theo docs AWS**

Khi dùng REST API của API Gateway để kích hoạt các Lambda Event Function được cô lập theo tenant, bạn phải cấu hình API Gateway để map các thuộc tính của client request sang header `X-Amz-Tenant-Id` mà Lambda mong đợi. API Gateway dùng API action [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) của Lambda, vốn yêu cầu tenant ID được truyền bằng HTTP header `X-Amz-Tenant-Id`. Bạn có thể cấu hình API Gateway để chèn HTTP header này vào request invocation Lambda với giá trị lấy từ các thuộc tính của client request như HTTP header, query parameter hoặc path parameter. Bạn phải map thuộc tính của client request trước rồi mới có thể ghi đè header `X-Amz-Tenant-Id`.

> **Lưu ý**
>
> Bạn không thể dùng HTTP API để invoke các Lambda Event Function được cô lập theo tenant, vì không thể ghi đè header `X-Amz-Tenant-Id`.

**Dùng request header**

Cấu hình integration của API Gateway để map một custom header từ client request sang header `X-Amz-Tenant-Id`. Ví dụ sau cho thấy một client request có header `x-tenant-id`:

```
POST /api/process HTTP/1.1
Host: your-api-id.execute-api.us-east-1.amazonaws.com
Content-Type: application/json
x-tenant-id: blue

{
    "data": "sample payload"
}
```

Trong cấu hình method của API Gateway, bạn phải:

1. Bật tham số header của client request (ví dụ, `method.request.header.x-tenant-id`)
2. Map header của client sang header của Lambda integration bằng `integration.request.header.X-Amz-Tenant-Id`

**Dùng query parameter**

Tương tự, bạn có thể map query parameter sang header `X-Amz-Tenant-Id`:

```
GET /api/process?tenant-id=blue&data=sample HTTP/1.1
Host: your-api-id.execute-api.us-east-1.amazonaws.com
```

Cấu hình method để bật query parameter và map nó sang header của integration.

**💡 Giải thích thêm**

- Luồng đi của giá trị: client gửi `x-tenant-id: blue` → API Gateway map sang `X-Amz-Tenant-Id: blue` → Lambda chọn execution environment của `blue`.
- Trong hai cách trên, tenant ID do **client tự khai**. API Gateway không kiểm tra client có đúng là `blue` hay không, nên bạn cần xác thực và phân quyền để một client không khai được tenant ID của người khác.

## 4. Invoke Event Function có tenant isolation (SDK)

**📘 Theo docs AWS**

Khi dùng AWS SDK để invoke các Event Function được cô lập theo tenant, hãy đưa tenant identifier vào request invocation.

**Java**

```java
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.core.SdkBytes;

public class TenantIsolationExample {

    public static void main(String[] args) {
        LambdaClient lambdaClient = LambdaClient.create();

        String payload = "{\"key1\": \"value1\", \"key2\": \"value2\"}";

        InvokeRequest request = InvokeRequest.builder()
                .functionName("image-analysis")
                .tenantId("blue")
                .payload(SdkBytes.fromUtf8String(payload))
                .build();

        InvokeResponse response = lambdaClient.invoke(request);
    }
}
```

**💡 Giải thích thêm**

- Điểm khác duy nhất so với một lần invoke thường là `.tenantId("blue")`.
- Mẫu nhận `response` nhưng không đọc kết quả. Để in ra:

  ```java
  System.out.println(response.payload().asUtf8String());
  ```
