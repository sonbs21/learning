# Handling errors for an SQS event source in Lambda

> Nguồn: **AWS Lambda Developer Guide — Handling errors for an SQS event source in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-sqs-errorhandling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này chỉ giữ code **Java**. Riêng phần batch processor của Powertools, trang gốc chỉ có Python và TypeScript, nên file này giữ code **Python**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chiến lược backoff cho invocation thất bại](#1-chiến-lược-backoff-cho-invocation-thất-bại)
2. [Triển khai partial batch response](#2-triển-khai-partial-batch-response)
   - [2.1. Điều kiện thành công và thất bại](#21-điều-kiện-thành-công-và-thất-bại)
   - [2.2. CloudWatch metric](#22-cloudwatch-metric)
   - [2.3. Dùng batch processor của Powertools for AWS Lambda](#23-dùng-batch-processor-của-powertools-for-aws-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để xử lý các lỗi liên quan tới một SQS event source, Lambda tự động dùng một chiến lược retry kèm chiến lược backoff. Bạn cũng có thể tùy chỉnh hành vi xử lý lỗi bằng cách cấu hình SQS event source mapping để trả về [partial batch response](#2-triển-khai-partial-batch-response).

## 1. Chiến lược backoff cho invocation thất bại

**📘 Theo docs AWS**

Khi một invocation thất bại, Lambda cố retry invocation đó đồng thời áp dụng một chiến lược backoff. Chiến lược backoff hơi khác nhau tùy theo Lambda gặp thất bại do lỗi trong function code của bạn hay do throttling.

- Nếu **Event Function code** gây ra lỗi, Lambda dừng xử lý và dừng retry invocation. Trong lúc đó, Lambda dần dần lùi lại (back off), giảm lượng concurrency cấp cho Amazon SQS event source mapping của bạn. Sau khi visibility timeout của queue hết, message xuất hiện lại trong queue.
- Nếu invocation thất bại do **throttling**, Lambda dần dần giãn các lần retry bằng cách giảm lượng concurrency cấp cho Amazon SQS event source mapping của bạn. Lambda tiếp tục retry message cho tới khi timestamp của message vượt quá visibility timeout của queue, lúc đó Lambda bỏ message.

**💡 Giải thích thêm**

| Nguyên nhân | Lambda có tự retry invocation không | Concurrency của event source mapping |
| --- | --- | --- |
| Lỗi trong function code | Không. Chờ message xuất hiện lại trong queue | Giảm dần |
| Throttling | Có, cho tới khi quá visibility timeout | Giảm dần |

## 2. Triển khai partial batch response

**📘 Theo docs AWS**

Khi Lambda Event Function gặp lỗi trong lúc xử lý một batch, mặc định mọi message trong batch đó hiện trở lại trong queue, kể cả các message Lambda đã xử lý thành công. Kết quả là function có thể xử lý cùng một message nhiều lần.

Để tránh xử lý lại các message đã thành công trong một batch thất bại, bạn có thể cấu hình event source mapping để chỉ làm các message thất bại hiện trở lại. Đây gọi là partial batch response. Để bật partial batch response, chỉ định `ReportBatchItemFailures` cho action [FunctionResponseTypes](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html#lambda-UpdateEventSourceMapping-request-FunctionResponseTypes) khi cấu hình event source mapping. Với thiết lập này, function có thể trả về kết quả thành công một phần, giúp giảm số lần retry không cần thiết trên các record.

> **Lưu ý**
>
> [Tiện ích Batch Processor](https://docs.aws.amazon.com/powertools/python/latest/utilities/batch/) của Powertools for AWS Lambda tự động xử lý toàn bộ logic partial batch response. Tiện ích này đơn giản hóa việc triển khai các mẫu xử lý batch và giảm lượng code tự viết cần thiết để xử lý đúng các batch item failure. Nó có cho Python, Java, Typescript và .NET.

Khi bạn bật `ReportBatchItemFailures` và function trả về một response, Lambda không áp dụng [backoff](#1-chiến-lược-backoff-cho-invocation-thất-bại), kể cả khi response báo có message thất bại trong `batchItemFailures`. Nếu function ném exception hoặc timeout, Lambda vẫn back off. Nếu bạn dự kiến một số message sẽ thất bại, và không muốn các thất bại đó ảnh hưởng tới tốc độ xử lý message, hãy trả chúng về trong `batchItemFailures` thay vì ném exception.

> **Lưu ý**
>
> Hãy ghi nhớ các điểm sau khi dùng partial batch response:
>
> - Nếu function ném một exception, cả batch được coi là thất bại hoàn toàn.
> - Nếu bạn dùng tính năng này với một FIFO queue, function nên dừng xử lý message sau thất bại đầu tiên và trả về mọi message thất bại và chưa xử lý trong `batchItemFailures`. Điều này giúp giữ thứ tự của các message trong queue.

**Để bật báo cáo partial batch**

1. Xem lại [Best practices for implementing partial batch responses](https://docs.aws.amazon.com/prescriptive-guidance/latest/lambda-event-filtering-partial-batch-responses-for-sqs/best-practices-partial-batch-responses.html).
2. Chạy lệnh sau để bật `ReportBatchItemFailures` cho function. Để lấy UUID của event source mapping, chạy lệnh AWS CLI [list-event-source-mappings](https://docs.aws.amazon.com/cli/latest/reference/lambda/list-event-source-mappings.html).

```
aws lambda update-event-source-mapping \
--uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
--function-response-types "ReportBatchItemFailures"
```

3. Cập nhật function code để bắt mọi exception và trả về các message thất bại trong một JSON response `batchItemFailures`. Response `batchItemFailures` phải chứa một danh sách message ID, dưới dạng các giá trị JSON `itemIdentifier`.

   Ví dụ, giả sử bạn có một batch gồm năm message, với message ID là `id1`, `id2`, `id3`, `id4` và `id5`. Function xử lý thành công `id1`, `id3` và `id5`. Để các message `id2` và `id4` hiện trở lại trong queue, function nên trả về response sau:

```
{ 
  "batchItemFailures": [ 
        {
            "itemIdentifier": "id2"
        },
        {
            "itemIdentifier": "id4"
        }
    ]
}
```

   Sau đây là một số ví dụ function code trả về danh sách message ID thất bại trong batch:

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/lambda-function-sqs-report-batch-item-failures).

Báo cáo SQS batch item failure với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
 
import java.util.ArrayList;
import java.util.List;
 
public class ProcessSQSMessageBatch implements RequestHandler<SQSEvent, SQSBatchResponse> {
    @Override
    public SQSBatchResponse handleRequest(SQSEvent sqsEvent, Context context) {
         List<SQSBatchResponse.BatchItemFailure> batchItemFailures = new ArrayList<SQSBatchResponse.BatchItemFailure>();

         for (SQSEvent.SQSMessage message : sqsEvent.getRecords()) {
             try {
                 //process your message
             } catch (Exception e) {
                 //Add failed message identifier to the batchItemFailures list
                 batchItemFailures.add(new SQSBatchResponse.BatchItemFailure(message.getMessageId()));
             }
         }
         return new SQSBatchResponse(batchItemFailures);
     }
}
```

Nếu các event thất bại không quay lại queue, xem [How do I troubleshoot Lambda function SQS ReportBatchItemFailures?](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-sqs-report-batch-item-failures/) trong AWS Knowledge Center.

**💡 Giải thích thêm**

- `try/catch` nằm **bên trong** vòng lặp, nên một message lỗi không làm hỏng các message khác. Code trả về message ID của từng message lỗi.
- Bạn cần làm đủ **cả hai** việc: bật `ReportBatchItemFailures` trên event source mapping, và trả về `SQSBatchResponse` từ code.
- Mẫu này không ghi log exception. Hãy thêm log trong `catch`, nếu không bạn sẽ không biết vì sao message thất bại.
- Mẫu này chỉ hợp với **standard queue**, vì nó xử lý tiếp sau khi gặp lỗi. Với **FIFO queue**, code cần dừng ở lỗi đầu tiên và trả về message đó cùng mọi message phía sau. Thay phần thân của `handleRequest` bằng (đã compile, chưa chạy trên AWS):

```java
List<SQSBatchResponse.BatchItemFailure> batchItemFailures = new ArrayList<>();
boolean hasFailed = false;

for (SQSEvent.SQSMessage message : sqsEvent.getRecords()) {
    if (!hasFailed) {
        try {
            //process your message
        } catch (Exception e) {
            context.getLogger().log("Failed message " + message.getMessageId() + ": " + e);
            hasFailed = true;
        }
    }
    if (hasFailed) {
        batchItemFailures.add(new SQSBatchResponse.BatchItemFailure(message.getMessageId()));
    }
}
return new SQSBatchResponse(batchItemFailures);
```

### 2.1. Điều kiện thành công và thất bại

**📘 Theo docs AWS**

Lambda coi một batch là thành công hoàn toàn nếu function trả về bất kỳ giá trị nào sau đây:

- Một danh sách `batchItemFailures` rỗng
- Một danh sách `batchItemFailures` null
- Một `EventResponse` rỗng
- Một `EventResponse` null

Lambda coi một batch là thất bại hoàn toàn nếu function trả về bất kỳ giá trị nào sau đây:

- Một JSON response không hợp lệ
- Một `itemIdentifier` là chuỗi rỗng
- Một `itemIdentifier` null
- Một `itemIdentifier` có tên key sai
- Một giá trị `itemIdentifier` có message ID không tồn tại

**💡 Giải thích thêm**

Trong Java, handler trả về `null` được coi là **thành công hoàn toàn**. Vì vậy, nếu code bắt exception rồi `return null`, message lỗi sẽ không được retry.

### 2.2. CloudWatch metric

**📘 Theo docs AWS**

Để xác định function có báo cáo đúng các batch item failure hay không, bạn có thể theo dõi các Amazon SQS metric `NumberOfMessagesDeleted` và `ApproximateAgeOfOldestMessage` trong Amazon CloudWatch.

- `NumberOfMessagesDeleted` theo dõi số message bị xóa khỏi queue. Nếu số này giảm về 0, đó là dấu hiệu function response không trả về đúng các message thất bại.
- `ApproximateAgeOfOldestMessage` theo dõi thời gian message cũ nhất đã ở trong queue. Metric này tăng vọt có thể cho thấy function không trả về đúng các message thất bại.

### 2.3. Dùng batch processor của Powertools for AWS Lambda

**📘 Theo docs AWS**

Tiện ích batch processor của Powertools for AWS Lambda tự động xử lý logic partial batch response, giảm độ phức tạp khi triển khai báo cáo batch failure. Sau đây là các ví dụ dùng batch processor:

**Python**

Để xem ví dụ hoàn chỉnh và hướng dẫn thiết lập, xem [tài liệu batch processor](https://docs.aws.amazon.com/powertools/python/latest/utilities/batch/).

Xử lý Amazon SQS message bằng AWS Lambda batch processor.

```python
import json
from aws_lambda_powertools import Logger
from aws_lambda_powertools.utilities.batch import BatchProcessor, EventType, process_partial_response
from aws_lambda_powertools.utilities.data_classes import SQSEvent
from aws_lambda_powertools.utilities.typing import LambdaContext

processor = BatchProcessor(event_type=EventType.SQS)
logger = Logger()

def record_handler(record):
    logger.info(record)
    # Your business logic here
    # Raise an exception to mark this record as failed
    
def lambda_handler(event, context: LambdaContext):
    return process_partial_response(
        event=event, 
        record_handler=record_handler, 
        processor=processor,
        context=context
    )
```

**💡 Giải thích thêm**

Trang này không có mẫu Java, dù ghi rằng tiện ích có cho Java. Mẫu tương đương, lấy từ tài liệu Powertools for AWS Lambda (Java) (`Product` là class dữ liệu của bạn):

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import software.amazon.lambda.powertools.batch.BatchMessageHandlerBuilder;
import software.amazon.lambda.powertools.batch.handler.BatchMessageHandler;

public class SqsBatchHandler implements RequestHandler<SQSEvent, SQSBatchResponse> {

    private final BatchMessageHandler<SQSEvent, SQSBatchResponse> handler;

    public SqsBatchHandler() {
        handler = new BatchMessageHandlerBuilder()
                .withSqsBatchHandler()
                .buildWithMessageHandler(this::processMessage, Product.class);
    }

    @Override
    public SQSBatchResponse handleRequest(SQSEvent sqsEvent, Context context) {
        return handler.processBatch(sqsEvent, context);
    }

    private void processMessage(Product p, Context c) {
        // Process the product
    }
}
```

Bạn chỉ viết `processMessage` cho **một** message. Vòng lặp, việc bắt lỗi và việc tạo `SQSBatchResponse` do batch processor lo. Bạn vẫn phải bật `ReportBatchItemFailures` trên event source mapping.
