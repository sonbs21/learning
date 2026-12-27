# Best practices for working with AWS Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Best practices for working with AWS Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/best-practices.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các link best practice về code của Node.js, TypeScript, Python, Ruby, Go, C# và Rust; các link Powertools của Python, TypeScript và .NET.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Code của Event Function](#1-code-của-event-function)
2. [Cấu hình của Event Function](#2-cấu-hình-của-event-function)
3. [Khả năng scale của Event Function](#3-khả-năng-scale-của-event-function)
4. [Metric và alarm](#4-metric-và-alarm)
5. [Làm việc với stream](#5-làm-việc-với-stream)
6. [Các thực hành tốt nhất về bảo mật](#6-các-thực-hành-tốt-nhất-về-bảo-mật)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là các thực hành tốt nhất được khuyến nghị khi dùng AWS Lambda.

**💡 Giải thích thêm**

Nếu chỉ nhớ năm điều, hãy nhớ:

1. Tạo SDK client và kết nối database ngoài handler để tái sử dụng.
2. Viết code idempotent, vì cùng một event có thể tới nhiều lần.
3. Đo bộ nhớ và timeout bằng test tải, đừng đoán.
4. Cấp quyền IAM tối thiểu.
5. Theo dõi bằng metric có sẵn và log JSON.

## 1. Code của Event Function

**📘 Theo docs AWS**

**Tận dụng việc tái sử dụng execution environment để cải thiện hiệu năng function.** Khởi tạo SDK client và kết nối database bên ngoài function handler, và cache các tài nguyên tĩnh ở local trong thư mục `/tmp`. Các invocation tiếp theo do cùng instance của function xử lý có thể tái sử dụng các tài nguyên này. Việc này tiết kiệm chi phí nhờ giảm thời gian chạy function.

Để tránh khả năng rò rỉ dữ liệu giữa các invocation, đừng dùng execution environment để lưu dữ liệu người dùng, event hoặc thông tin khác có ảnh hưởng về bảo mật. Nếu function phụ thuộc vào một trạng thái thay đổi được mà không thể lưu trong bộ nhớ bên trong handler, hãy cân nhắc tạo một function riêng hoặc các phiên bản function riêng cho từng người dùng.

**Dùng chỉ thị keep-alive để duy trì các kết nối lâu dài.** Lambda dọn các kết nối nhàn rỗi theo thời gian. Cố tái sử dụng một kết nối nhàn rỗi khi invoke function sẽ gây lỗi kết nối. Để duy trì kết nối lâu dài, dùng chỉ thị keep-alive gắn với runtime của bạn. Để xem ví dụ, xem [Reusing Connections with Keep-Alive in Node.js](https://docs.aws.amazon.com/sdk-for-javascript/v3/developer-guide/node-reusing-connections.html).

**Dùng [biến môi trường](03-07-08-00-configuration-envvars.md) để truyền các tham số vận hành cho function.** Ví dụ, nếu bạn ghi vào một Amazon S3 bucket, thay vì hard-code tên bucket, hãy cấu hình tên bucket dưới dạng biến môi trường.

**Tránh dùng invocation đệ quy** trong Lambda function, tức function tự invoke chính nó hoặc khởi động một process có thể invoke lại function. Điều này có thể dẫn tới lượng function invocation ngoài ý muốn và chi phí tăng cao. Nếu bạn thấy lượng invocation ngoài ý muốn, hãy đặt reserved concurrency của function thành `0` ngay lập tức để throttle mọi invocation tới function trong khi bạn cập nhật code.

**Đừng dùng các API không có tài liệu, không công khai** trong code Lambda function. Với các AWS Lambda managed runtime, Lambda định kỳ áp dụng các cập nhật bảo mật và chức năng cho API nội bộ của Lambda. Các cập nhật API nội bộ này có thể không tương thích ngược, dẫn tới hậu quả ngoài ý muốn như lỗi invocation nếu function phụ thuộc vào các API không công khai này. Xem [tham chiếu API](https://docs.aws.amazon.com/lambda/latest/api/welcome.html) để có danh sách các API công khai.

**Viết code idempotent.** Viết code idempotent cho function đảm bảo các event trùng lặp được xử lý theo cùng một cách. Code nên xác thực event đúng cách và xử lý gọn gàng các event trùng lặp. Để biết thêm thông tin, xem [How do I make my Lambda function idempotent?](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-function-idempotent/).

> **Lưu ý**
>
> Bạn có thể dùng Powertools for AWS Lambda để làm cho function idempotent. Để biết thêm thông tin, xem [Java - Idempotency utility](https://docs.aws.amazon.com/powertools/java/latest/utilities/idempotency/).

Để xem các thực hành tốt nhất về code theo ngôn ngữ, tham khảo mục sau:

- [Code best practices for Java Lambda Event Functions](03-04-05-01-java-handler.md)

**💡 Giải thích thêm**

Idempotent nghĩa là xử lý cùng một event hai lần cho kết quả như một lần. Cách làm phổ biến: lưu ID của event vào database với điều kiện "chưa tồn tại". Nếu ID đã có thì bỏ qua.

## 2. Cấu hình của Event Function

**📘 Theo docs AWS**

**Test hiệu năng Lambda Event Function** là một phần quan trọng để đảm bảo bạn chọn cấu hình bộ nhớ tối ưu. Mọi lần tăng bộ nhớ đều kéo theo mức tăng tương đương về CPU dành cho function. Mức dùng bộ nhớ của function được xác định theo từng lần invoke và có thể xem trong [Amazon CloudWatch](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/WhatIsCloudWatchLogs.html). Với mỗi lần invoke, một mục `REPORT:` được tạo ra, như dưới đây:

```
REPORT RequestId: 3604209a-e9a3-11e6-939a-754dd98c7be3	Duration: 12.34 ms	Billed Duration: 100 ms Memory Size: 128 MB	Max Memory Used: 18 MB
```

Bằng cách phân tích field `Max Memory Used:`, bạn có thể xác định function cần thêm bộ nhớ hay bạn đã cấp thừa bộ nhớ cho function.

**Để tìm cấu hình bộ nhớ phù hợp** cho function, chúng tôi khuyến nghị dùng dự án mã nguồn mở AWS Lambda Power Tuning. Để biết thêm thông tin, xem [AWS Lambda Power Tuning](https://github.com/alexcasalboni/aws-lambda-power-tuning) trên GitHub.

Để tối ưu hiệu năng function, chúng tôi cũng khuyến nghị deploy các thư viện có thể dùng Advanced Vector Extensions 2 (AVX2). Nhờ đó, bạn có thể xử lý các workload nặng, gồm machine learning inference, xử lý media, high performance computing (HPC), mô phỏng khoa học và mô hình hóa tài chính. Để biết thêm thông tin, xem [Creating faster AWS Lambda functions with AVX2](https://aws.amazon.com/blogs/compute/creating-faster-aws-lambda-functions-with-avx2/).

**Test tải Lambda Event Function** để xác định giá trị timeout tối ưu. Điều quan trọng là phân tích function chạy bao lâu để bạn xác định tốt hơn các vấn đề với một service phụ thuộc có thể làm concurrency của function tăng vượt dự kiến. Điều này đặc biệt quan trọng khi Lambda Event Function gọi mạng tới các tài nguyên có thể không chịu được mức scale của Lambda. Để biết thêm về test tải ứng dụng, xem [Distributed Load Testing on AWS](https://aws.amazon.com/solutions/implementations/distributed-load-testing-on-aws/).

**Dùng các quyền hạn chế nhất khi đặt IAM policy.** Hiểu rõ các tài nguyên và thao tác mà Lambda Event Function cần, và giới hạn execution role ở các quyền này. Để biết thêm thông tin, xem [Managing permissions in AWS Lambda](03-23-00-lambda-permissions.md).

**Nắm rõ [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).** Kích thước payload, file descriptor và dung lượng /tmp thường bị bỏ sót khi xác định giới hạn tài nguyên runtime.

**Xóa các Lambda Event Function bạn không còn dùng.** Nhờ vậy, các function không dùng sẽ không bị tính một cách không cần thiết vào giới hạn kích thước deployment package của bạn.

**Nếu bạn dùng Amazon Simple Queue Service** làm event source, hãy đảm bảo giá trị thời gian invocation dự kiến của function không vượt giá trị [Visibility Timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html) trên queue. Điều này áp dụng cho cả [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) và [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html).

- Với **CreateFunction**, AWS Lambda làm thất bại quá trình tạo function.
- Với **UpdateFunctionConfiguration**, có thể dẫn tới các invocation trùng lặp của function.

**💡 Giải thích thêm**

- Dòng `REPORT` mẫu của AWS là mẫu cũ: 12,34 ms nhưng bị tính 100 ms. Hiện Lambda tính phí theo từng 1 ms.
- "Giới hạn kích thước deployment package" ở ý xóa function thực ra là quota lưu trữ code của cả account trong một Region.
- Về SQS: nếu visibility timeout ngắn hơn thời gian chạy, message hiện lại trong queue khi function còn đang xử lý, và một instance khác sẽ xử lý trùng. Lúc tạo function, Lambda chưa biết queue nào sẽ gọi nó, nên lỗi mà docs gán cho `CreateFunction` thực tế xuất hiện khi bạn tạo event source mapping.

## 3. Khả năng scale của Event Function

**📘 Theo docs AWS**

**Nắm rõ các giới hạn throughput ở phía trước và phía sau.** Dù Lambda Event Function scale liền mạch theo tải, các phụ thuộc ở phía trước và phía sau có thể không có cùng khả năng throughput. Nếu bạn cần giới hạn mức scale tối đa của function, bạn có thể [cấu hình reserved concurrency](03-09-01-configuration-concurrency.md) cho function.

**Xây dựng khả năng chịu throttle.** Nếu function đồng bộ bị throttle do traffic vượt tốc độ scale của Lambda, bạn có thể dùng các chiến lược sau để cải thiện khả năng chịu throttle:

- **Dùng [timeout, retry và backoff có jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/)**. Hiện thực các chiến lược này giúp các invocation được retry phân bố đều hơn, và giúp đảm bảo Lambda có thể scale lên trong vài giây để giảm thiểu throttling với người dùng cuối.
- **Dùng [provisioned concurrency](03-09-02-provisioned-concurrency.md)**. Provisioned concurrency là số execution environment được khởi tạo trước mà Lambda cấp cho function. Lambda xử lý các request đi vào bằng provisioned concurrency khi có sẵn. Lambda cũng có thể scale function vượt trên cài đặt provisioned concurrency nếu cần. Cấu hình provisioned concurrency phát sinh thêm phí cho AWS account.

**💡 Giải thích thêm**

*Jitter* là thêm một khoảng chờ ngẫu nhiên vào mỗi lần retry. Không có nó, mọi client bị throttle cùng lúc sẽ cùng gọi lại một lúc và lại bị throttle.

## 4. Metric và alarm

**📘 Theo docs AWS**

**Dùng [CloudWatch metric với Lambda](03-10-01-00-monitoring-metrics.md) và [CloudWatch Alarms](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html)** thay vì tạo hoặc cập nhật metric từ bên trong code Lambda Event Function. Đây là cách hiệu quả hơn nhiều để theo dõi tình trạng của Lambda Event Function, cho phép bạn phát hiện vấn đề sớm trong quá trình phát triển. Chẳng hạn, bạn có thể cấu hình một alarm dựa trên thời lượng dự kiến của Lambda Event Function invocation để xử lý mọi điểm nghẽn hoặc độ trễ do code function gây ra.

**Phát custom metric bất đồng bộ bằng Embedded Metric Format (EMF).** Thay vì gọi API đồng bộ tới CloudWatch, dùng EMF để phát metric qua log của function. Cách này giảm độ trễ và cải thiện hiệu năng.

Tiện ích Metrics trong Powertools for AWS Lambda tự động xử lý định dạng EMF. Để biết thêm thông tin, xem tiện ích Metrics cho [Java](https://docs.aws.amazon.com/powertools/java/latest/core/metrics/) trong tài liệu Powertools for AWS Lambda. Để biết cách dùng EMF để tạo log ở định dạng metric, xem [Publishing logs with the embedded metric format](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/CloudWatch_Embedded_Metric_Format_Generation.html) trong Amazon CloudWatch User Guide.

**Dùng structured logging dạng JSON để quan sát tốt hơn.** Structured logging giúp việc tìm kiếm, lọc và phân tích log của function dễ hơn. Cân nhắc dùng tiện ích Logger của Powertools for AWS Lambda để tự động định dạng log theo JSON. Để biết thêm thông tin, xem tiện ích Logger cho [Java](https://docs.aws.amazon.com/powertools/java/latest/core/logging/) trong tài liệu Powertools for AWS Lambda.

**Dùng thư viện logging của bạn và [AWS Lambda Metrics and Dimensions](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/lam-metricscollected.html)** để bắt các lỗi ứng dụng (như ERR, ERROR và WARNING).

**Dùng [AWS Cost Anomaly Detection](https://docs.aws.amazon.com/cost-management/latest/userguide/manage-ad.html)** để phát hiện hoạt động bất thường trên account. Cost Anomaly Detection dùng machine learning để liên tục giám sát chi phí và mức sử dụng, đồng thời giảm thiểu cảnh báo sai. Cost Anomaly Detection dùng dữ liệu từ AWS Cost Explorer, vốn có độ trễ tới 24 giờ.

Do đó, có thể mất tới 24 giờ để phát hiện một bất thường sau khi việc sử dụng diễn ra. Để bắt đầu với Cost Anomaly Detection, trước tiên bạn phải [đăng ký Cost Explorer](https://docs.aws.amazon.com/cost-management/latest/userguide/ce-enable.html). Sau đó, [truy cập Cost Anomaly Detection](https://docs.aws.amazon.com/cost-management/latest/userguide/settingup-ad.html#access-ad).

## 5. Làm việc với stream

**📘 Theo docs AWS**

**Test với các batch size và kích thước bản ghi khác nhau** để tần suất polling của từng event source được điều chỉnh theo tốc độ function hoàn tất tác vụ. Tham số BatchSize của [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) kiểm soát số bản ghi tối đa có thể gửi tới function trong mỗi lần invoke. Batch size lớn hơn thường phân bổ overhead của lần invoke hiệu quả hơn trên một tập bản ghi lớn hơn, giúp tăng throughput.

Theo mặc định, Lambda invoke function ngay khi có bản ghi. Nếu batch mà Lambda đọc từ event source chỉ có một bản ghi, Lambda chỉ gửi một bản ghi tới function. Để tránh invoke function với số bản ghi nhỏ, bạn có thể yêu cầu event source buffer các bản ghi tới 5 phút bằng cách cấu hình một *batching window*. Trước khi invoke function, Lambda tiếp tục đọc bản ghi từ event source cho tới khi gom đủ một batch, batching window hết hạn, hoặc batch đạt giới hạn payload 6 MB. Để biết thêm thông tin, xem [Batching behavior](03-08-03-00-invocation-eventsourcemapping.md).

> **Cảnh báo**
>
> Lambda event source mapping xử lý mỗi event ít nhất một lần, và việc xử lý trùng lặp bản ghi có thể xảy ra. Để tránh các vấn đề tiềm ẩn liên quan tới event trùng lặp, chúng tôi đặc biệt khuyến nghị viết code function idempotent. Để tìm hiểu thêm, xem [How do I make my Lambda function idempotent](https://repost.aws/knowledge-center/lambda-function-idempotent) trong AWS Knowledge Center.

**Bật partial batch response cho xử lý stream.** Khi xử lý các batch bản ghi từ những stream như Kinesis hoặc DynamoDB Streams, bật partial batch response để Lambda chỉ retry các bản ghi thất bại thay vì toàn bộ batch. Việc này cải thiện hiệu quả xử lý và giảm việc xử lý lại không cần thiết. Tùy chọn, bạn có thể dùng tiện ích Batch của Powertools for AWS Lambda để đơn giản hóa các mẫu xử lý batch.

> **Lưu ý**
>
> Bạn có thể dùng Powertools for AWS Lambda để xử lý batch. Để biết thêm thông tin, xem [Java - Batch Processing](https://docs.aws.amazon.com/powertools/java/latest/utilities/batch/).

**Tăng throughput xử lý Kinesis stream bằng cách thêm shard.** Một Kinesis stream gồm một hoặc nhiều shard. Tốc độ Lambda có thể đọc dữ liệu từ Kinesis scale tuyến tính theo số shard.

Tăng số shard trực tiếp làm tăng số Lambda Event Function invocation đồng thời tối đa và có thể tăng throughput xử lý Kinesis stream. Để biết thêm về quan hệ giữa shard và function invocation, xem [Polling and batching streams](03-11-11-00-with-kinesis.md). Nếu bạn tăng số shard trong một Kinesis stream, hãy đảm bảo bạn đã chọn một partition key tốt (xem [Partition Keys](https://docs.aws.amazon.com/streams/latest/dev/key-concepts.html#partition-key)) cho dữ liệu, để các bản ghi liên quan nằm trên cùng shard và dữ liệu được phân bố đều.

**Dùng [Amazon CloudWatch](https://docs.aws.amazon.com/streams/latest/dev/monitoring-with-cloudwatch.html)** trên IteratorAge để xác định Kinesis stream có đang được xử lý hay không. Ví dụ, cấu hình một CloudWatch alarm với cài đặt tối đa là 30000 (30 giây).

**💡 Giải thích thêm**

`IteratorAge` cho biết bản ghi mới nhất vừa đọc đã nằm trong stream bao lâu. Giá trị tăng dần nghĩa là function xử lý chậm hơn tốc độ dữ liệu tới.

## 6. Các thực hành tốt nhất về bảo mật

**📘 Theo docs AWS**

**Giám sát việc sử dụng AWS Lambda theo các thực hành tốt nhất về bảo mật bằng AWS Security Hub CSPM.** Security Hub CSPM dùng các security control để đánh giá cấu hình tài nguyên và các tiêu chuẩn bảo mật nhằm giúp bạn tuân thủ nhiều khung tuân thủ khác nhau. Để biết thêm về cách dùng Security Hub CSPM để đánh giá tài nguyên Lambda, xem [AWS Lambda controls](https://docs.aws.amazon.com/securityhub/latest/userguide/lambda-controls.html) trong AWS Security Hub CSPM User Guide.

**Giám sát log hoạt động mạng của Lambda bằng Amazon GuardDuty Lambda Protection.** GuardDuty Lambda Protection giúp bạn nhận ra các mối đe dọa bảo mật tiềm ẩn khi Lambda Event Function được invoke trong AWS account. Ví dụ, nếu một function truy vấn một địa chỉ IP gắn với hoạt động liên quan tới tiền mã hóa. GuardDuty giám sát các log hoạt động mạng được tạo ra khi một Lambda Event Function được invoke. Để tìm hiểu thêm, xem [Lambda protection](https://docs.aws.amazon.com/guardduty/latest/ug/lambda-protection.html) trong *Amazon GuardDuty User Guide*.
