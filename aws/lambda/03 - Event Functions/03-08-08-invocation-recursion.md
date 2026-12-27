# Use Lambda recursive loop detection to prevent infinite loops

> Nguồn: **AWS Lambda Developer Guide — Use Lambda recursive loop detection to prevent infinite loops**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-recursion.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu về recursive loop detection](#1-hiểu-về-recursive-loop-detection)
2. [Dịch vụ AWS và SDK được hỗ trợ](#2-dịch-vụ-aws-và-sdk-được-hỗ-trợ)
3. [Thông báo về recursive loop](#3-thông-báo-về-recursive-loop)
4. [Phản hồi thông báo phát hiện recursive loop](#4-phản-hồi-thông-báo-phát-hiện-recursive-loop)
5. [Cho phép Lambda Event Function chạy trong recursive loop](#5-cho-phép-lambda-event-function-chạy-trong-recursive-loop)
6. [Region hỗ trợ Lambda recursive loop detection](#6-region-hỗ-trợ-lambda-recursive-loop-detection)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn cấu hình một Lambda Event Function ghi output tới chính dịch vụ hoặc tài nguyên gọi function đó, bạn có thể tạo ra một vòng lặp đệ quy vô hạn. Ví dụ, một Lambda Event Function có thể ghi một message vào Amazon Simple Queue Service (Amazon SQS) queue, và queue này lại gọi chính function đó. Lần gọi này khiến function ghi thêm một message nữa vào queue, và message đó lại gọi function lần nữa.

Recursive loop ngoài ý muốn có thể khiến AWS account của bạn bị tính các khoản phí bất ngờ. Loop cũng có thể khiến Lambda [scale](03-09-00-lambda-concurrency.md) và dùng hết concurrency có sẵn của account. Để giúp giảm tác động của loop ngoài ý muốn, Lambda phát hiện một số loại recursive loop không lâu sau khi chúng xảy ra.

Mặc định, khi phát hiện một recursive loop, Lambda ngừng việc gọi function và thông báo cho bạn. Nếu thiết kế của bạn cố ý dùng pattern đệ quy, bạn có thể đổi cấu hình mặc định của function để cho phép nó được gọi đệ quy. Xem thêm [Cho phép Lambda Event Function chạy trong recursive loop](#5-cho-phép-lambda-event-function-chạy-trong-recursive-loop).

## 1. Hiểu về recursive loop detection

**📘 Theo docs AWS**

Recursive loop detection trong Lambda hoạt động bằng cách theo dõi event. Lambda là dịch vụ tính toán event-driven, chạy code function khi một số event nhất định xảy ra. Ví dụ, khi một item được thêm vào Amazon SQS queue hoặc Amazon Simple Notification Service (Amazon SNS) topic. Lambda truyền event tới function dưới dạng JSON object, chứa thông tin về thay đổi trong trạng thái hệ thống. Khi một event khiến function chạy, đó gọi là một *invocation*.

Để phát hiện recursive loop, Lambda dùng tracing header của [AWS X-Ray](https://docs.aws.amazon.com/xray/latest/devguide/aws-xray.html). Khi [dịch vụ AWS hỗ trợ recursive loop detection](#21-dịch-vụ-aws-được-hỗ-trợ) gửi event tới Lambda, các event đó được tự động gắn thêm metadata. Khi Lambda Event Function ghi một trong các event này tới một dịch vụ AWS được hỗ trợ khác bằng [phiên bản AWS SDK được hỗ trợ](#22-aws-sdk-được-hỗ-trợ), nó cập nhật metadata này. Metadata đã cập nhật có số lần event đó đã gọi function.

> **Lưu ý**
>
> Bạn không cần bật X-Ray active tracing để tính năng này hoạt động. Recursive loop detection được bật mặc định cho mọi khách hàng AWS. Dùng tính năng này không mất phí.

*Chain of requests* (chuỗi request) là một dãy Lambda invocation do cùng một event kích hoạt gây ra. Ví dụ, hãy hình dung một Amazon SQS queue gọi Lambda Event Function. Sau đó Lambda Event Function gửi event đã xử lý ngược về chính Amazon SQS queue đó, và queue lại gọi function lần nữa. Trong ví dụ này, mỗi invocation của function thuộc cùng một chain of requests.

Nếu function được gọi khoảng 16 lần trong cùng một chain of requests, Lambda tự động ngừng function invocation tiếp theo trong chuỗi request đó và thông báo cho bạn. Nếu function được cấu hình với nhiều trigger, các invocation từ trigger khác không bị ảnh hưởng.

> **Lưu ý**
>
> Kể cả khi thiết lập `maxReceiveCount` trên redrive policy của source queue cao hơn 16, cơ chế bảo vệ đệ quy của Lambda không ngăn Amazon SQS retry message sau khi recursive loop đã bị phát hiện và kết thúc. Khi Lambda phát hiện recursive loop và bỏ các invocation tiếp theo, nó trả về `RecursiveInvocationException` cho event source mapping. Việc này tăng giá trị `receiveCount` trên message. Lambda tiếp tục retry message, và tiếp tục chặn function invocation, cho tới khi Amazon SQS xác định `maxReceiveCount` đã bị vượt và gửi message tới dead-letter queue đã cấu hình.

Nếu bạn đã cấu hình [on-failure destination](03-08-02-03-invocation-async-retain-records.md) hoặc [dead-letter queue](03-08-02-03-invocation-async-retain-records.md) cho Event Function, Lambda cũng gửi event của invocation bị ngừng tới destination hoặc dead-letter queue. Khi cấu hình destination hoặc dead-letter queue cho function, hãy bảo đảm không dùng một event trigger hoặc event source mapping mà function cũng đang dùng. Nếu bạn gửi event tới chính tài nguyên gọi function, bạn có thể tạo ra một recursive loop khác, và loop này cũng bị kết thúc. Nếu bạn tắt recursion loop detection, loop này không bị kết thúc.

**💡 Giải thích thêm**

Con số khoảng 16 lần tính theo *chain of requests*, tức các invocation cùng bắt nguồn từ một event. Function được gọi hàng nghìn lần bởi các event độc lập thì không bị coi là loop.

## 2. Dịch vụ AWS và SDK được hỗ trợ

**📘 Theo docs AWS**

Lambda chỉ phát hiện được các recursive loop có một số dịch vụ AWS được hỗ trợ. Để recursive loop được phát hiện, Event Function cũng phải dùng một trong các AWS SDK được hỗ trợ.

### 2.1 Dịch vụ AWS được hỗ trợ

**📘 Theo docs AWS**

Hiện Lambda phát hiện recursive loop giữa các function của bạn, Amazon SQS, Amazon S3, Amazon SNS và Amazon EventBridge Custom event bus. Lambda cũng phát hiện loop chỉ gồm các Lambda Event Function, có thể gọi lẫn nhau đồng bộ hoặc bất đồng bộ. Các sơ đồ sau cho thấy một số ví dụ về loop mà Lambda phát hiện được:

![Sơ đồ các recursive loop giữa một Lambda function, Amazon SNS, Amazon S3 và một Amazon SQS queue.](https://docs.aws.amazon.com/lambda/latest/dg/images/RunawayWorkloadDetected_v3.png)

Khi một dịch vụ AWS khác như Amazon DynamoDB là một phần của loop, hiện Lambda không phát hiện và ngừng được nó.

Vì hiện Lambda chỉ phát hiện recursive loop có Amazon SQS, Amazon S3, Amazon SNS và Amazon EventBridge Custom event bus, các loop có dịch vụ AWS khác vẫn có thể khiến Lambda Event Function bị dùng ngoài ý muốn.

Để đề phòng các khoản phí bất ngờ tính vào AWS account, chúng tôi khuyến nghị bạn cấu hình [Amazon CloudWatch alarm](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html) để cảnh báo về các kiểu sử dụng bất thường. Ví dụ, bạn có thể cấu hình CloudWatch thông báo khi concurrency hoặc số invocation của Lambda Event Function tăng đột biến. Bạn cũng có thể cấu hình một [billing alarm](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/monitor_estimated_charges_with_cloudwatch.html) để thông báo khi chi tiêu trong account vượt ngưỡng bạn chỉ định. Hoặc, bạn có thể dùng [AWS Cost Anomaly Detection](https://docs.aws.amazon.com/cost-management/latest/userguide/manage-ad.html) để cảnh báo về các kiểu tính phí bất thường.

### 2.2 AWS SDK được hỗ trợ

**📘 Theo docs AWS**

Để Lambda phát hiện recursive loop, function phải dùng một trong các phiên bản SDK sau hoặc cao hơn:

| Runtime | Phiên bản AWS SDK tối thiểu bắt buộc |
| --- | --- |
| Node.js | 2.1147.0 (SDK version 2)<br>3.105.0 (SDK version 3) |
| Python | 1.24.46 (boto3)<br>1.27.46 (botocore) |
| Java 8 và Java 11 | 2.17.135 |
| Java 17 | 2.20.81 |
| Java 21 | 2.21.24 |
| .NET | 3.7.293.0 |
| Ruby | 3.134.0 |
| PHP | 3.232.0 |
| Go | V2 SDK 1.57.0 |

Một số Lambda runtime như Python và Node.js có sẵn một phiên bản AWS SDK. Nếu phiên bản SDK có trong runtime của function thấp hơn mức tối thiểu bắt buộc, bạn có thể thêm một phiên bản SDK được hỗ trợ vào deployment package của function. Bạn cũng có thể thêm một phiên bản SDK được hỗ trợ vào function bằng [Lambda layer](03-16-00-chapter-layers.md). Để xem danh sách SDK có trong mỗi Lambda runtime, xem [Lambda Event Function runtimes](03-05-00-lambda-runtimes.md).

## 3. Thông báo về recursive loop

**📘 Theo docs AWS**

Khi Lambda ngừng một recursive loop, bạn nhận thông báo qua [Health Dashboard](https://aws.amazon.com/premiumsupport/technology/aws-health-dashboard/) và qua email. Bạn cũng có thể dùng CloudWatch metric để giám sát số invocation đệ quy mà Lambda đã ngừng.

### 3.1 Thông báo Health Dashboard

**📘 Theo docs AWS**

Khi Lambda ngừng một invocation đệ quy, Health Dashboard hiển thị một thông báo trên trang **Your account health**, trong [Open and recent issues](https://health.aws.amazon.com/health/home#/account/dashboard/open-issues). Lưu ý rằng có thể mất tới 3,5 giờ sau khi Lambda ngừng một invocation đệ quy thì thông báo này mới hiển thị. Để biết thêm về cách xem event của account trong Health Dashboard, xem [Getting started with your AWS Health Dashboard – Your account health](https://docs.aws.amazon.com/health/latest/ug/getting-started-health-dashboard.html) trong *AWS Health User Guide*.

### 3.2 Cảnh báo qua email

**📘 Theo docs AWS**

Khi Lambda lần đầu ngừng một invocation đệ quy của Event Function, nó gửi cho bạn một email cảnh báo. Lambda gửi tối đa một email mỗi 24 giờ cho mỗi function trong AWS account. Sau khi Lambda gửi một email thông báo, bạn sẽ không nhận thêm email nào cho function đó trong 24 giờ tiếp theo, kể cả khi Lambda ngừng thêm các invocation đệ quy của function. Lưu ý rằng có thể mất tới 3,5 giờ sau khi Lambda ngừng một invocation đệ quy thì bạn mới nhận được email cảnh báo này.

Lambda gửi email cảnh báo recursive loop tới primary account contact và alternate operations contact của AWS account. Để biết cách xem hoặc cập nhật địa chỉ email trong account, xem [Updating contact information](https://docs.aws.amazon.com/accounts/latest/reference/manage-acct-update-contact.html) trong *AWS General Reference*.

### 3.3 Amazon CloudWatch metric

**📘 Theo docs AWS**

[CloudWatch metric](03-10-01-02-monitoring-metrics-types.md) `RecursiveInvocationsDropped` ghi lại số function invocation mà Lambda đã ngừng vì function được gọi quá khoảng 16 lần trong một chain of requests. Lambda phát ra metric này ngay khi ngừng một invocation đệ quy. Để xem metric này, làm theo hướng dẫn [Viewing metrics on the CloudWatch console](03-10-01-00-monitoring-metrics.md) và chọn metric `RecursiveInvocationsDropped`.

**💡 Giải thích thêm**

| Kênh | Khi nào bạn thấy |
| --- | --- |
| CloudWatch metric `RecursiveInvocationsDropped` | Ngay khi Lambda ngừng invocation |
| Health Dashboard | Có thể trễ tới 3,5 giờ |
| Email | Có thể trễ tới 3,5 giờ, tối đa một email mỗi 24 giờ cho mỗi function |

## 4. Phản hồi thông báo phát hiện recursive loop

**📘 Theo docs AWS**

Khi Event Function được gọi quá khoảng 16 lần bởi cùng một event kích hoạt, Lambda ngừng function invocation tiếp theo của event đó để phá recursive loop. Để ngăn một recursive loop mà Lambda đã phá tái diễn, làm như sau:

- Giảm [concurrency](03-09-00-lambda-concurrency.md) có sẵn của function về 0, việc này throttle mọi invocation sau đó.
- Gỡ hoặc tắt trigger hay event source mapping đang gọi function.
- Xác định và sửa lỗi code ghi event ngược về tài nguyên AWS đang gọi function. Một nguồn lỗi thường gặp là khi bạn dùng biến để định nghĩa event source và đích của function. Kiểm tra xem bạn có đang dùng cùng một giá trị cho cả hai biến hay không.

Ngoài ra, nếu event source của Lambda Event Function là một Amazon SQS queue, hãy cân nhắc [cấu hình dead-letter queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-configure-dead-letter-queue.html) trên source queue.

> **Lưu ý**
>
> Hãy bảo đảm bạn cấu hình dead-letter queue trên source queue, không phải trên Lambda Event Function. Dead-letter queue mà bạn cấu hình trên function được dùng cho [asynchronous invocation queue](03-08-02-00-invocation-async.md) của function, không dùng cho event source queue.

Nếu event source là một Amazon SNS topic, hãy cân nhắc thêm [on-failure destination](03-08-02-03-invocation-async-retain-records.md) cho function.

**Để giảm concurrency có sẵn của Event Function về 0 (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function.
3. Chọn **Throttle**.
4. Trong hộp thoại **Throttle your function**, chọn **Confirm**.

**Để gỡ trigger hoặc event source mapping của Event Function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function.
3. Chọn tab **Configuration**, rồi chọn **Triggers**.
4. Trong **Triggers**, chọn trigger hoặc event source mapping bạn muốn xóa, rồi chọn **Delete**.
5. Trong hộp thoại **Delete triggers**, chọn **Delete**.

**Để tắt event source mapping của Event Function (AWS CLI)**

1. Để tìm UUID của event source mapping bạn muốn tắt, chạy lệnh AWS Command Line Interface (AWS CLI) [list-event-source-mappings](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/list-event-source-mappings.html).

```
aws lambda list-event-source-mappings
```

2. Để tắt event source mapping, chạy lệnh AWS CLI [update-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html) sau.

```
aws lambda update-event-source-mapping --function-name MyFunction \
--uuid a1b2c3d4-5678-90ab-cdef-EXAMPLE11111 --no-enabled
```

## 5. Cho phép Lambda Event Function chạy trong recursive loop

**📘 Theo docs AWS**

Nếu thiết kế của bạn cố ý dùng recursive loop, bạn có thể cấu hình Lambda Event Function để cho phép nó được gọi đệ quy. Chúng tôi khuyến nghị bạn tránh dùng recursive loop trong thiết kế. Lỗi triển khai có thể khiến các invocation đệ quy dùng hết concurrency có sẵn của AWS account và khiến account bị tính các khoản phí bất ngờ.

> **Quan trọng**
>
> Nếu bạn dùng recursive loop, hãy thận trọng với chúng. Triển khai các rào chắn theo best practice để giảm tối đa rủi ro từ lỗi triển khai. Để tìm hiểu thêm về best practice khi dùng pattern đệ quy, xem [Recursive patterns that cause run-away Lambda functions](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/recursive-runaway) trên Serverless Land.

Bạn có thể cấu hình function cho phép recursive loop bằng Lambda console, AWS Command Line Interface (AWS CLI) và API [PutFunctionRecursionConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionRecursionConfig.html). Bạn cũng có thể cấu hình thiết lập recursive loop detection của function trong AWS SAM và CloudFormation.

Mặc định, Lambda phát hiện và kết thúc recursive loop. Trừ khi thiết kế của bạn cố ý dùng recursive loop, chúng tôi khuyến nghị bạn không đổi cấu hình mặc định của function.

Lưu ý rằng khi bạn cấu hình function cho phép recursive loop, [CloudWatch metric](03-10-01-02-monitoring-metrics-types.md) `RecursiveInvocationsDropped` không được phát ra.

**Console**

**Để cho phép Event Function chạy trong recursive loop (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function để mở trang chi tiết function.
3. Chọn tab **Configuration**, rồi chọn **Concurrency and recursion detection**.
4. Cạnh **Recursive loop detection**, chọn **Edit**.
5. Chọn **Allow recursive loops**.
6. Chọn **Save**.

**AWS CLI**

Bạn có thể dùng API [PutFunctionRecursionConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionRecursionConfig.html) để cho phép function được gọi trong recursive loop. Chỉ định `Allow` cho tham số recursive loop. Ví dụ, bạn có thể gọi API này bằng lệnh AWS CLI `put-function-recursion-config`:

```bash
aws lambda put-function-recursion-config --function-name yourFunctionName --recursive-loop Allow
```

Bạn có thể đổi cấu hình của Event Function về thiết lập mặc định để Lambda kết thúc recursive loop khi phát hiện chúng. Sửa cấu hình function bằng Lambda console hoặc AWS CLI.

**Console**

**Để cấu hình Event Function sao cho recursive loop bị kết thúc (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function để mở trang chi tiết function.
3. Chọn tab **Configuration**, rồi chọn **Concurrency and recursion detection**.
4. Cạnh **Recursive loop detection**, chọn **Edit**.
5. Chọn **Terminate recursive loops**.
6. Chọn **Save**.

**AWS CLI**

Bạn có thể dùng API [PutFunctionRecursionConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionRecursionConfig.html) để cấu hình function sao cho Lambda kết thúc recursive loop khi phát hiện chúng. Chỉ định `Terminate` cho tham số recursive loop. Ví dụ, bạn có thể gọi API này bằng lệnh AWS CLI `put-function-recursion-config`:

```bash
aws lambda put-function-recursion-config --function-name yourFunctionName --recursive-loop Terminate
```

## 6. Region hỗ trợ Lambda recursive loop detection

**📘 Theo docs AWS**

Lambda recursive loop detection được hỗ trợ ở mọi [commercial Region](https://docs.aws.amazon.com/general/latest/gr/glos-chap.html#region).
