# Event source mappings with durable functions

> Nguồn: **AWS Lambda Developer Guide — Event source mappings with durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-invoking-esm.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python ở mục 5.2. Trang gốc không có tab Java nên giữ TypeScript.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Event source mapping invoke durable functions như thế nào](#1-event-source-mapping-invoke-durable-functions-như-thế-nào)
2. [Giới hạn thời lượng execution](#2-giới-hạn-thời-lượng-execution)
3. [Cấu hình event source mapping](#3-cấu-hình-event-source-mapping)
4. [Xử lý lỗi với event source mapping](#4-xử-lý-lỗi-với-event-source-mapping)
5. [Dùng function trung gian cho workflow chạy lâu](#5-dùng-function-trung-gian-cho-workflow-chạy-lâu)
   - [5.1. Kiến trúc](#51-kiến-trúc)
   - [5.2. Hiện thực](#52-hiện-thực)
   - [5.3. Những cân nhắc chính](#53-những-cân-nhắc-chính)
6. [Các event source được hỗ trợ](#6-các-event-source-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable functions hoạt động với mọi Lambda event source mapping. Hãy cấu hình event source mapping cho durable functions giống như cách bạn cấu hình cho các function khác. Event source mapping tự động poll các event source như Amazon SQS, Kinesis và DynamoDB Streams, và invoke function của bạn với các batch bản ghi.

Event source mapping hữu ích cho các durable function xử lý stream hoặc queue với workflow phức tạp, nhiều bước. Ví dụ, bạn có thể tạo một durable function xử lý message Amazon SQS với retry, lời gọi API bên ngoài và phê duyệt của con người.

## 1. Event source mapping invoke durable functions như thế nào

**📘 Theo docs AWS**

Event source mapping invoke durable functions một cách đồng bộ, chờ toàn bộ durable execution kết thúc rồi mới xử lý batch kế tiếp hoặc đánh dấu các bản ghi là đã xử lý. Nếu tổng thời gian durable execution vượt quá giới hạn timeout áp dụng (30 phút, hoặc tới 90 phút với function chạy trên Lambda Managed Instances), execution bị timeout và thất bại. Event source mapping nhận một exception timeout và xử lý nó theo cấu hình retry của mình.

## 2. Giới hạn thời lượng execution

**📘 Theo docs AWS**

Khi durable functions được event source mapping invoke, tổng thời lượng của durable execution không thể vượt quá function timeout tối đa: 30 phút với function chạy ở capacity mode mặc định (on-demand), hoặc tới 90 phút với function chạy trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) (trừ event source mapping của Amazon MQ và Amazon DocumentDB, vẫn bị giới hạn ở 15 phút). Giới hạn này áp dụng cho toàn bộ durable execution từ lúc bắt đầu tới khi hoàn thành, không chỉ cho từng function invocation.

Function timeout giới hạn từng invocation. Durable execution timeout giới hạn tổng thời gian từ lúc execution bắt đầu tới khi hoàn thành. Với event source mapping, cả hai có cùng mức tối đa: 30 phút, hoặc 90 phút trên Lambda Managed Instances.

**Các tình huống ví dụ:**

- **Hợp lệ (mọi capacity mode):** Một durable function xử lý một message Amazon SQS với ba step, mỗi step mất 2 phút, rồi chờ 5 phút trước khi hoàn thành step cuối. Tổng thời gian execution: 11 phút. Cách này chạy được ở cả hai capacity mode vì dưới giới hạn 30 phút.
- **Hợp lệ (mọi capacity mode):** Một durable function xử lý một message Amazon SQS, hoàn thành xử lý ban đầu trong 2 phút, rồi chờ callback bên ngoài 20 phút trước khi hoàn thành. Tổng thời gian execution: 22 phút. Cách này chạy được ở cả hai capacity mode vì dưới giới hạn 30 phút.
- **Không hợp lệ (mọi capacity mode):** Một durable function xử lý một bản ghi Kinesis với nhiều thao tác wait tổng cộng hai giờ giữa các step. Thời gian này vượt cả giới hạn 90 phút của Lambda Managed Instances, nên execution thất bại bất kể capacity mode. Hãy dùng pattern function trung gian cho các workflow dài như vậy.

> **Quan trọng**
>
> Hãy cấu hình durable execution timeout trong giới hạn áp dụng khi dùng event source mapping, nếu không việc tạo event source mapping sẽ thất bại. Giới hạn là 30 phút, hoặc tới 90 phút trên Lambda Managed Instances. Nếu workflow của bạn cần thời gian thực thi dài hơn, hãy dùng pattern function trung gian mô tả bên dưới.

## 3. Cấu hình event source mapping

**📘 Theo docs AWS**

Cấu hình event source mapping cho durable functions bằng Lambda console, AWS CLI hoặc AWS SDK. Mọi thuộc tính của event source mapping, như batch size và batching window, đều áp dụng cho durable functions:

```bash
aws lambda create-event-source-mapping \
  --function-name arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1 \
  --event-source-arn arn:aws:sqs:us-east-1:123456789012:my-queue \
  --batch-size 10 \
  --maximum-batching-window-in-seconds 5
```

Dùng một qualified ARN có số phiên bản, alias hoặc `$LATEST` khi bạn cấu hình event source mapping cho một durable function.

## 4. Xử lý lỗi với event source mapping

**📘 Theo docs AWS**

Event source mapping cung cấp khả năng xử lý lỗi dựng sẵn hoạt động được với durable functions:

- **Hành vi retry:** Nếu invocation đầu tiên thất bại, event source mapping retry theo cấu hình retry của nó. Hãy cấu hình số lần retry tối đa và khoảng cách giữa các lần retry theo yêu cầu của bạn.
- **Dead-letter queue:** Cấu hình một dead-letter queue để giữ lại các bản ghi thất bại sau mọi lần retry. Việc này ngăn mất message và cho phép kiểm tra thủ công các bản ghi lỗi.
- **Lỗi một phần batch:** Với Amazon SQS và Kinesis, dùng báo cáo lỗi một phần batch để xử lý từng bản ghi riêng và chỉ retry các bản ghi lỗi.
- **Chia đôi khi có lỗi (bisect on error):** Với Kinesis và DynamoDB Streams, bật bisect on error để chia các batch lỗi và cô lập các bản ghi có vấn đề.

> **Lưu ý**
>
> Durable functions hỗ trợ dead-letter queue (DLQ) để xử lý lỗi, nhưng không hỗ trợ Lambda destination. Hãy cấu hình một DLQ để giữ lại các bản ghi từ những invocation thất bại.

Để biết thông tin đầy đủ về xử lý lỗi của event source mapping, xem [event source mappings](03-08-03-00-invocation-eventsourcemapping.md).

## 5. Dùng function trung gian cho workflow chạy lâu

**📘 Theo docs AWS**

Nếu workflow của bạn cần nhiều thời gian hơn giới hạn áp dụng của event source mapping (30 phút, hoặc 90 phút trên Lambda Managed Instances), hãy dùng một Lambda function thông thường làm trung gian giữa event source mapping và durable function. Function trung gian nhận event từ event source mapping và invoke durable function bất đồng bộ, loại bỏ giới hạn thời lượng execution.

Pattern này tách mô hình invoke đồng bộ của event source mapping khỏi mô hình thực thi chạy lâu của durable function. Event source mapping invoke function trung gian, function này nhanh chóng trả về sau khi khởi động durable execution. Durable function sau đó chạy độc lập trong bao lâu tùy nhu cầu (tới 1 năm).

### 5.1. Kiến trúc

**📘 Theo docs AWS**

Pattern function trung gian dùng ba thành phần:

1. **Event source mapping:** Poll event source (Amazon SQS, Kinesis, DynamoDB Streams) và invoke function trung gian đồng bộ với các batch bản ghi.
2. **Function trung gian:** Một Lambda function không có durable execution, nhận event từ event source mapping, kiểm tra và biến đổi dữ liệu nếu cần, và invoke durable function bất đồng bộ. Function này hoàn thành nhanh (thường dưới 1 giây) và trả quyền điều khiển về cho event source mapping.
3. **Durable function:** Xử lý event với logic phức tạp, nhiều bước, có thể chạy trong thời gian dài. Được invoke bất đồng bộ nên không bị ràng buộc bởi giới hạn thời lượng execution của event source mapping.

### 5.2. Hiện thực

**📘 Theo docs AWS**

Function trung gian nhận toàn bộ event từ event source mapping và invoke durable function bất đồng bộ. Dùng tham số execution name để đảm bảo việc khởi động execution là idempotent, ngăn xử lý trùng lặp nếu event source mapping retry:

**TypeScript**

```typescript
import { LambdaClient, InvokeCommand } from '@aws-sdk/client-lambda';
import { SQSEvent } from 'aws-lambda';
import { createHash } from 'crypto';

const lambda = new LambdaClient({});

export const handler = async (event: SQSEvent) => {
  // Invoke durable function asynchronously with execution name
  await lambda.send(new InvokeCommand({
    FunctionName: 'arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1',
    InvocationType: 'Event',
    Payload: JSON.stringify({
      executionName: event.Name,
      event: event
    })
  }));
  
  return { statusCode: 200 };
};
```

Để có idempotency trong chính function trung gian, dùng [Powertools for AWS Lambda](https://docs.aws.amazon.com/powertools/) để ngăn các invocation trùng lặp của durable function nếu event source mapping retry function trung gian.

Durable function nhận payload cùng execution name và xử lý mọi bản ghi với logic chạy lâu:

**TypeScript**

```typescript
import { withDurableExecution, DurableContext } from '@aws/durable-execution-sdk-js';

export const handler = withDurableExecution(
  async (payload: any, context: DurableContext) => {
    const sqsEvent = payload.event;
    
    // Process each record with complex, multi-step logic
    const results = await context.map(
      sqsEvent.Records,
      async (ctx, record) => {
        const validated = await ctx.step('validate', async () => {
          return validateOrder(JSON.parse(record.body));
        });
        
        // Wait for external approval (could take hours or days)
        const approval = await ctx.waitForCallback(
          'approval',
          async (callbackId) => {
            await requestApproval(callbackId, validated);
          },
          { timeout: { hours: 48 } }
        );
        
        // Complete processing
        return await ctx.step('complete', async () => {
          return completeOrder(validated, approval);
        });
      }
    );
    
    return { statusCode: 200, processed: results.getResults().length };
  }
);
```

**💡 Giải thích thêm**

**Mẫu function trung gian ở trên không thực sự đặt execution name.** Nó chỉ bỏ `executionName` vào trong payload, mà Lambda không đọc giá trị ở đó; ngoài ra SQS event không có field `Name`, nên giá trị này là `undefined`. Execution name phải là tham số riêng của request `Invoke`: `DurableExecutionName` trong API, `--durable-execution-name` trong AWS CLI. Với TypeScript, sửa thành:

```typescript
await lambda.send(new InvokeCommand({
  FunctionName: 'arn:aws:lambda:us-east-1:123456789012:function:my-durable-function:1',
  InvocationType: 'Event',
  DurableExecutionName: executionName,
  Payload: JSON.stringify({ event })
}));
```

`executionName` phải giống nhau ở mỗi lần retry của cùng dữ liệu, vd dựng từ `messageId` của message SQS. Lưu ý khi batch bị retry, tập message trong batch có thể khác lần trước; invoke một lần cho **mỗi message** với `messageId` làm tên thì ổn định hơn. Với Java, dùng `durableExecutionName(...)` như mẫu `DurableInvoker` ở trang [Invoking Lambda durable functions](03-12-09-00-durable-invoking.md).

### 5.3. Những cân nhắc chính

**📘 Theo docs AWS**

Pattern này loại bỏ giới hạn thời lượng execution của event source mapping bằng cách tách event source mapping khỏi durable execution. Function trung gian trả về ngay sau khi khởi động durable execution, cho phép event source mapping tiếp tục xử lý. Durable function sau đó chạy độc lập trong bao lâu tùy nhu cầu.

Function trung gian thành công khi nó invoke được durable function, không phải khi durable execution hoàn thành. Nếu durable execution thất bại sau đó, event source mapping sẽ không retry vì nó đã xử lý batch thành công. Hãy hiện thực việc xử lý lỗi trong durable function và cấu hình dead-letter queue cho các execution thất bại.

Dùng tham số execution name để đảm bảo việc khởi động execution là idempotent. Nếu event source mapping retry function trung gian, durable function sẽ không khởi động một execution trùng lặp vì execution name đã tồn tại.

## 6. Các event source được hỗ trợ

**📘 Theo docs AWS**

Durable functions hỗ trợ mọi Lambda event source dùng event source mapping:

- Amazon SQS queue (standard và FIFO)
- Kinesis stream
- DynamoDB Streams
- Amazon Managed Streaming for Apache Kafka (Amazon MSK)
- Apache Kafka tự quản lý
- Amazon MQ (ActiveMQ và RabbitMQ)
- Amazon DocumentDB change stream

Mọi loại event source đều chịu giới hạn durable execution đã mô tả ở trên (30 phút) khi invoke durable functions. Trên Lambda Managed Instances, giới hạn tăng lên 90 phút cho các event source này, trừ Amazon MQ và Amazon DocumentDB, vẫn bị giới hạn ở 15 phút.
