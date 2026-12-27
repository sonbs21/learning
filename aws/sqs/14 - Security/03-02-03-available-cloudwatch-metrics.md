# Các CloudWatch metric có sẵn cho Amazon SQS (Available CloudWatch metrics for Amazon SQS)

> Nguồn: [Available CloudWatch metrics for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-available-cloudwatch-metrics.html)

Amazon SQS gửi các metric sau tới CloudWatch.

> **Lưu ý (Note)**
>
> Với một số metric, kết quả là xấp xỉ do kiến trúc phân tán của Amazon SQS. Trong hầu hết trường hợp, con số sẽ gần với số message thực tế trong queue.

## Các metric của Amazon SQS (Amazon SQS metrics)

Amazon SQS tự động publish các metric vận hành lên [Amazon CloudWatch](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/WhatIsCloudWatch.html) dưới namespace `AWS/SQS`. Các metric này giúp bạn theo dõi tình trạng và hiệu năng của queue. Do bản chất phân tán của SQS, nhiều giá trị là xấp xỉ, nhưng đủ chính xác cho hầu hết quyết định vận hành.

> **Lưu ý (Note)**
>
> - Tất cả metric chỉ phát ra giá trị không âm khi queue đang active.
> - Một số metric (như `SentMessageSize`) không được phát ra cho tới khi có ít nhất một message được gửi.

