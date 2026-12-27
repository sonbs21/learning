# Configuring partial batch response with DynamoDB and Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring partial batch response with DynamoDB and Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-ddb-batchfailurereporting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này chỉ giữ code **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cú pháp báo cáo](#1-cú-pháp-báo-cáo)
2. [Điều kiện thành công và thất bại](#2-điều-kiện-thành-công-và-thất-bại)
3. [Chia đôi batch](#3-chia-đôi-batch)
4. [Dùng batch processor của Powertools for AWS Lambda](#4-dùng-batch-processor-của-powertools-for-aws-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi cấu hình partial batch response, bạn phải tạo một DynamoDB event source mapping. Để xem hướng dẫn, xem [Process DynamoDB records with Lambda](03-11-06-01-services-dynamodb-eventsourcemapping.md).

Khi tiêu thụ và xử lý dữ liệu streaming từ một event source, mặc định Lambda chỉ checkpoint tới sequence number cao nhất của batch khi cả batch thành công hoàn toàn. Lambda coi mọi kết quả khác là thất bại hoàn toàn và retry xử lý batch cho tới giới hạn retry. Để cho phép thành công một phần khi xử lý batch từ stream, bật `ReportBatchItemFailures`. Cho phép thành công một phần có thể giúp giảm số lần retry trên một record, dù không ngăn được hoàn toàn khả năng một record thành công bị retry.

Để bật `ReportBatchItemFailures`, đưa giá trị enum **ReportBatchItemFailures** vào danh sách [FunctionResponseTypes](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-FunctionResponseTypes). Danh sách này cho biết những loại response nào được bật cho Event Function. Bạn có thể cấu hình danh sách này khi [tạo](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) hoặc [cập nhật](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) event source mapping.

> **Lưu ý**
>
> Kể cả khi function code trả về partial batch failure response, Lambda cũng không xử lý các response này trừ khi tính năng `ReportBatchItemFailures` được bật rõ ràng cho event source mapping.

## 1. Cú pháp báo cáo

**📘 Theo docs AWS**

Khi cấu hình báo cáo các batch item failure, class `StreamsEventResponse` được trả về cùng một danh sách batch item failure. Bạn có thể dùng một object `StreamsEventResponse` để trả về sequence number của record thất bại đầu tiên trong batch. Bạn cũng có thể tạo class riêng theo đúng cú pháp response. Cấu trúc JSON sau cho thấy cú pháp response bắt buộc:

```
{ 
  "batchItemFailures": [ 
        {
            "itemIdentifier": "<SequenceNumber>"
        }
    ]
}
```

> **Lưu ý**
>
> Nếu mảng `batchItemFailures` chứa nhiều item, Lambda dùng record có sequence number thấp nhất làm checkpoint. Sau đó Lambda retry mọi record bắt đầu từ checkpoint đó.

**💡 Giải thích thêm**

Ví dụ batch có 5 record, function báo record 3 thất bại:

| Record | Điều xảy ra |
| --- | --- |
| 1, 2 | Coi như xong, không retry |
| 3 | Là checkpoint, được retry |
| 4, 5 | Cũng được retry, kể cả khi trước đó đã xử lý xong |

Vì Lambda retry **mọi** record từ checkpoint, function chỉ cần báo record thất bại đầu tiên.

## 2. Điều kiện thành công và thất bại

**📘 Theo docs AWS**

Lambda coi một batch là thành công hoàn toàn nếu bạn trả về bất kỳ giá trị nào sau đây:

- Một danh sách `batchItemFailure` rỗng
- Một danh sách `batchItemFailure` null
- Một `EventResponse` rỗng
- Một `EventResponse` null

Lambda coi một batch là thất bại hoàn toàn nếu bạn trả về bất kỳ giá trị nào sau đây:

- Một `itemIdentifier` là chuỗi rỗng
- Một `itemIdentifier` null
- Một `itemIdentifier` có tên key sai

Lambda retry các thất bại theo chiến lược retry của bạn.

## 3. Chia đôi batch

**📘 Theo docs AWS**

Nếu invocation thất bại và `BisectBatchOnFunctionError` được bật, batch bị chia đôi bất kể thiết lập `ReportBatchItemFailures` của bạn.

Khi nhận được một partial batch success response và cả `BisectBatchOnFunctionError` lẫn `ReportBatchItemFailures` đều được bật, batch bị chia tại sequence number được trả về, và Lambda chỉ retry các record còn lại.

Để triển khai logic partial batch response đơn giản hơn, hãy cân nhắc dùng [tiện ích Batch Processor](https://docs.aws.amazon.com/powertools/python/latest/utilities/batch/) của Powertools for AWS Lambda, tự động xử lý những phức tạp này cho bạn.

Sau đây là ví dụ function code trả về danh sách message ID thất bại trong batch:

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-ddb-to-lambda-with-batch-item-handling).

Báo cáo DynamoDB batch item failure với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.StreamsEventResponse;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord;

import java.util.ArrayList;
import java.util.List;

public class ProcessDynamodbRecords implements RequestHandler<DynamodbEvent, StreamsEventResponse> {

    @Override
    public StreamsEventResponse handleRequest(DynamodbEvent input, Context context) {

        List<StreamsEventResponse.BatchItemFailure> batchItemFailures = new ArrayList<>();
        String curRecordSequenceNumber = "";

        for (DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord : input.getRecords()) {
          try {
                //Process your record
                StreamRecord dynamodbRecord = dynamodbStreamRecord.getDynamodb();
                curRecordSequenceNumber = dynamodbRecord.getSequenceNumber();
                
            } catch (Exception e) {
                /* Since we are working with streams, we can return the failed item immediately.
                   Lambda will immediately begin to retry processing from this failed item onwards. */
                batchItemFailures.add(new StreamsEventResponse.BatchItemFailure(curRecordSequenceNumber));
                return new StreamsEventResponse(batchItemFailures);
            }
        }
       
       return new StreamsEventResponse();   
    }
}
```

**💡 Giải thích thêm**

- Gặp lỗi đầu tiên, code trả về ngay sequence number của record đó và không xử lý tiếp. Các record phía sau sẽ được Lambda gửi lại.
- Khi mọi record đều ổn, code trả về `new StreamsEventResponse()`, tức một response rỗng. Theo [phần 2](#2-điều-kiện-thành-công-và-thất-bại), đó là thành công hoàn toàn.
- Trong mẫu, `curRecordSequenceNumber` được gán bên trong `try`. Khi thêm logic của bạn, hãy đặt nó **sau** dòng gán này. Nếu lỗi xảy ra trước dòng gán ở record đầu tiên, giá trị trả về là chuỗi rỗng, và cả batch bị coi là thất bại.

## 4. Dùng batch processor của Powertools for AWS Lambda

**📘 Theo docs AWS**

Tiện ích batch processor của Powertools for AWS Lambda tự động xử lý logic partial batch response, giảm độ phức tạp khi triển khai báo cáo batch failure. Sau đây là các ví dụ dùng batch processor:

**Java**

Để xem ví dụ hoàn chỉnh và hướng dẫn thiết lập, xem [tài liệu batch processor](https://docs.aws.amazon.com/powertools/java/latest/utilities/batch/).

Xử lý DynamoDB stream record bằng AWS Lambda batch processor.

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.StreamsEventResponse;
import software.amazon.lambda.powertools.batch.BatchMessageHandlerBuilder;
import software.amazon.lambda.powertools.batch.handler.BatchMessageHandler;

public class DynamoDBStreamBatchHandler implements RequestHandler<DynamodbEvent, StreamsEventResponse> {

    private final BatchMessageHandler<DynamodbEvent, StreamsEventResponse> handler;

    public DynamoDBStreamBatchHandler() {
        handler = new BatchMessageHandlerBuilder()
                .withDynamoDbBatchHandler()
                .buildWithRawMessageHandler(this::processMessage);
    }

    @Override
    public StreamsEventResponse handleRequest(DynamodbEvent ddbEvent, Context context) {
        return handler.processBatch(ddbEvent, context);
    }

    private void processMessage(DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord, Context context) {
        // Process the change record
    }
}
```

**💡 Giải thích thêm**

So với code tự viết ở [phần 3](#3-chia-đôi-batch), bạn chỉ còn viết `processMessage` cho **một** record. Vòng lặp, việc bắt lỗi và việc tạo `StreamsEventResponse` do batch processor lo. Bạn vẫn phải bật `ReportBatchItemFailures` trên event source mapping.
