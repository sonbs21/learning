# Tutorial: Using a cross-account Amazon SQS queue as an event source

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using a cross-account Amazon SQS queue as an event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-sqs-cross-account-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** trang gốc chỉ có code **Node.js**, nên file này giữ nguyên code đó.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
   - [1.1. Cài AWS Command Line Interface](#11-cài-aws-command-line-interface)
2. [Tạo execution role (Account A)](#2-tạo-execution-role-account-a)
3. [Tạo Event Function (Account A)](#3-tạo-event-function-account-a)
4. [Test Event Function (Account A)](#4-test-event-function-account-a)
5. [Tạo Amazon SQS queue (Account B)](#5-tạo-amazon-sqs-queue-account-b)
6. [Cấu hình event source (Account A)](#6-cấu-hình-event-source-account-a)
7. [Test toàn bộ thiết lập](#7-test-toàn-bộ-thiết-lập)
8. [Dọn dẹp resource](#8-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda Event Function tiêu thụ message từ một Amazon Simple Queue Service (Amazon SQS) queue ở một AWS account khác. Tutorial này liên quan tới hai AWS account: **Account A** là account chứa Lambda Event Function của bạn, và **Account B** là account chứa Amazon SQS queue.

## 1. Điều kiện cần

### 1.1. Cài AWS Command Line Interface

**📘 Theo docs AWS**

Nếu bạn chưa cài AWS Command Line Interface, làm theo các bước trong [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để cài.

Tutorial này cần một terminal hoặc shell dòng lệnh để chạy lệnh. Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10).

## 2. Tạo execution role (Account A)

**📘 Theo docs AWS**

Trong **Account A**, tạo một [execution role](03-23-01-00-lambda-intro-execution-role.md) cho function permission truy cập các AWS resource cần thiết.

**Để tạo execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) trong AWS Identity and Access Management (IAM) console.
2. Chọn **Create role**.
3. Tạo một role với các thuộc tính sau.
   - **Trusted entity** – **AWS Lambda**
   - **Permissions** – **AWSLambdaSQSQueueExecutionRole**
   - **Role name** – **cross-account-lambda-sqs-role**

Policy **AWSLambdaSQSQueueExecutionRole** có các permission mà function cần để đọc item từ Amazon SQS và ghi log vào Amazon CloudWatch Logs.

## 3. Tạo Event Function (Account A)

**📘 Theo docs AWS**

Trong **Account A**, tạo một Lambda Event Function xử lý các Amazon SQS message. Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region.

Code ví dụ Node.js sau ghi mỗi message vào một log trong CloudWatch Logs.

**Ví dụ index.mjs**

```javascript
export const handler = async function(event, context) {
  event.Records.forEach(record => {
    const { body } = record;
    console.log(body);
  });
  return {};
}
```

**Để tạo Event Function**

> **Lưu ý**
>
> Làm theo các bước này sẽ tạo một Node.js function. Với các ngôn ngữ khác, các bước tương tự, nhưng một số chi tiết khác đi.

1. Lưu code ví dụ thành một file tên `index.mjs`.
2. Tạo một deployment package.

```
zip function.zip index.mjs
```

3. Tạo function bằng lệnh AWS Command Line Interface (AWS CLI) `create-function`. Thay `arn:aws:iam::111122223333:role/cross-account-lambda-sqs-role` bằng ARN của execution role bạn đã tạo trước đó.

```
aws lambda create-function --function-name CrossAccountSQSExample \
--zip-file fileb://function.zip --handler index.handler --runtime nodejs24.x \
--role arn:aws:iam::111122223333:role/cross-account-lambda-sqs-role
```

**💡 Giải thích thêm**

Để làm tutorial này bằng Java, dùng lại function Java trong [Tutorial: Using Lambda with Amazon SQS](03-11-17-06-with-sqs-example.md): nó cũng ghi body của từng message vào log. Những phần liên quan tới hai account (role, access policy của queue, event source mapping) không phụ thuộc ngôn ngữ.

## 4. Test Event Function (Account A)

**📘 Theo docs AWS**

Trong **Account A**, tự test Lambda Event Function bằng lệnh AWS CLI `invoke` và một Amazon SQS event mẫu.

Nếu handler trả về bình thường mà không có exception, Lambda coi message đã được xử lý thành công và bắt đầu đọc các message mới trong queue. Sau khi xử lý thành công một message, Lambda tự động xóa nó khỏi queue. Nếu handler ném exception, Lambda coi batch message là chưa được xử lý thành công, và Lambda gọi function với cùng batch message đó.

1. Lưu JSON sau thành một file tên `input.txt`.

```
{
    "Records": [
        {
            "messageId": "059f36b4-87a3-44ab-83d2-661975830a7d",
            "receiptHandle": "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...",
            "body": "test",
            "attributes": {
                "ApproximateReceiveCount": "1",
                "SentTimestamp": "1545082649183",
                "SenderId": "AIDAIENQZJOLO23YVJ4VO",
                "ApproximateFirstReceiveTimestamp": "1545082649185"
            },
            "messageAttributes": {},
            "md5OfBody": "098f6bcd4621d373cade4e832627b4f6",
            "eventSource": "aws:sqs",
            "eventSourceARN": "arn:aws:sqs:us-east-1:111122223333:example-queue",
            "awsRegion": "us-east-1"
        }
    ]
}
```

   JSON trên mô phỏng một event mà Amazon SQS có thể gửi tới Lambda Event Function, trong đó `"body"` chứa message thật từ queue.

2. Chạy lệnh AWS CLI `invoke` sau.

```
aws lambda invoke --function-name CrossAccountSQSExample \
--cli-binary-format raw-in-base64-out \
--payload file://input.txt outputfile.txt
```

   Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt đây làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

3. Xác minh output trong file `outputfile.txt`.

## 5. Tạo Amazon SQS queue (Account B)

**📘 Theo docs AWS**

Trong **Account B**, tạo một Amazon SQS queue mà Lambda Event Function trong **Account A** có thể dùng làm event source. Lambda Event Function và Amazon SQS queue phải ở cùng AWS Region.

**Để tạo queue**

1. Mở [Amazon SQS console](https://console.aws.amazon.com/sqs).
2. Chọn **Create queue**.
3. Tạo một queue với các thuộc tính sau.
   - **Type** – **Standard**
   - **Name** – **LambdaCrossAccountQueue**
   - **Configuration** – Giữ các thiết lập mặc định.
   - **Access policy** – Chọn **Advanced**. Dán JSON policy sau vào. Thay các giá trị sau:
     - `111122223333`: AWS account ID của **Account A**
     - `444455556666`: AWS account ID của **Account B**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Id": "Queue1_Policy_UUID",
    "Statement": [
        {
            "Sid": "Queue1_AllActions",
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "arn:aws:iam::111122223333:role/cross-account-lambda-sqs-role"
                ]
            },
            "Action": "sqs:*",
            "Resource": "arn:aws:sqs:us-east-1:444455556666:LambdaCrossAccountQueue"
        }
    ]
}
```

   Policy này cấp cho Lambda execution role trong **Account A** permission tiêu thụ message từ Amazon SQS queue này.

4. Sau khi tạo queue, ghi lại Amazon Resource Name (ARN) của nó. Bạn cần ARN này ở bước tiếp theo khi gắn queue với Lambda Event Function.

**💡 Giải thích thêm**

Truy cập cross-account cần permission ở **cả hai** phía:

| Account | Thứ cần có | Tác dụng |
| --- | --- | --- |
| A | Execution role có `AWSLambdaSQSQueueExecutionRole` | Function được phép đọc từ SQS |
| B | Access policy của queue, `Principal` là role của Account A | Queue chấp nhận role đó |

Policy mẫu dùng `sqs:*`, tức là cho role mọi quyền trên queue, rộng hơn việc tiêu thụ message. Ngoài tutorial, hãy chỉ cấp những action cần thiết.

## 6. Cấu hình event source (Account A)

**📘 Theo docs AWS**

Trong **Account A**, tạo một event source mapping giữa Amazon SQS queue trong **Account B** và Lambda Event Function bằng cách chạy lệnh AWS CLI `create-event-source-mapping` sau. Thay `arn:aws:sqs:us-east-1:444455556666:LambdaCrossAccountQueue` bằng ARN của Amazon SQS queue bạn đã tạo ở bước trước.

```
aws lambda create-event-source-mapping --function-name CrossAccountSQSExample --batch-size 10 \
--event-source-arn arn:aws:sqs:us-east-1:444455556666:LambdaCrossAccountQueue
```

Để lấy danh sách event source mapping, chạy lệnh sau.

```
aws lambda list-event-source-mappings --function-name CrossAccountSQSExample \
--event-source-arn arn:aws:sqs:us-east-1:444455556666:LambdaCrossAccountQueue
```

## 7. Test toàn bộ thiết lập

**📘 Theo docs AWS**

Giờ bạn có thể test thiết lập như sau:

1. Trong **Account B**, mở [Amazon SQS console](https://console.aws.amazon.com/sqs).
2. Chọn **LambdaCrossAccountQueue** mà bạn đã tạo trước đó.
3. Chọn **Send and receive messages**.
4. Dưới **Message body**, nhập một message test.
5. Chọn **Send message**.

Lambda Event Function trong **Account A** sẽ nhận được message. Lambda tiếp tục poll queue để tìm cập nhật. Khi có message mới, Lambda gọi function với event data mới này từ queue. Function chạy và tạo log trong Amazon CloudWatch. Bạn có thể xem log trong [CloudWatch console](https://console.aws.amazon.com/cloudwatch).

## 8. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

Trong **Account A**, dọn dẹp execution role và Lambda Event Function.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của role vào ô nhập và chọn **Delete**.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

Trong **Account B**, dọn dẹp Amazon SQS queue.

**Để xóa Amazon SQS queue**

1. Đăng nhập vào AWS Management Console và mở Amazon SQS console tại [https://console.aws.amazon.com/sqs/](https://console.aws.amazon.com/sqs/).
2. Chọn queue bạn đã tạo.
3. Chọn **Delete**.
4. Nhập **confirm** vào ô nhập.
5. Chọn **Delete**.
