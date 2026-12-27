# Lambda parameters for Amazon SQS event source mappings

> Nguồn: **AWS Lambda Developer Guide — Lambda parameters for Amazon SQS event source mappings**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-sqs-parameters.html>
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

Mọi loại event source của Lambda dùng chung các API operation [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) và [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html). Tuy nhiên, chỉ một số tham số áp dụng cho Amazon SQS.

| Tham số | Bắt buộc | Mặc định | Ghi chú |
| --- | --- | --- | --- |
| BatchSize | N | 10 | Với standard queue, tối đa là 10.000. Với FIFO queue, tối đa là 10, hoặc 10.000 nếu event source mapping dùng [provisioned mode](03-11-17-00-with-sqs.md). Với batch size trên 10, bạn cũng phải đặt `MaximumBatchingWindowInSeconds` ít nhất 1 giây. |
| Enabled | N | true | không có |
| EventSourceArn | Y | N/A | ARN của data stream hoặc một stream consumer |
| FunctionName | Y | N/A | không có |
| FilterCriteria | N | N/A | [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md) |
| FunctionResponseTypes | N | N/A | Để Event Function báo cáo các thất bại cụ thể trong một batch, đưa giá trị `ReportBatchItemFailures` vào `FunctionResponseTypes`. Để biết thêm thông tin, xem [Implementing partial batch responses](03-11-17-03-services-sqs-errorhandling.md). |
| MaximumBatchingWindowInSeconds | N | 0 | 0 tới 300 giây. Với FIFO queue, bạn chỉ có thể đặt batching window trên các event source mapping dùng provisioned mode. |
| ProvisionedPollerConfig | N | N/A | Cấu hình số event poller riêng tối thiểu (2-200) và tối đa (2-2000) cho SQS event source mapping. Mỗi poller có thể xử lý tối đa 1 MB/giây throughput và 10 concurrent invoke. |
| ScalingConfig | N | N/A | [Configuring maximum concurrency for Amazon SQS event sources](03-11-17-02-services-sqs-scaling.md) |

**💡 Giải thích thêm**

Hai ghi chú trong bảng gốc cần đọc cẩn thận:

- **EventSourceArn** được mô tả là ARN của data stream hoặc stream consumer. Với SQS, giá trị cần điền là ARN của **queue**, như trong [Tutorial: Using Lambda with Amazon SQS](03-11-17-06-with-sqs-example.md).
- **ProvisionedPollerConfig** ghi tối đa 2.000 poller, còn trang [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md) ghi 10.000.