| Metric | Mô tả | Đơn vị | Hành vi báo cáo | Ghi chú chính |
| --- | --- | --- | --- | --- |
| `ApproximateAgeOfOldestMessage` | Tuổi của message chưa xử lý lâu nhất trong queue. | Seconds | Được báo cáo nếu queue chứa ít nhất một message active. | <ul><li>Với standard queue, nếu một message được nhận từ ba lần trở lên mà không bị xóa, SQS chuyển nó xuống cuối queue. Khi đó metric phản ánh tuổi của message tiếp theo chưa vượt ngưỡng số lần nhận. Việc sắp xếp lại này xảy ra ngay cả khi có redrive policy.</li><li>Các message "poison-pill" (bị nhận lặp đi lặp lại nhưng không bao giờ bị xóa) được loại khỏi metric này cho tới khi được xử lý thành công.</li><li>Khi một message được chuyển sang DLQ sau khi vượt `maxReceiveCount`, tuổi được đặt lại. Khi đó, metric của DLQ phản ánh thời điểm message được chuyển — không phải thời điểm gửi ban đầu.</li><li>FIFO queue không sắp xếp lại message để giữ thứ tự. Một message thất bại sẽ chặn message group của nó cho tới khi bị xóa hoặc hết hạn. Nếu có cấu hình DLQ, message được gửi sang đó khi đạt ngưỡng số lần nhận.</li></ul> |
| `ApproximateNumberOfGroupsWithInflightMessages` | Chỉ cho FIFO. Số message group có một hoặc nhiều message đang in-flight. | Count | Được báo cáo nếu FIFO queue active. | <ul><li>Một message được coi là in-flight sau khi consumer nhận nó từ queue nhưng chưa xóa hoặc chưa hết hạn.</li><li>Metric này giúp troubleshoot và tối ưu throughput của FIFO queue. Giá trị cao thường cho thấy mức độ đồng thời (concurrency) tốt.</li><li>Nếu queue có backlog lớn mà giá trị này vẫn thấp, hãy cân nhắc scale consumer hoặc tăng số message group active.</li><li>Về giới hạn throughput và in-flight, xem [Amazon SQS quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-quotas.html).</li></ul> |
| `ApproximateNumberOfMessagesDelayed` | Số message trong queue đang bị trì hoãn (delayed) và chưa thể lấy ra ngay. | Count | Được báo cáo nếu queue có message delayed. | <ul><li>Áp dụng cho queue cấu hình delay mặc định và cho từng message gửi kèm tham số `DelaySeconds`.</li><li>Message delayed bị ẩn khỏi consumer cho tới khi hết thời gian delay, điều này có thể ảnh hưởng tới backlog hoặc throughput mà bạn quan sát thấy.</li></ul> |
| `ApproximateNumberOfMessagesNotVisible` | Số message in-flight đã được nhận nhưng chưa bị xóa hoặc hết hạn. | Count | Được báo cáo nếu có message in-flight. | <ul><li>Message vào trạng thái in-flight sau khi được gửi tới consumer qua API [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html).</li><li>Các message này tạm thời bị ẩn khỏi các consumer khác trong khoảng visibility timeout.</li><li>Dùng metric này để theo dõi độ trễ xử lý message hoặc consumer bị treo.</li><li>Trong một số ít trường hợp, một trong các server mà Amazon SQS dùng để lưu message có thể không khả dụng khi Amazon SQS báo cáo metric. Khi đó metric này có thể báo giá trị khác 0, kể cả khi queue thực ra trống hoặc chưa có call `ReceiveMessage` nào. Tình trạng này thường tự hết trong vài phút, nên nếu đặt alarm cho metric này, hãy đánh giá nhiều data point liên tiếp thay vì một giá trị khác 0 đơn lẻ.</li></ul> |
| `ApproximateNumberOfMessagesVisible` | Số message hiện sẵn sàng để lấy ra và xử lý. | Count | Được báo cáo nếu queue active. | <ul><li>Phản ánh backlog xử lý hiện tại của queue.</li><li>Không có giới hạn cứng về số message có thể tích lũy, nhưng chúng chịu ràng buộc của [retention period](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html#sqs-basic-architecture) đã cấu hình cho queue.</li><li>Giá trị cao liên tục có thể cho thấy consumer không đủ năng lực hoặc logic xử lý bị kẹt.</li></ul> |
| `NumberOfEmptyReceives`¹ | Số API call [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) không trả về message nào. | Count | Được báo cáo trong các operation nhận. | <ul><li>Metric này giúp phát hiện cách polling kém hiệu quả hoặc consumer instance không được tận dụng.</li><li>Giá trị cao có thể xảy ra khi queue trống, consumer dùng short polling, hoặc message được xử lý nhanh hơn tốc độ được tạo ra.</li><li>Đây không phải chỉ báo chính xác về trạng thái queue. Nó phản ánh hành vi phía service và có thể bao gồm các lần retry.</li></ul> |
| `NumberOfDeduplicatedSentMessages` | Chỉ cho FIFO. Số message đã gửi bị loại trùng (deduplicated) và không được thêm vào queue. | Count | Được báo cáo nếu phát hiện giá trị `MessageDeduplicationId` hoặc nội dung trùng. | <ul><li>SQS loại trùng message dựa trên `MessageDeduplicationId` hoặc hash nội dung (content-based, nếu được bật).</li><li>Giá trị cao có thể cho thấy một producer đang gửi lặp lại cùng một message trong cửa sổ deduplication 5 phút.</li><li>Dùng metric này để troubleshoot logic producer gửi dư thừa hoặc xác nhận deduplication hoạt động như mong đợi.</li></ul> |
| `NumberOfMessagesDeleted`¹ | Số message bị xóa thành công khỏi queue. | Count | Được báo cáo cho mỗi delete request có receipt handle hợp lệ. | <ul><li>Metric này đếm tất cả operation xóa thành công — kể cả khi cùng một message bị xóa nhiều lần.</li><li>Các lý do phổ biến khiến giá trị cao hơn mong đợi gồm:<ul><li>Xóa cùng một message nhiều lần bằng các receipt handle khác nhau, sau khi visibility timeout hết hạn và message được nhận lại.</li><li>Xóa trùng bằng cùng một receipt handle — vẫn trả về trạng thái thành công và làm tăng metric.</li></ul></li><li>Dùng metric này để theo dõi mức độ xử lý thành công, nhưng đừng coi nó là số lượng chính xác các message duy nhất đã bị xóa.</li></ul> |
| `NumberOfMessagesReceived`¹ | Số message được API [`ReceiveMessage`](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) trả về. | Count | Được báo cáo trong các operation nhận. | <ul><li>Bao gồm tất cả message trả về cho consumer, kể cả những message sau đó quay lại queue do hết visibility timeout.</li><li>Một message có thể được nhận nhiều lần nếu không bị xóa, khiến metric này có thể vượt số message đã gửi.</li><li>Dùng metric này để theo dõi hoạt động của consumer, nhưng đừng coi nó là số message duy nhất đã xử lý.</li></ul> |
| `NumberOfMessagesSent`¹ | Số message được thêm thành công vào queue. | Count | Được báo cáo cho mỗi lần gửi thủ công thành công. | <ul><li>Các call thủ công `SendMessage` hoặc `SendMessageBatch` được đếm, kể cả các call gửi trực tiếp tới DLQ.</li><li>Message được tự động chuyển sang DLQ sau khi vượt `maxReceiveCount` **không** được tính vào metric này.</li><li>Do đó, `NumberOfMessagesSent` có thể thấp hơn `NumberOfMessagesReceived` — đặc biệt nếu redrive policy đang âm thầm chuyển nhiều message sang DLQ.</li></ul> |
| `SentMessageSize`¹ | Kích thước các message được gửi thành công tới queue. | Bytes | Không được phát ra cho tới khi có ít nhất một message được gửi. | <ul><li>Metric này sẽ không xuất hiện trong CloudWatch console cho tới khi queue nhận message đầu tiên.</li><li>Dùng metric này để theo dõi kích thước từng message tính bằng byte. Hữu ích để phân tích xu hướng payload hoặc ước tính chi phí throughput.</li><li>Kích thước message tối đa của SQS là 1 MiB.</li></ul> |
| `ApproximateNumberOfNoisyGroups` | Số message group bị coi là "ồn" (noisy) trong một fair queue. Một noisy message group đại diện cho một tenant "hàng xóm ồn ào" (noisy neighbor) của queue multi-tenant. | Count | Giá trị không âm được báo cáo [nếu queue active](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html). | <ul><li>Giúp phát hiện vấn đề noisy neighbor tiềm ẩn trong môi trường multi-tenant bằng cách theo dõi các message group tiêu thụ tài nguyên không cân xứng.</li><li>Dùng metric này để đặt alarm kích hoạt khi số noisy group vượt ngưỡng chấp nhận được, báo hiệu vấn đề về tính công bằng (fairness) của queue.</li></ul> |
| `ApproximateNumberOfMessagesVisibleInQuietGroups` | Số message visible, không tính message từ các noisy message group. | Count | Giá trị không âm được báo cáo [nếu queue active](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html). | <ul><li>Cho thấy backlog của các message group có tốc độ bình thường, loại trừ message từ noisy neighbor.</li><li>Giúp xác định backlog xử lý thực sự của các message group điển hình bằng cách lọc bỏ ảnh hưởng của noisy neighbor.</li></ul> |
| `ApproximateNumberOfMessagesNotVisibleInQuietGroups` | Số message in-flight, không tính message từ các noisy message group. | Count | Giá trị không âm được báo cáo [nếu queue active](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html). | <ul><li>Theo dõi message in-flight (đang xử lý nhưng chưa xóa) từ các message group hoạt động bình thường.</li><li>Dùng metric này để theo dõi throughput xử lý của các message group bình thường và phát hiện nút thắt xử lý không do noisy neighbor gây ra.</li></ul> |
| `ApproximateNumberOfMessagesDelayedInQuietGroups` | Số message (không tính message từ noisy message group) đang bị delay và chưa thể đọc ngay. Message delayed xảy ra khi queue được cấu hình là [delay queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-delay-queues.html) hoặc khi message được gửi kèm tham số delay. | Count | Giá trị không âm được báo cáo [nếu queue active](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html). | <ul><li>Giúp theo dõi backlog message delayed từ các message group có throughput bình thường hoặc như mong đợi (khác với các group khối lượng lớn hoặc noisy).</li><li>Hữu ích để hiểu nhu cầu xử lý trong tương lai và lập kế hoạch capacity cho workload điển hình.</li></ul> |
| `ApproximateAgeOfOldestMessageInQuietGroups` | Tuổi của message chưa bị xóa lâu nhất trong queue, không tính message từ noisy message group. | Seconds | Giá trị không âm được báo cáo [nếu queue active](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/monitoring-using-cloudwatch.html). | <ul><li>Dùng để theo dõi việc tuân thủ SLA và phát hiện nút thắt xử lý ở các message group có throughput bình thường (khác với các group khối lượng lớn hoặc noisy vốn có thể làm lệch metric).</li><li>Dùng metric này để đặt alarm timeout xử lý message mà bỏ qua các message "già giả tạo" do noisy neighbor.</li></ul> |

¹ Các metric này phản ánh hoạt động ở cấp hệ thống và có thể bao gồm retry, message trùng lặp hoặc message delayed. Đừng dùng số đếm thô để ước tính trạng thái queue theo thời gian thực mà không tính tới vòng đời của message.

## Dead-letter queue (DLQ) và CloudWatch metric (Dead-letter queues (DLQs) and CloudWatch metrics)

Khi làm việc với DLQ, điều quan trọng là hiểu cách các metric của Amazon SQS hoạt động:

- **`NumberOfMessagesSent`** – Metric này hoạt động khác với DLQ:
  - **Gửi thủ công (Manual Sending)** – Message được gửi thủ công tới DLQ được metric này ghi nhận.
  - **Redrive tự động (Automatic Redrive)** – Message được tự động chuyển sang DLQ do xử lý thất bại **không** được metric này ghi nhận. Do đó, metric `NumberOfMessagesSent` và `NumberOfMessagesReceived` có thể chênh lệch với DLQ.
- **Metric khuyến nghị cho DLQ (Recommended Metric for DLQs)** – Để theo dõi trạng thái của DLQ, dùng metric `ApproximateNumberOfMessagesVisible`. Metric này cho biết số message hiện sẵn sàng để xử lý trong DLQ.

## Fair queue và CloudWatch metric (Fair queues and CloudWatch metrics)

Khi bạn dùng [fair queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fair-queues.html), Amazon SQS phát ra thêm các metric sau:

- `ApproximateNumberOfNoisyGroups`
- `ApproximateNumberOfMessagesVisibleInQuietGroups`
- `ApproximateNumberOfMessagesNotVisibleInQuietGroups`
- `ApproximateNumberOfMessagesDelayedInQuietGroups`
- `ApproximateAgeOfOldestMessageInQuietGroups`

> **Lưu ý (Note)**
>
> Mỗi metric `QuietGroup` là một tập con của metric `Approximate` tương ứng ở cấp queue tiêu chuẩn, nhưng loại trừ message từ các noisy neighbor group.

**Noisy group**

Một noisy message group đại diện cho một tenant noisy neighbor của queue multi-tenant.

**Quiet group**

Các message group không phải noisy group.

**Quan sát hành vi của SQS fair queue (Observing SQS fair queues behavior)**

Để theo dõi hiệu quả của Amazon SQS fair queue, bạn có thể so sánh các metric `Approximate...InQuietGroups` với các metric cấp queue tiêu chuẩn. Trong lúc lưu lượng của một tenant cụ thể tăng đột biến, các metric cấp queue chung có thể cho thấy backlog tăng hoặc tuổi message lớn hơn. Tuy nhiên, khi nhìn riêng các quiet group, bạn có thể thấy hầu hết message group hoặc tenant không noisy không bị ảnh hưởng, và ước tính được tổng số message group bị ảnh hưởng.

Mặc dù các metric mới này cho cái nhìn tổng quan tốt về hành vi của Amazon SQS fair queue, việc biết tenant cụ thể nào đang gây tải cũng rất có ích. [Amazon CloudWatch Contributor Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/ContributorInsights.html) cho phép bạn xem metric về top-N contributor, tổng số contributor duy nhất, và mức sử dụng của họ. Điều này đặc biệt hữu ích khi bạn xử lý hàng nghìn tenant — nếu phát metric truyền thống sẽ dẫn tới dữ liệu high-cardinality (và chi phí cao).

Để xem ví dụ cấu hình monitoring cho fair queue, xem sample trên [GitHub](https://github.com/aws-samples/sample-amazon-sqs-fair-queues).

## Dimension của Amazon SQS metric (Dimensions for Amazon SQS metrics)

Các Amazon SQS metric trong CloudWatch dùng một dimension duy nhất: **`QueueName`**. Toàn bộ dữ liệu metric được nhóm và lọc theo tên queue.

## Mẹo monitoring (Monitoring tips)

Theo dõi SQS hiệu quả bằng các metric chính và CloudWatch alarm để phát hiện backlog queue, tối ưu hiệu năng, và nằm trong giới hạn của service.

- Đặt [CloudWatch alarm](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html) dựa trên `ApproximateNumberOfMessagesVisible` để phát hiện backlog tăng.
- Theo dõi `NumberOfEmptyReceives` để tinh chỉnh tần suất poll và giảm chi phí API.
- Dùng `ApproximateNumberOfGroupsWithInflightMessages` trong FIFO queue để chẩn đoán giới hạn throughput.
- Xem lại [SQS quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-quotas.html) để hiểu ngưỡng metric và giới hạn của service.
