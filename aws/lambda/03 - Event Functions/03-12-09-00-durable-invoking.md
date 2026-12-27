# Invoking Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Invoking Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-invoking.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python. Trang gốc không có tab Java nên giữ TypeScript; khối 💡 ở mục 4 có bản Java (đã biên dịch với AWS SDK for Java 2.59.5, chưa gọi AWS thật).

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các cách invoke](#1-các-cách-invoke)
2. [Yêu cầu dùng qualified ARN](#2-yêu-cầu-dùng-qualified-arn)
3. [Hiểu vòng đời execution](#3-hiểu-vòng-đời-execution)
4. [Invoke từ code ứng dụng](#4-invoke-từ-code-ứng-dụng)
5. [Chained invocation](#5-chained-invocation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable Lambda functions hỗ trợ cùng các cách invoke như những Lambda function khác. Bạn có thể invoke durable functions đồng bộ, bất đồng bộ hoặc qua event source mapping. Quy trình invoke giống hệt các function khác, nhưng durable functions cung cấp thêm khả năng cho các execution chạy lâu và quản lý trạng thái tự động.

**Các trang con**

- [Event source mappings with durable functions](03-12-09-01-durable-invoking-esm.md)
- [Retries for Lambda durable functions](03-12-09-02-durable-execution-sdk-retries.md)
- [Idempotency](03-12-09-03-durable-execution-idempotency.md)

## 1. Các cách invoke

**📘 Theo docs AWS**

**Invocation đồng bộ:** Invoke một durable function và chờ response. Invocation đồng bộ bị giới hạn ở 30 phút, hoặc ít hơn nếu function timeout hoặc execution timeout thấp hơn. Dùng invocation đồng bộ khi bạn cần kết quả ngay, hoặc khi tích hợp với các API và service mong đợi một response. Bạn có thể dùng thao tác wait để tính toán hiệu quả mà không làm gián đoạn bên gọi: invocation chờ toàn bộ durable execution hoàn thành. Để khởi động execution một cách idempotent, dùng tham số execution name như mô tả ở [Idempotency](03-12-09-03-durable-execution-idempotency.md).

```bash
aws lambda invoke \
  --function-name my-durable-function:1 \
  --cli-binary-format raw-in-base64-out \
  --payload '{"orderId": "12345"}' \
  response.json
```

**Invocation bất đồng bộ:** Đưa một event vào queue để xử lý mà không chờ response. Lambda đặt event vào queue và trả về ngay. Invocation bất đồng bộ hỗ trợ execution kéo dài tới 1 năm. Dùng invocation bất đồng bộ cho các tình huống fire-and-forget hoặc khi việc xử lý có thể diễn ra ở nền. Để khởi động execution một cách idempotent, dùng tham số execution name như mô tả ở [Idempotency](03-12-09-03-durable-execution-idempotency.md).

```bash
aws lambda invoke \
  --function-name my-durable-function:1 \
  --invocation-type Event \
  --cli-binary-format raw-in-base64-out \
  --payload '{"orderId": "12345"}' \
  response.json
```

**Event source mapping:** Cấu hình Lambda tự động invoke durable function của bạn khi có bản ghi từ các service dạng stream hoặc queue như Amazon SQS, Kinesis hoặc DynamoDB. Event source mapping poll event source và invoke function của bạn với các batch bản ghi. Để biết chi tiết về việc dùng event source mapping với durable functions, gồm giới hạn thời lượng execution, xem [Event source mappings with durable functions](03-12-09-01-durable-invoking-esm.md).

Để biết chi tiết đầy đủ về từng cách invoke, xem [synchronous invocation](03-08-01-invocation-sync.md) và [asynchronous invocation](03-08-02-00-invocation-async.md).

> **Lưu ý**
>
> Durable functions hỗ trợ dead-letter queue (DLQ) để xử lý lỗi, nhưng không hỗ trợ Lambda destination. Hãy cấu hình một DLQ để giữ lại các bản ghi từ những invocation thất bại.

**💡 Giải thích thêm**

| | Đồng bộ | Bất đồng bộ | Event source mapping |
| --- | --- | --- | --- |
| Bên gọi có chờ không | Có, tới khi cả durable execution xong | Không | Lambda chờ |
| Execution dài nhất | 30 phút | 1 năm | 30 phút (90 phút trên Lambda Managed Instances, xem [trang con](03-12-09-01-durable-invoking-esm.md)) |

## 2. Yêu cầu dùng qualified ARN

**📘 Theo docs AWS**

Durable functions yêu cầu định danh có qualifier để invoke. Bạn phải invoke durable functions bằng số phiên bản, alias hoặc `$LATEST`. Bạn có thể dùng một qualified ARN đầy đủ, hoặc tên function kèm hậu tố phiên bản/alias. Bạn không thể dùng định danh không có qualifier (không có hậu tố phiên bản hoặc alias).

**Các invocation hợp lệ:**

```
# Using full ARN with version number
arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1

# Using full ARN with alias
arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:prod

# Using full ARN with $LATEST
arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:$LATEST

# Using function name with version number
my-durable-function:1

# Using function name with alias
my-durable-function:prod
```

**Các invocation không hợp lệ:**

```
# Unqualified ARN (not allowed)
arn:aws:lambda:us-east-1:123456789012:function:my-durable-function

# Unqualified function name (not allowed)
my-durable-function
```

Yêu cầu này đảm bảo các durable execution nhất quán trong suốt vòng đời. Khi một durable execution bắt đầu, nó được ghim vào phiên bản function đã khởi động nó. Nếu execution tiếp tục sau nhiều giờ hoặc nhiều ngày, sau một wait hoặc một lần pause, Lambda invoke đúng phiên bản đó, nên việc publish phiên bản mới chỉ ảnh hưởng tới các execution mới. Tương tự, khi bạn cập nhật một alias, các execution mới dùng phiên bản mới, còn các execution đang chạy tiếp tục trên phiên bản mà chúng đã bắt đầu.

**Execution dùng `$LATEST` có thể tiếp tục trên code đã cập nhật**

Các execution được khởi động bằng qualifier `$LATEST` không được ghim vào một bản sao cố định của code. Nếu bạn cập nhật code function trong lúc một execution đang tạm dừng, execution đó tiếp tục trên code mới thay vì phiên bản mà nó đã bắt đầu.

Code của bạn có thể không còn xử lý trạng thái execution đã lưu theo cùng một cách, dẫn tới lỗi non-determinism hoặc lỗi âm thầm. Để biết thêm về việc viết function replay an toàn, xem [Function versions and aliases](03-12-13-durable-best-practices.md).

> **Best practice**
>
> Dùng các phiên bản đánh số hoặc alias cho durable functions ở production thay vì `$LATEST`. Các phiên bản đánh số là bất biến và hỗ trợ replay tất định. Tùy chọn, alias cung cấp một tham chiếu ổn định mà bạn có thể cập nhật để trỏ tới phiên bản mới mà không cần đổi code invoke. Chỉ dùng `$LATEST` để làm prototype hoặc rút ngắn thời gian deploy trong lúc phát triển, vì các execution có thể replay không đúng nếu code thay đổi trong khi chúng đang chạy.

## 3. Hiểu vòng đời execution

**📘 Theo docs AWS**

Khi bạn invoke một durable function, Lambda tạo một durable execution có thể trải qua nhiều function invocation:

1. **Invocation đầu tiên:** Request invoke của bạn tạo một durable execution mới. Lambda gán một execution ID duy nhất và bắt đầu xử lý.
2. **Thực thi và checkpoint:** Khi function của bạn thực thi các durable operation, SDK tạo checkpoint để theo dõi tiến độ.
3. **Tạm ngưng (nếu cần):** Nếu function dùng durable wait, như `wait` hoặc `waitForCallback`, hoặc retry step tự động, Lambda tạm ngưng execution và ngừng tính phí thời gian compute.
4. **Tiếp tục:** Khi tới lúc tiếp tục (kể cả sau retry), Lambda invoke lại function của bạn. SDK replay checkpoint log và tiếp tục từ chỗ execution đã tạm dừng.
5. **Hoàn thành:** Khi function trả về kết quả cuối cùng hoặc ném một lỗi không được xử lý, durable execution hoàn thành.

Với invocation đồng bộ, bên gọi chờ toàn bộ durable execution hoàn thành, gồm mọi thao tác wait. Nếu execution vượt quá invocation timeout (30 phút hoặc ít hơn), invocation bị timeout. Với invocation bất đồng bộ, Lambda trả về ngay và execution tiếp tục độc lập. Dùng các API durable execution để theo dõi trạng thái execution và lấy kết quả cuối cùng.

## 4. Invoke từ code ứng dụng

**📘 Theo docs AWS**

Dùng các AWS SDK để invoke durable functions từ code ứng dụng, với cùng API `Invoke` mà bạn dùng cho mọi Lambda function. Đưa số phiên bản, alias hoặc `$LATEST` vào tên function:

**TypeScript**

```typescript
import { LambdaClient, InvokeCommand } from '@aws-sdk/client-lambda';

const client = new LambdaClient({});

// Synchronous invocation
const response = await client.send(new InvokeCommand({
  FunctionName: 'arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1',
  Payload: JSON.stringify({ orderId: '12345' })
}));

const result = JSON.parse(Buffer.from(response.Payload!).toString());

// Asynchronous invocation
await client.send(new InvokeCommand({
  FunctionName: 'arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1',
  InvocationType: 'Event',
  Payload: JSON.stringify({ orderId: '12345' })
}));
```

**💡 Giải thích thêm**

Bản Java, dùng AWS SDK for Java 2.x. `durableExecutionName` là tham số execution name nói ở trang [Idempotency](03-12-09-03-durable-execution-idempotency.md):

```java
package example;

import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

public class DurableInvoker {

    private static final String FUNCTION =
            "arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1";

    private final LambdaClient lambda = LambdaClient.create();

    // Synchronous invocation
    public String invokeSync(String payload) {
        InvokeResponse response = lambda.invoke(r -> r
                .functionName(FUNCTION)
                .payload(SdkBytes.fromUtf8String(payload)));
        return response.payload().asUtf8String();
    }

    // Asynchronous invocation, with an execution name as the idempotency key
    public void invokeAsync(String payload, String executionName) {
        lambda.invoke(r -> r
                .functionName(FUNCTION)
                .invocationType(InvocationType.EVENT)
                .durableExecutionName(executionName)
                .payload(SdkBytes.fromUtf8String(payload)));
    }
}
```

Invoke đồng bộ có thể chờ tới 30 phút, nên cần tăng timeout của HTTP client trong SDK cho đủ thời gian chờ.

## 5. Chained invocation

**📘 Theo docs AWS**

Durable functions có thể invoke bất kỳ Lambda function nào, kể cả một durable function khác, bằng thao tác `invoke` từ `DurableContext`. Việc này tạo một chained invocation, trong đó function gọi tạm ngưng cho tới khi function được gọi hoàn thành:

**TypeScript**

```typescript
export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    // Invoke another durable function and wait for result
    const result = await context.invoke(
      'process-order',
      'arn:aws:lambda:us-east-1:123456789012:function:order-processor:1',
      { orderId: event.orderId }
    );
    
    return { statusCode: 200, body: JSON.stringify(result) };
  }
);
```

Chained invocation tạo một checkpoint trong function gọi. Nếu function gọi bị gián đoạn, nó tiếp tục từ checkpoint với kết quả của function được gọi, mà không invoke lại function đó.

> **Lưu ý**
>
> Không hỗ trợ chained invocation chéo account. Function được gọi phải nằm trong cùng AWS account với function gọi.

**💡 Giải thích thêm**

Mẫu Java của chained invocation nằm ở mục 3.2 trang [Examples and use cases](03-12-05-durable-examples.md).
