# Process Amazon Kinesis Data Streams records with Lambda

> Nguồn: **AWS Lambda Developer Guide — Process Amazon Kinesis Data Streams records with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-kinesis-create.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Kinesis event source mapping](#1-tạo-kinesis-event-source-mapping)
2. [Polling và vị trí bắt đầu của stream](#2-polling-và-vị-trí-bắt-đầu-của-stream)
3. [Tạo cross-account event source mapping](#3-tạo-cross-account-event-source-mapping)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để xử lý Amazon Kinesis Data Streams record bằng Lambda, tạo một Lambda event source mapping. Bạn có thể ánh xạ một Lambda Event Function với một standard iterator hoặc một enhanced fan-out consumer. Để biết thêm thông tin, xem [Polling and batching streams](03-11-11-00-with-kinesis.md).

## 1. Tạo Kinesis event source mapping

**📘 Theo docs AWS**

Để gọi Lambda Event Function với các record từ data stream, tạo một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md). Bạn có thể tạo nhiều event source mapping để xử lý cùng một dữ liệu bằng nhiều Lambda Event Function, hoặc để xử lý item từ nhiều data stream bằng một function duy nhất. Khi xử lý item từ nhiều stream, mỗi batch chỉ chứa record từ một shard hoặc stream duy nhất.

Bạn có thể cấu hình event source mapping để xử lý record từ một stream ở AWS account khác. Để tìm hiểu thêm, xem [Tạo cross-account event source mapping](#3-tạo-cross-account-event-source-mapping).

Trước khi tạo event source mapping, bạn cần cho Lambda Event Function permission đọc từ một Kinesis data stream. Lambda cần các permission sau để quản lý các resource liên quan tới Kinesis data stream của bạn:

- [kinesis:DescribeStream](https://docs.aws.amazon.com/lambda/latest/api/API_DescribeStream.html)
- [kinesis:DescribeStreamSummary](https://docs.aws.amazon.com/lambda/latest/api/API_DescribeStreamSummary.html)
- [kinesis:GetRecords](https://docs.aws.amazon.com/lambda/latest/api/API_GetRecords.html)
- [kinesis:GetShardIterator](https://docs.aws.amazon.com/lambda/latest/api/API_GetShardIterator.html)
- [kinesis:ListShards](https://docs.aws.amazon.com/lambda/latest/api/API_ListShards.html)
- [kinesis:SubscribeToShard](https://docs.aws.amazon.com/lambda/latest/api/API_SubscribeToShard.html)

AWS managed policy [AWSLambdaKinesisExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaKinesisExecutionRole.html) có các permission này. Thêm managed policy này vào function như mô tả trong quy trình sau.

> **Lưu ý**
>
> Bạn không cần permission `kinesis:ListStreams` để tạo và quản lý event source mapping cho Kinesis. Tuy nhiên, nếu bạn tạo event source mapping trong console mà không có permission này, bạn sẽ không thể chọn Kinesis stream từ danh sách thả xuống và console hiển thị lỗi. Để tạo event source mapping, bạn sẽ phải tự nhập Amazon Resource Name (ARN) của stream.
>
> Lambda gọi các API `kinesis:GetRecords` và `kinesis:GetShardIterator` khi retry các invocation thất bại.

**AWS Management Console**

**Để thêm Kinesis permission vào Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn.
2. Trong tab **Configuration**, chọn **Permissions**.
3. Trong khung **Execution role**, bên dưới **Role name**, chọn link tới execution role của function. Link này mở trang của role đó trong IAM console.
4. Trong khung **Permissions policies**, chọn **Add permissions**, rồi chọn **Attach policies**.
5. Trong field tìm kiếm, nhập **AWSLambdaKinesisExecutionRole**.
6. Chọn checkbox bên cạnh policy và chọn **Add permission**.

**AWS CLI**

**Để thêm Kinesis permission vào Event Function**

- Chạy lệnh CLI sau để thêm policy `AWSLambdaKinesisExecutionRole` vào execution role của function:

```
aws iam attach-role-policy \
--role-name MyFunctionRole \
--policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaKinesisExecutionRole
```

**AWS SAM**

**Để thêm Kinesis permission vào Event Function**

- Trong định nghĩa function, thêm property `Policies` như trong ví dụ sau:

```YAML
Resources:
  MyFunction:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: ./my-function/
      Handler: index.handler
      Runtime: nodejs24.x
      Policies:
        - AWSLambdaKinesisExecutionRole
```

Sau khi cấu hình các permission cần thiết, tạo event source mapping.

**AWS Management Console**

**Để tạo Kinesis event source mapping**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn.
2. Trong khung **Function overview**, chọn **Add trigger**.
3. Trong **Trigger configuration**, với source, chọn **Kinesis**.
4. Chọn Kinesis stream bạn muốn tạo event source mapping và, tùy chọn, một consumer của stream.
5. (Tùy chọn) sửa **Batch size**, **Starting position** và **Batch window** cho event source mapping.
6. Chọn **Add**.

Khi tạo event source mapping từ console, IAM role của bạn phải có các permission [kinesis:ListStreams](https://docs.aws.amazon.com/lambda/latest/api/API_ListStreams.html) và [kinesis:ListStreamConsumers](https://docs.aws.amazon.com/lambda/latest/api/API_ListStreamConsumers.html).

**AWS CLI**

**Để tạo Kinesis event source mapping**

- Chạy lệnh CLI sau để tạo một Kinesis event source mapping. Chọn batch size và vị trí bắt đầu theo use case của bạn.

```
aws lambda create-event-source-mapping \
--function-name MyFunction \
--event-source-arn arn:aws:kinesis:us-east-2:123456789012:stream/lambda-stream \
--starting-position LATEST \
--batch-size 100
```

Để chỉ định batching window, thêm tùy chọn `--maximum-batching-window-in-seconds`. Để biết thêm thông tin về cách dùng tham số này và các tham số khác, xem [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) trong *AWS CLI Command Reference*.

**AWS SAM**

**Để tạo Kinesis event source mapping**

- Trong định nghĩa function, thêm property `KinesisEvent` như trong ví dụ sau:

```YAML
Resources:
  MyFunction:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: ./my-function/
      Handler: index.handler
      Runtime: nodejs24.x
      Policies:
        - AWSLambdaKinesisExecutionRole
      Events:
        KinesisEvent:
          Type: Kinesis
          Properties:
            Stream: !GetAtt MyKinesisStream.Arn
            StartingPosition: LATEST
            BatchSize: 100

  MyKinesisStream:
    Type: AWS::Kinesis::Stream
    Properties:
      ShardCount: 1
```

Để tìm hiểu thêm về cách tạo event source mapping cho Kinesis Data Streams trong AWS SAM, xem [Kinesis](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-property-function-kinesis.html) trong *AWS Serverless Application Model Developer Guide*.

**💡 Giải thích thêm**

Có hai bước, và mỗi bước làm được bằng console, CLI hoặc SAM:

1. Cho execution role của function quyền đọc stream (policy `AWSLambdaKinesisExecutionRole`).
2. Tạo event source mapping nối stream với function.

Các link của những permission `kinesis:*` ở trên được giữ nguyên theo bản gốc, và chúng trỏ vào **Lambda** API Reference. Đây là các action của Kinesis, nên nếu link không mở được, hãy tìm chúng trong Kinesis API Reference.

## 2. Polling và vị trí bắt đầu của stream

**📘 Theo docs AWS**

Lưu ý rằng việc poll stream trong lúc tạo và cập nhật event source mapping có tính eventually consistent.

- Khi tạo event source mapping, có thể mất vài phút để bắt đầu poll event từ stream.
- Khi cập nhật event source mapping, có thể mất vài phút để dừng và khởi động lại việc poll event từ stream.

Hành vi này nghĩa là nếu bạn chỉ định `LATEST` làm vị trí bắt đầu của stream, event source mapping có thể bỏ lỡ event trong lúc tạo hoặc cập nhật. Để đảm bảo không bỏ lỡ event nào, chỉ định vị trí bắt đầu của stream là `TRIM_HORIZON` hoặc `AT_TIMESTAMP`.

## 3. Tạo cross-account event source mapping

**📘 Theo docs AWS**

Amazon Kinesis Data Streams hỗ trợ [resource-based policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_identity-vs-resource.html). Nhờ vậy, bạn có thể xử lý dữ liệu được đưa vào một stream ở một AWS account bằng Lambda Event Function ở một account khác.

Để tạo event source mapping cho Lambda Event Function dùng Kinesis stream ở một AWS account khác, bạn phải cấu hình stream bằng một resource-based policy để cho Lambda Event Function permission đọc item. Để biết cách cấu hình stream cho phép truy cập cross-account, xem [Sharing access with cross-account AWS Lambda functions](https://docs.aws.amazon.com/streams/latest/dev/resource-based-policy-examples.html#Resource-based-policy-examples-lambda) trong *Amazon Kinesis Streams Developer guide*.

Khi đã cấu hình stream với một resource-based policy cho Lambda Event Function các permission cần thiết, tạo event source mapping bằng bất kỳ cách nào mô tả ở phần trước.

Nếu bạn chọn tạo event source mapping bằng Lambda console, dán ARN của stream trực tiếp vào ô nhập. Nếu muốn chỉ định một consumer cho stream, việc dán ARN của consumer sẽ tự động điền field stream.
