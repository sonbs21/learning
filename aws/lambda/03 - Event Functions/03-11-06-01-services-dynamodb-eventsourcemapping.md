# Process DynamoDB records with Lambda

> Nguồn: **AWS Lambda Developer Guide — Process DynamoDB records with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-dynamodb-eventsourcemapping.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo cross-account event source mapping](#1-tạo-cross-account-event-source-mapping)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tạo một event source mapping để bảo Lambda gửi record từ stream của bạn tới một Lambda Event Function. Bạn có thể tạo nhiều event source mapping để xử lý cùng một dữ liệu bằng nhiều Lambda Event Function, hoặc để xử lý item từ nhiều stream bằng một function duy nhất.

Bạn có thể cấu hình event source mapping để xử lý record từ một stream ở AWS account khác. Để tìm hiểu thêm, xem [Tạo cross-account event source mapping](#1-tạo-cross-account-event-source-mapping).

Để cấu hình function đọc từ DynamoDB Streams, gắn AWS managed policy [AWSLambdaDynamoDBExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaDynamoDBExecutionRole.html) vào execution role, rồi tạo một trigger **DynamoDB**.

**Để thêm permission và tạo trigger**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Chọn tab **Configuration**, rồi chọn **Permissions**.
4. Trong **Role name**, chọn link tới execution role của bạn. Link này mở role trong IAM console.

   ![Link tới execution role](https://docs.aws.amazon.com/lambda/latest/dg/images/execution-role.png)

5. Chọn **Add permissions**, rồi chọn **Attach policies**.

   ![Gắn policy trong IAM console](https://docs.aws.amazon.com/lambda/latest/dg/images/attach-policies.png)

6. Trong field tìm kiếm, nhập `AWSLambdaDynamoDBExecutionRole`. Thêm policy này vào execution role. Đây là một AWS managed policy chứa các permission mà function cần để đọc từ DynamoDB stream. Để biết thêm thông tin về policy này, xem [AWSLambdaDynamoDBExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaDynamoDBExecutionRole.html) trong *AWS Managed Policy Reference*.
7. Quay lại function trong Lambda console. Trong **Function overview**, chọn **Add trigger**.

   ![Phần Function overview của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/add-trigger.png)

8. Chọn một loại trigger.
9. Cấu hình các tùy chọn bắt buộc, rồi chọn **Add**.

Lambda hỗ trợ các tùy chọn sau cho DynamoDB event source:

**Các tùy chọn của event source**

- **DynamoDB table** – DynamoDB table để đọc record.
- **Batch size** – Số record gửi tới function trong mỗi batch, tối đa 10.000. Lambda truyền toàn bộ record trong batch tới function trong một lời gọi duy nhất, miễn là tổng kích thước event không vượt [giới hạn payload](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) của synchronous invocation (6 MB).
- **Batch window** – Chỉ định khoảng thời gian tối đa để gom record trước khi gọi function, tính bằng giây.
- **Starting position** – Chỉ xử lý record mới, hoặc xử lý mọi record đã có.
  - **Latest** – Xử lý các record mới được thêm vào stream.
  - **Trim horizon** – Xử lý mọi record trong stream.

  Sau khi xử lý các record đã có, function đã đuổi kịp và tiếp tục xử lý record mới.
- **On-failure destination** – Một standard SQS queue hoặc standard SNS topic cho các record không xử lý được. Khi Lambda loại bỏ một batch record vì quá cũ hoặc đã dùng hết số lần retry, Lambda gửi chi tiết về batch đó tới queue hoặc topic.
- **Retry attempts** – Số lần tối đa Lambda retry khi function trả về lỗi. Điều này không áp dụng cho lỗi service hoặc throttle, khi batch chưa tới được function.
- **Maximum age of record** – Tuổi tối đa của một record mà Lambda gửi tới function.
- **Split batch on error** – Khi function trả về lỗi, chia batch làm hai trước khi retry. Thiết lập batch size ban đầu của bạn không thay đổi.
- **Concurrent batches per shard** – Xử lý đồng thời nhiều batch từ cùng một shard.
- **Enabled** – Đặt true để bật event source mapping. Đặt false để dừng xử lý record. Lambda theo dõi record cuối cùng đã xử lý và tiếp tục từ điểm đó khi mapping được bật lại.

> **Lưu ý**
>
> Bạn không bị tính phí cho các GetRecords API call do Lambda gọi như một phần của DynamoDB trigger.

Để quản lý cấu hình event source sau này, chọn trigger trong designer.

## 1. Tạo cross-account event source mapping

**📘 Theo docs AWS**

Amazon DynamoDB giờ hỗ trợ [resource-based policy](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/access-control-resource-based.html). Với khả năng này, bạn có thể xử lý dữ liệu từ một DynamoDB stream ở một AWS account bằng Lambda Event Function ở một account khác.

Để tạo event source mapping cho Lambda Event Function dùng DynamoDB stream ở một AWS account khác, bạn phải cấu hình stream bằng một resource-based policy để cho Lambda Event Function permission đọc record. Để biết cách cấu hình stream cho truy cập cross-account, xem [Share access with cross-account Lambda functions](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/rbac-cross-account-access.html#rbac-analyze-cross-account-lambda-access) trong *Amazon DynamoDB Developer Guide*.

Khi đã cấu hình stream với một resource-based policy cho Lambda Event Function các permission cần thiết, tạo event source mapping với cross-account stream ARN. Bạn có thể tìm stream ARN trong tab **Exports and streams** của table, trong DynamoDB console của account kia.

Khi dùng Lambda console, dán stream ARN trực tiếp vào ô nhập DynamoDB table trong trang tạo event source mapping.

**Lưu ý:** Trigger xuyên Region (cross-region) không được hỗ trợ.
