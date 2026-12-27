# Configuring scaling behavior for SQS event source mappings

> Nguồn: **AWS Lambda Developer Guide — Configuring scaling behavior for SQS event source mappings**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-sqs-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình maximum concurrency cho Amazon SQS event source](#1-cấu-hình-maximum-concurrency-cho-amazon-sqs-event-source)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể kiểm soát hành vi scale của Amazon SQS event source mapping qua thiết lập maximum concurrency hoặc bằng cách bật provisioned mode. Hai tùy chọn này loại trừ lẫn nhau.

Mặc định, Lambda tự động scale event poller theo lượng message. Khi bật provisioned mode, bạn cấp phát số tài nguyên polling riêng tối thiểu và tối đa, luôn sẵn sàng xử lý các kiểu traffic dự kiến. Bạn có thể tối ưu hiệu năng của event source mapping theo hai cách:

- Standard mode (mặc định): Lambda tự động quản lý việc scale, bắt đầu với số poller nhỏ và scale lên hoặc xuống theo workload.
- Provisioned mode: Bạn cấu hình tài nguyên polling riêng với giới hạn tối thiểu và tối đa, cho phép scale nhanh hơn 3 lần và năng lực xử lý cao hơn tới 16 lần.

Với standard queue, Lambda dùng [long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html#sqs-long-polling) để poll một queue cho tới khi queue đó hoạt động. Khi có message, Lambda bắt đầu xử lý năm batch cùng lúc với năm concurrent invocation của Event Function. Nếu vẫn còn message, Lambda tăng số process đang đọc batch thêm tối đa 300 concurrent invoke mỗi phút. Số invoke tối đa mà một event source mapping có thể xử lý đồng thời là 1.250. Khi traffic thấp, Lambda giảm việc xử lý về năm concurrent invoke, và có thể tối ưu xuống chỉ còn 2 concurrent invoke để giảm số Amazon SQS call và chi phí tương ứng. Tuy nhiên, tối ưu này không có khi bạn bật thiết lập maximum concurrency.

Với FIFO queue, Lambda gửi message tới function theo thứ tự nhận được. Khi gửi một message tới FIFO queue, bạn chỉ định một [message group ID](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/using-messagegroupid-property.html). Amazon SQS đảm bảo các message trong cùng group được chuyển tới Lambda theo thứ tự. Khi Lambda đọc message của bạn thành các batch, mỗi batch có thể chứa message từ nhiều hơn một message group, nhưng thứ tự của các message được giữ nguyên. Nếu function trả về lỗi, function thực hiện mọi lần retry trên các message bị ảnh hưởng trước khi Lambda nhận thêm message từ cùng group.

Khi dùng provisioned mode, mỗi event poller có thể xử lý tối đa 1 MB/giây throughput, tối đa 10 concurrent invoke, hoặc tối đa 10 Amazon SQS polling API call mỗi giây. Lambda scale số event poller giữa mức tối thiểu và tối đa bạn cấu hình, nhanh chóng thêm tối đa 1.000 concurrency mỗi phút để xử lý Amazon SQS event một cách ổn định với độ trễ thấp. Dùng provisioned mode phát sinh thêm chi phí. Để biết chi tiết về giá, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing/).

Mỗi event poller dùng [long polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html) tới SQS queue với tối đa 10 lần poll mỗi giây, phát sinh chi phí SQS API request. Xem [Amazon SQS pricing](https://aws.amazon.com/sqs/pricing/) để biết chi tiết. Bạn kiểm soát việc scale và concurrency qua các thiết lập event poller tối thiểu và tối đa này, thay vì dùng thiết lập maximum concurrency, vì hai tùy chọn này không thể dùng cùng nhau.

> **Lưu ý**
>
> Bạn không thể dùng thiết lập maximum concurrency và provisioned mode cùng lúc. Khi provisioned mode được bật, bạn kiểm soát việc scale và concurrency của Amazon SQS event source mapping qua số event poller tối thiểu và tối đa.

**💡 Giải thích thêm**

Mức scale mặc định của standard queue, nếu message vẫn còn liên tục:

| Thời điểm | Concurrent invoke tối đa |
| --- | --- |
| Lúc bắt đầu | 5 |
| Sau 1 phút | 5 + 300 = 305 |
| Sau 2 phút | 605 |
| Sau 3 phút | 905 |
| Sau 4 phút | 1.205 |
| Trong phút thứ 5 | 1.250 (mức trần) |

Trang này ghi provisioned mode cho năng lực xử lý cao hơn tới **16 lần**, còn trang [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md) ghi **80 lần**. Con số 80 khớp với mức 100.000 concurrent invocation ghi ở [phần 1](#1-cấu-hình-maximum-concurrency-cho-amazon-sqs-event-source): 100.000 / 1.250 = 80.

## 1. Cấu hình maximum concurrency cho Amazon SQS event source

**📘 Theo docs AWS**

Bạn có thể dùng thiết lập maximum concurrency để kiểm soát hành vi scale của SQS event source. Lưu ý rằng không thể dùng maximum concurrency khi provisioned mode được bật. Thiết lập maximum concurrency giới hạn số instance chạy đồng thời của function mà một Amazon SQS event source có thể gọi. Maximum concurrency là thiết lập ở cấp event source. Nếu bạn có nhiều Amazon SQS event source ánh xạ tới một function, mỗi event source có thể có thiết lập maximum concurrency riêng.

Bạn có thể dùng maximum concurrency để ngăn một queue dùng hết [reserved concurrency](03-09-01-configuration-concurrency.md) của function hoặc phần còn lại của [concurrency quota của account](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md). Không tính phí khi cấu hình maximum concurrency trên một Amazon SQS event source.

Điều quan trọng là maximum concurrency và reserved concurrency là hai thiết lập độc lập. Đừng đặt maximum concurrency cao hơn reserved concurrency của function. Nếu bạn cấu hình maximum concurrency, đảm bảo reserved concurrency của function lớn hơn hoặc bằng tổng maximum concurrency của mọi Amazon SQS event source trên function. Nếu không, Lambda có thể throttle message của bạn.

Khi concurrency quota của account ở giá trị mặc định là 1.000, một Amazon SQS event source mapping có thể scale để gọi số function instance tới mức này, trừ khi bạn chỉ định maximum concurrency.

Nếu bạn được tăng concurrency quota mặc định của account, Lambda có thể không gọi được số function instance đồng thời tới mức quota mới. Mặc định, Lambda có thể scale để gọi tối đa 1.250 function instance đồng thời cho một Amazon SQS event source mapping. Nếu bạn cần concurrency cao hơn, bật provisioned mode. Provisioned mode scale tới 100.000 function invocation đồng thời. Để biết thêm thông tin, xem [Using provisioned mode with Amazon SQS event source mappings](03-11-17-00-with-sqs.md).

> **Lưu ý**
>
> Với FIFO queue, số concurrent invocation bị giới hạn bởi số [message group ID](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/using-messagegroupid-property.html) (`messageGroupId`) hoặc bởi thiết lập maximum concurrency, tùy giá trị nào thấp hơn. Ví dụ, nếu bạn có sáu message group ID và maximum concurrency được đặt là 10, function có thể có tối đa sáu concurrent invocation.

Bạn có thể cấu hình maximum concurrency trên các Amazon SQS event source mapping mới và có sẵn.

**Cấu hình maximum concurrency bằng Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Dưới **Function overview**, chọn **SQS**. Thao tác này mở tab **Configuration**.
4. Chọn Amazon SQS trigger và chọn **Edit**.
5. Với **Maximum concurrency**, nhập một số từ 2 tới 1.000. Để tắt maximum concurrency, để trống ô này.
6. Chọn **Save**.

**Cấu hình maximum concurrency bằng AWS Command Line Interface (AWS CLI)**

Dùng lệnh [update-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html) với tùy chọn `--scaling-config`. Ví dụ:

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --scaling-config '{"MaximumConcurrency":5}'
```

Để tắt maximum concurrency, nhập giá trị rỗng cho `--scaling-config`:

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --scaling-config "{}"
```

**Cấu hình maximum concurrency bằng Lambda API**

Dùng action [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) hoặc [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) với một object [ScalingConfig](https://docs.aws.amazon.com/lambda/latest/api/API_ScalingConfig.html).

**💡 Giải thích thêm**

| | Maximum concurrency | Reserved concurrency |
| --- | --- | --- |
| Đặt ở đâu | Từng event source | Cả function |
| Tác dụng | Giới hạn số instance mà **một queue** được gọi | Phần concurrency của **function** |

Ví dụ function có hai queue, maximum concurrency lần lượt là 10 và 20. Reserved concurrency của function nên ít nhất là 30. Nếu chỉ là 25, Lambda có thể throttle message.
