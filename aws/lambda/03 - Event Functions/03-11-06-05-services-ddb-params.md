# Lambda parameters for Amazon DynamoDB event source mappings

> Nguồn: **AWS Lambda Developer Guide — Lambda parameters for Amazon DynamoDB event source mappings**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-ddb-params.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Mọi loại event source của Lambda dùng chung các API operation [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) và [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Tuy nhiên, chỉ một số tham số áp dụng cho DynamoDB Streams.

| Tham số | Bắt buộc | Mặc định | Ghi chú |
| --- | --- | --- | --- |
| BatchSize | N | 100 | Tối đa: 10.000 |
| BisectBatchOnFunctionError | N | false | không có |
| DestinationConfig | N | N/A | Standard Amazon SQS queue hoặc standard Amazon SNS topic làm destination cho các record bị loại bỏ |
| Enabled | N | true | không có |
| EventSourceArn | Y | N/A | ARN của data stream hoặc một stream consumer |
| FilterCriteria | N | N/A | [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md) |
| FunctionName | Y | N/A | không có |
| FunctionResponseTypes | N | N/A | Để function báo cáo các thất bại cụ thể trong một batch, đưa giá trị `ReportBatchItemFailures` vào `FunctionResponseTypes`. Để biết thêm thông tin, xem [Configuring partial batch response with DynamoDB and Lambda](03-11-06-02-services-ddb-batchfailurereporting.md). |
| MaximumBatchingWindowInSeconds | N | 0 | không có |
| MaximumRecordAgeInSeconds | N | -1 | -1 nghĩa là vô hạn: record thất bại được retry cho tới khi record hết hạn. [Giới hạn lưu giữ dữ liệu của DynamoDB Streams](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Streams.html#Streams.DataRetention) là 24 giờ.<br />Tối thiểu: -1<br />Tối đa: 604.800 |
| MaximumRetryAttempts | N | -1 | -1 nghĩa là vô hạn: record thất bại được retry cho tới khi record hết hạn<br />Tối thiểu: 0<br />Tối đa: 10.000 |
| ParallelizationFactor | N | 1 | Tối đa: 10 |
| StartingPosition | Y | N/A | TRIM\_HORIZON hoặc LATEST |
| TumblingWindowInSeconds | N | N/A | Tối thiểu: 0<br />Tối đa: 900 |

**💡 Giải thích thêm**

Hai giá trị mặc định `-1` là điều cần để ý nhất: không đặt gì thì một record lỗi được retry tới khi nó hết hạn trong stream, tức tới 24 giờ.
