# How Lambda processes records from stream and queue-based event sources

> Nguồn: **AWS Lambda Developer Guide — How Lambda processes records from stream and queue-based event sources**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-eventsourcemapping.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Event source mapping khác direct trigger thế nào](#1-event-source-mapping-khác-direct-trigger-thế-nào)
2. [Cách gom batch](#2-cách-gom-batch)
3. [Provisioned mode](#3-provisioned-mode)
4. [Event source mapping API](#4-event-source-mapping-api)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Event source mapping* là một tài nguyên Lambda đọc các item từ dịch vụ dựa trên stream và queue, rồi gọi function với các batch record. Bên trong một event source mapping, các tài nguyên gọi là *event poller* chủ động poll message mới và gọi function. Mặc định, Lambda tự động scale event poller, nhưng với một số loại event source, bạn có thể dùng [provisioned mode](#3-provisioned-mode) để điều khiển số event poller tối thiểu và tối đa dành riêng cho event source mapping.

Các dịch vụ sau dùng event source mapping để gọi Lambda Event Function:

- [Amazon DocumentDB (with MongoDB compatibility) (Amazon DocumentDB)](03-11-05-00-with-documentdb.md)
- [Amazon DynamoDB](03-11-06-00-with-ddb.md)
- [Amazon Kinesis](03-11-11-00-with-kinesis.md)
- [Amazon MQ](03-11-13-00-with-mq.md)
- [Amazon Managed Streaming for Apache Kafka (Amazon MSK)](03-11-01-01-00-with-msk.md)
- [Self-managed Apache Kafka](03-11-01-02-00-with-kafka.md)
- [Amazon Simple Queue Service (Amazon SQS)](03-11-17-00-with-sqs.md)

> **Cảnh báo**
>
> Lambda event source mapping xử lý mỗi event ít nhất một lần, và record có thể bị xử lý trùng. Để tránh các vấn đề có thể xảy ra do event trùng lặp, chúng tôi đặc biệt khuyến nghị bạn làm cho code của function idempotent. Để tìm hiểu thêm, xem [How do I make my Lambda function idempotent](https://repost.aws/knowledge-center/lambda-function-idempotent) trong AWS Knowledge Center.

## 1. Event source mapping khác direct trigger thế nào

**📘 Theo docs AWS**

Một số dịch vụ AWS có thể gọi trực tiếp Lambda Event Function bằng *trigger*. Các dịch vụ này đẩy event tới Lambda, và function được gọi ngay khi event đã chỉ định xảy ra. Trigger phù hợp với các event rời rạc và xử lý real-time. Khi bạn [tạo trigger bằng Lambda console](03-11-00-lambda-services.md), console tương tác với dịch vụ AWS tương ứng để cấu hình event notification trên dịch vụ đó. Trigger thật ra được lưu và quản lý bởi dịch vụ sinh ra event, không phải bởi Lambda. Sau đây là một số ví dụ về dịch vụ dùng trigger để gọi Lambda Event Function:

- **Amazon Simple Storage Service (Amazon S3):** Gọi function khi một object được tạo, xóa hoặc sửa trong bucket. Xem thêm [Tutorial: Using an Amazon S3 trigger to invoke a Lambda Event Function](03-11-15-01-with-s3-example.md).
- **Amazon Simple Notification Service (Amazon SNS):** Gọi function khi một message được publish lên SNS topic. Xem thêm [Tutorial: Using AWS Lambda with Amazon Simple Notification Service](03-11-20-01-with-sns-example.md).
- **Amazon API Gateway:** Gọi function khi có API request tới một endpoint cụ thể. Xem thêm [Invoking a Lambda Event Function using an Amazon API Gateway endpoint](03-11-02-00-services-apigateway.md).

Event source mapping là tài nguyên Lambda được tạo và quản lý bên trong dịch vụ Lambda. Event source mapping được thiết kế để xử lý dữ liệu streaming khối lượng lớn hoặc message từ queue. Xử lý record từ stream hoặc queue theo batch hiệu quả hơn xử lý từng record một.

**💡 Giải thích thêm**

| | Trigger trực tiếp | Event source mapping |
| --- | --- | --- |
| Ai chủ động | Dịch vụ nguồn đẩy event tới Lambda | Event poller của Lambda poll dịch vụ nguồn |
| Được lưu và quản lý ở đâu | Dịch vụ sinh ra event | Lambda |
| Phù hợp với | Event rời rạc, xử lý real-time | Dữ liệu streaming khối lượng lớn, message từ queue |
| Ví dụ | S3, SNS, API Gateway | SQS, Kinesis, DynamoDB, Kafka, Amazon MQ, DocumentDB |

## 2. Cách gom batch

**📘 Theo docs AWS**

Mặc định, event source mapping gom các record lại thành một payload duy nhất mà Lambda gửi tới Event Function. Để tinh chỉnh cách gom batch, bạn có thể cấu hình batching window ([MaximumBatchingWindowInSeconds](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-MaximumBatchingWindowInSeconds)) và batch size ([BatchSize](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-response-BatchSize)). Batching window là khoảng thời gian tối đa để gom record vào một payload. Batch size là số record tối đa trong một batch. Lambda gọi function khi một trong ba điều kiện sau được thỏa:

- **Batching window đạt giá trị tối đa.** Hành vi mặc định của batching window khác nhau tùy event source cụ thể.
  - **Với event source Kinesis, DynamoDB và Amazon SQS:** Batching window mặc định là 0 giây. Nghĩa là Lambda gọi function ngay khi có record. Để đặt batching window, cấu hình `MaximumBatchingWindowInSeconds`. Bạn có thể đặt tham số này thành giá trị bất kỳ từ 0 tới 300 giây, theo bước 1 giây. Với Amazon SQS FIFO queue, batching window yêu cầu provisioned mode. Nếu bạn cấu hình batching window, window tiếp theo bắt đầu ngay khi function invocation trước đó hoàn tất.
  - **Với event source Amazon MSK, self-managed Apache Kafka, Amazon MQ và Amazon DocumentDB:** Batching window mặc định là 500 ms. Bạn có thể cấu hình `MaximumBatchingWindowInSeconds` thành giá trị bất kỳ từ 0 giây tới 300 giây, theo bước giây. Trong provisioned mode của Kafka event source mapping, khi bạn cấu hình batching window, window tiếp theo bắt đầu ngay khi batch trước đó hoàn tất. Với Kafka event source mapping không provisioned, khi bạn cấu hình batching window, window tiếp theo bắt đầu ngay khi function invocation trước đó hoàn tất.

    Để giảm tối đa độ trễ khi dùng Kafka event source mapping ở provisioned mode, đặt `MaximumBatchingWindowInSeconds` thành 0. Thiết lập này bảo đảm Lambda bắt đầu xử lý batch tiếp theo ngay sau khi hoàn tất function invocation hiện tại. Để biết thêm về xử lý độ trễ thấp, xem [Low latency Apache Kafka](03-11-01-09-with-kafka-low-latency.md).
  - **Với event source Amazon MQ và Amazon DocumentDB:** Batching window mặc định là 500 ms. Bạn có thể cấu hình `MaximumBatchingWindowInSeconds` thành giá trị bất kỳ từ 0 giây tới 300 giây, theo bước giây. Batching window bắt đầu ngay khi record đầu tiên đến.

    > **Lưu ý**
    >
    > Vì bạn chỉ có thể đổi `MaximumBatchingWindowInSeconds` theo bước giây, bạn không thể quay lại batching window mặc định 500 ms sau khi đã đổi nó. Để khôi phục batching window mặc định, bạn phải tạo một event source mapping mới.
- **Đạt batch size.** Batch size tối thiểu là 1. Batch size mặc định và tối đa phụ thuộc vào event source. Để biết chi tiết về các giá trị này, xem mô tả [BatchSize](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html#lambda-CreateEventSourceMapping-request-BatchSize) của thao tác API `CreateEventSourceMapping`.
- **Kích thước payload đạt [6 MB](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).** Bạn không thể thay đổi giới hạn này.

Sơ đồ sau minh họa ba điều kiện này. Giả sử một batching window bắt đầu tại `t = 7` giây. Trong kịch bản thứ nhất, batching window đạt mức tối đa 40 giây tại `t = 47` giây sau khi tích lũy 5 record. Trong kịch bản thứ hai, batch size đạt 10 trước khi batching window hết hạn, nên batching window kết thúc sớm. Trong kịch bản thứ ba, kích thước payload tối đa đạt tới trước khi batching window hết hạn, nên batching window kết thúc sớm.

![Batching window hết hạn khi đạt thời gian tối đa, đủ batch size, hoặc payload chạm 6 MB.](https://docs.aws.amazon.com/lambda/latest/dg/images/batching-window.png)

Chúng tôi khuyến nghị bạn test với nhiều kích thước batch và record khác nhau, để tần suất poll của mỗi event source khớp với tốc độ hoàn thành công việc của Event Function. Tham số `BatchSize` của [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) điều khiển số record tối đa có thể gửi tới function trong mỗi lần gọi. Batch size lớn hơn thường hấp thụ chi phí gọi function hiệu quả hơn trên một tập record lớn hơn, nhờ đó tăng throughput.

Lambda không chờ các [extension](03-17-00-lambda-extensions.md) đã cấu hình hoàn tất trước khi gửi batch tiếp theo đi xử lý. Nói cách khác, extension của bạn có thể tiếp tục chạy trong lúc Lambda xử lý batch record tiếp theo. Điều này có thể gây ra vấn đề throttling nếu bạn vượt thiết lập hoặc giới hạn [concurrency](03-09-00-lambda-concurrency.md) của account. Để phát hiện nguy cơ này, hãy giám sát function và kiểm tra xem [concurrency metric](03-09-04-monitoring-concurrency.md) có cao hơn dự kiến cho event source mapping hay không. Do thời gian giữa các lần gọi ngắn, Lambda có thể báo mức dùng concurrency cao hơn số shard trong thời gian ngắn. Điều này có thể đúng cả với Lambda Event Function không có extension.

Mặc định, nếu function trả về lỗi, event source mapping xử lý lại toàn bộ batch cho tới khi function thành công, hoặc các item trong batch hết hạn. Để bảo đảm xử lý đúng thứ tự, event source mapping tạm dừng xử lý shard bị ảnh hưởng cho tới khi lỗi được giải quyết. Với nguồn stream (DynamoDB và Kinesis), bạn có thể cấu hình số lần tối đa Lambda retry khi function trả về lỗi. Service error hoặc throttle khiến batch không tới được function thì không tính vào số lần retry. Bạn cũng có thể cấu hình event source mapping gửi một invocation record tới [destination](03-08-02-03-invocation-async-retain-records.md) khi nó loại bỏ một batch event.

**💡 Giải thích thêm**

Lambda gọi function ngay khi điều kiện *đầu tiên* trong ba điều kiện được thỏa: hết batching window, đủ batch size, hoặc payload chạm 6 MB.

Batching window theo nguồn:

| Event source | Mặc định | Khoảng đặt được |
| --- | --- | --- |
| Kinesis, DynamoDB, SQS | 0 giây | 0 tới 300 giây (SQS FIFO cần provisioned mode) |
| MSK, self-managed Kafka, Amazon MQ, DocumentDB | 500 ms | 0 tới 300 giây, đổi rồi thì không quay lại 500 ms được |

## 3. Provisioned mode

**📘 Theo docs AWS**

Lambda event source mapping dùng event poller để poll event source tìm message mới. Mặc định, Lambda quản lý việc autoscale các poller này dựa trên lượng message. Khi traffic message tăng, Lambda tự động tăng số event poller để xử lý tải, và giảm chúng khi traffic giảm.

Trong provisioned mode, bạn có thể tinh chỉnh throughput của event source mapping bằng cách định nghĩa giới hạn tối thiểu và tối đa cho các tài nguyên poll dành riêng, luôn sẵn sàng xử lý traffic dự kiến. Các tài nguyên này auto-scale nhanh hơn 3 lần để xử lý các đợt tăng đột biến event traffic, và cung cấp capacity cao hơn 16 lần để xử lý hàng triệu event. Điều này giúp bạn xây dựng workload event-driven phản hồi nhanh, có yêu cầu hiệu năng khắt khe.

Trong Lambda, một event poller là một đơn vị tính toán có năng lực throughput khác nhau tùy loại event source. Với Amazon MSK và self-managed Apache Kafka, mỗi event poller xử lý được tối đa 5 MB/giây throughput hoặc tối đa 5 concurrent invocation. Ví dụ, nếu event source sinh ra payload trung bình 1 MB và thời gian chạy trung bình của function là 1 giây, một Kafka event poller hỗ trợ được 5 MB/giây throughput và 5 concurrent Lambda invocation (giả sử không biến đổi payload). Với Amazon SQS, mỗi event poller xử lý được tối đa 1 MB/giây throughput hoặc tối đa 10 concurrent invocation. Dùng provisioned mode phát sinh thêm chi phí theo mức dùng event poller. Để biết chi tiết giá, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

Provisioned mode có sẵn cho event source Amazon MSK, self-managed Apache Kafka và Amazon SQS. Thiết lập concurrency cho bạn điều khiển việc scale function, còn provisioned mode cho bạn điều khiển throughput của event source mapping. Để bảo đảm hiệu năng tối đa, bạn có thể cần chỉnh hai thiết lập này độc lập với nhau.

Provisioned mode lý tưởng cho các ứng dụng real-time cần độ trễ xử lý event ổn định, như công ty dịch vụ tài chính xử lý luồng dữ liệu thị trường, nền tảng thương mại điện tử đưa ra gợi ý cá nhân hóa real-time, và công ty game quản lý tương tác trực tiếp của người chơi.

Mỗi event poller hỗ trợ năng lực throughput khác nhau:

- Với Amazon MSK và self-managed Apache Kafka: tối đa 5 MB/giây throughput hoặc tối đa 5 concurrent invoke
- Với Amazon SQS: tối đa 1 MB/giây throughput hoặc tối đa 10 concurrent invoke hoặc tối đa 10 lệnh gọi SQS polling API mỗi giây.

Với Amazon SQS event source mapping, bạn có thể đặt số poller tối thiểu từ 2 tới 200, mặc định là 2, và số tối đa từ 2 tới 10.000, mặc định là 200. Lambda scale số event poller trong khoảng tối thiểu và tối đa bạn đã cấu hình, nhanh chóng thêm tới 1.000 concurrency mỗi phút để xử lý event với độ trễ thấp và ổn định.

Với Kafka event source mapping, bạn có thể đặt số poller tối thiểu từ 1 tới 200, mặc định là 1, và số tối đa từ 1 tới 2.000, mặc định là 200. Lambda scale số event poller trong khoảng tối thiểu và tối đa bạn đã cấu hình dựa trên lượng event tồn đọng trong topic, để xử lý event với độ trễ thấp.

Lưu ý rằng với event source Amazon SQS, không thể dùng thiết lập maximum concurrency cùng provisioned mode. Khi dùng provisioned mode, bạn điều khiển concurrency qua thiết lập maximum event pollers.

Để biết chi tiết về cấu hình provisioned mode, xem các mục sau:

- [Configuring provisioned mode for Amazon MSK event source mappings](03-11-01-03-kafka-scaling-modes.md)
- [Configuring provisioned mode for self-managed Apache Kafka event source mappings](03-11-01-03-kafka-scaling-modes.md)
- [Using provisioned mode with Amazon SQS event source mappings](03-11-17-00-with-sqs.md)

Để giảm tối đa độ trễ trong provisioned mode, đặt `MaximumBatchingWindowInSeconds` thành 0. Thiết lập này bảo đảm Lambda bắt đầu xử lý batch tiếp theo ngay sau khi hoàn tất function invocation hiện tại. Để biết thêm về xử lý độ trễ thấp, xem [Low latency Apache Kafka](03-11-01-09-with-kafka-low-latency.md).

Sau khi cấu hình provisioned mode, bạn có thể quan sát mức dùng event poller của workload bằng cách giám sát metric `ProvisionedPollers`. Xem thêm [Event source mapping metrics](03-10-01-02-monitoring-metrics-types.md).

**💡 Giải thích thêm**

| | Amazon SQS | Amazon MSK và self-managed Kafka |
| --- | --- | --- |
| Mỗi poller | 1 MB/giây, hoặc 10 concurrent invoke, hoặc 10 lệnh poll mỗi giây | 5 MB/giây, hoặc 5 concurrent invoke |
| Số poller tối thiểu | 2 tới 200, mặc định 2 | 1 tới 200, mặc định 1 |
| Số poller tối đa | 2 tới 10.000, mặc định 200 | 1 tới 2.000, mặc định 200 |

## 4. Event source mapping API

**📘 Theo docs AWS**

Để quản lý event source bằng [AWS Command Line Interface (AWS CLI)](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) hoặc một [AWS SDK](https://aws.amazon.com/getting-started/tools-sdks/), bạn có thể dùng các thao tác API sau:

- [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html)
- [ListEventSourceMappings](https://docs.aws.amazon.com/lambda/latest/api/API_ListEventSourceMappings.html)
- [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html)
- [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html)
- [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html)
