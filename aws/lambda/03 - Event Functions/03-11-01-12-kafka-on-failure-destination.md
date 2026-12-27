# Using a Kafka topic as an on-failure destination

> Nguồn: **AWS Lambda Developer Guide — Using a Kafka topic as an on-failure destination**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-on-failure-destination.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách Kafka on-failure destination hoạt động](#1-cách-kafka-on-failure-destination-hoạt-động)
2. [Authentication cho Kafka destination](#2-authentication-cho-kafka-destination)
3. [Cấu hình Kafka on-failure destination](#3-cấu-hình-kafka-on-failure-destination)
   - [3.1. Cấu hình Kafka destination (console)](#31-cấu-hình-kafka-destination-console)
   - [3.2. Cấu hình Kafka destination (AWS CLI)](#32-cấu-hình-kafka-destination-aws-cli)
4. [Định dạng record cho Kafka destination](#4-định-dạng-record-cho-kafka-destination)
   - [4.1. Metadata về lỗi](#41-metadata-về-lỗi)
   - [4.2. Hành vi của partition key](#42-hành-vi-của-partition-key)
5. [Yêu cầu và giới hạn](#5-yêu-cầu-và-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình một Kafka topic làm on-failure destination cho Kafka event source mapping. Khi Lambda không xử lý được record sau khi dùng hết số lần retry, hoặc khi record vượt quá tuổi tối đa, Lambda gửi các record thất bại tới Kafka topic đã chỉ định để xử lý sau. Khi bạn cấu hình cả [retry vô hạn](03-11-01-10-kafka-retry-configurations.md) và một on-failure destination, Lambda tự động áp dụng tối đa 10 lần retry.

## 1. Cách Kafka on-failure destination hoạt động

**📘 Theo docs AWS**

Khi bạn cấu hình một Kafka topic làm on-failure destination, Lambda đóng vai trò Kafka producer và ghi các record thất bại vào topic đích. Việc này tạo ra mẫu dead letter topic (DLT) trong hạ tầng Kafka của bạn.

- **Yêu cầu cùng cluster** – Topic đích phải nằm trong cùng Kafka cluster với các topic nguồn.
- **Nội dung record thật** – Kafka destination nhận các record thất bại thật cùng với metadata về lỗi.
- **Chống đệ quy** – Lambda ngăn vòng lặp vô hạn bằng cách chặn các cấu hình có topic nguồn và topic đích giống nhau.

## 2. Authentication cho Kafka destination

**📘 Theo docs AWS**

Kafka on-failure destination không có cài đặt authentication riêng. Topic đích nằm trong cùng cluster với các topic nguồn, nên Lambda ghi các record thất bại bằng authentication bạn đã cấu hình trong tham số `SourceAccessConfigurations` của event source mapping.

Điều này áp dụng cho mọi phương thức xác thực mà Lambda hỗ trợ cho Kafka, gồm OAuth 2.0 (`OAUTHBEARER_AUTH`), IAM (`IAM_AUTH`) và IAM với SASL/OAUTHBEARER (`IAM_OAUTHBEARER_AUTH`). Nếu bạn xác thực bằng OAuth 2.0, Lambda dùng cùng identity provider và cùng secret để lấy token cho việc ghi vào topic đích. Chỉ cần cấu hình authentication một lần, trong source access configuration. Để biết thêm thông tin, xem [Configuring cluster authentication methods in Lambda](03-11-01-02-03-01-kafka-cluster-auth.md) cho self-managed Kafka và [Configuring Amazon MSK cluster authentication methods in Lambda](03-11-01-01-03-01-msk-cluster-auth.md) cho Amazon MSK.

Đảm bảo danh tính bạn dùng để xác thực có thể ghi vào topic đích, chứ không chỉ đọc từ các topic nguồn. Với IAM authentication, đó là `kafka-cluster:WriteData` trên topic đích. Với các phương thức khác, đó là quyền ghi tương đương trong các quy tắc phân quyền của cluster.

## 3. Cấu hình Kafka on-failure destination

**📘 Theo docs AWS**

Bạn có thể cấu hình một Kafka topic làm on-failure destination khi tạo hoặc cập nhật một Kafka event source mapping.

### 3.1. Cấu hình Kafka destination (console)

**📘 Theo docs AWS**

**Để cấu hình một Kafka topic làm on-failure destination (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function của bạn.
3. Làm một trong hai cách sau:
   - Để thêm Kafka trigger mới, trong **Function overview**, chọn **Add trigger**.
   - Để sửa một Kafka trigger đã có, chọn trigger rồi chọn **Edit**.
4. Trong **Additional settings**, với **On-failure destination**, chọn **Kafka topic**.
5. Với **Topic name**, nhập tên Kafka topic bạn muốn gửi record thất bại tới.
6. Chọn **Add** hoặc **Save**.

### 3.2. Cấu hình Kafka destination (AWS CLI)

**📘 Theo docs AWS**

Dùng tiền tố `kafka://` để chỉ định một Kafka topic làm on-failure destination.

**Tạo event source mapping với Kafka destination**

Ví dụ sau tạo một Amazon MSK event source mapping với một Kafka topic làm on-failure destination:

```
aws lambda create-event-source-mapping \
  --function-name my-kafka-function \
  --topics AWSKafkaTopic \
  --event-source-arn arn:aws:kafka:us-east-1:123456789012:cluster/my-cluster/abc123 \
  --starting-position LATEST \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=3 \
  --destination-config '{"OnFailure":{"Destination":"kafka://failed-records-topic"}}'
```

Với self-managed Kafka, dùng cùng cú pháp:

```
aws lambda create-event-source-mapping \
  --function-name my-kafka-function \
  --topics AWSKafkaTopic \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["abc.xyz.com:9092"]}}' \
  --starting-position LATEST \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=3 \
  --destination-config '{"OnFailure":{"Destination":"kafka://failed-records-topic"}}'
```

**Cập nhật Kafka destination**

Dùng lệnh `update-event-source-mapping` để thêm hoặc sửa một Kafka destination:

```
aws lambda update-event-source-mapping \
  --uuid 12345678-1234-1234-1234-123456789012 \
  --destination-config '{"OnFailure":{"Destination":"kafka://failed-records-topic"}}'
```

## 4. Định dạng record cho Kafka destination

**📘 Theo docs AWS**

Khi Lambda gửi record thất bại tới một Kafka topic, mỗi message chứa cả metadata về lỗi và nội dung record thật.

### 4.1. Metadata về lỗi

**📘 Theo docs AWS**

Metadata gồm thông tin về lý do record thất bại và chi tiết về batch gốc:

```json
{
  "requestContext": {
    "requestId": "e4b46cbf-b738-xmpl-8880-a18cdf61200e",
    "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function:$LATEST",
    "condition": "RetriesExhausted",
    "approximateInvokeCount": 3
  },
  "responseContext": {
    "statusCode": 200,
    "executedVersion": "$LATEST",
    "functionError": "Unhandled"
  },
  "version": "1.0",
  "timestamp": "2019-11-14T18:16:05.568Z",
  "KafkaBatchInfo": {
    "batchSize": 1,
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-cluster/abc123",
    "bootstrapServers": "b-1.mycluster.abc123.kafka.us-east-1.amazonaws.com:9098",
    "payloadSize": 1162,
    "recordInfo": {
      "offset": "49601189658422359378836298521827638475320189012309704722",
      "timestamp": "2019-11-14T18:16:04.835Z"
    }
  },
  "payload": {
    "bootstrapServers": "b-1.mycluster.abc123.kafka.us-east-1.amazonaws.com:9098",
    "eventSource": "aws:kafka",
    "eventSourceArn": "arn:aws:kafka:us-east-1:123456789012:cluster/my-cluster/abc123",
    "records": {
      "my-topic-0": [
        {
          "headers": [],
          "key": "dGVzdC1rZXk=",
          "offset": 100,
          "partition": 0,
          "timestamp": 1749116692330,
          "timestampType": "CREATE_TIME",
          "topic": "my-topic",
          "value": "dGVzdC12YWx1ZQ=="
        }
      ]
    }
  }
}
```

### 4.2. Hành vi của partition key

**📘 Theo docs AWS**

Lambda dùng cùng partition key từ record gốc khi ghi vào topic đích. Nếu record gốc không có key, Lambda dùng cách phân partition round-robin mặc định của Kafka trên mọi partition có trong topic đích.

## 5. Yêu cầu và giới hạn

**📘 Theo docs AWS**

- **Bắt buộc provisioned mode** – Kafka on-failure destination chỉ có cho các event source mapping đã bật provisioned mode.
- **Chỉ trong cùng cluster** – Topic đích phải nằm trong cùng Kafka cluster với các topic nguồn.
- **Không đệ quy** – Tên topic đích không được trùng với bất kỳ topic nguồn nào.
- **Permission trên topic** – Event source mapping phải có permission ghi vào topic đích. Ví dụ:

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ClusterPermissions",
            "Effect": "Allow",
            "Action": [
                "kafka-cluster:Connect",
                "kafka-cluster:DescribeCluster",
                "kafka-cluster:DescribeTopic",
                "kafka-cluster:WriteData",
                "kafka-cluster:ReadData"
            ],
            "Resource": [
                "arn:aws:kafka:*:*:cluster/*"
            ]
        },
        {
            "Sid": "TopicPermissions",
            "Effect": "Allow",
            "Action": [
                "kafka-cluster:DescribeTopic",
                "kafka-cluster:WriteData",
                "kafka-cluster:ReadData"
            ],
            "Resource": [
                "arn:aws:kafka:*:*:topic/*/*"
            ]
        },
        {
            "Effect": "Allow",
            "Action": [
                "kafka:DescribeCluster",
                "kafka:GetBootstrapBrokers",
                "kafka:Produce"
            ],
            "Resource": "arn:aws:kafka:*:*:cluster/*"
        },
        {
            "Effect": "Allow",
            "Action": [
                "ec2:CreateNetworkInterface",
                "ec2:DescribeNetworkInterfaces",
                "ec2:DeleteNetworkInterface",
                "ec2:DescribeSubnets",
                "ec2:DescribeSecurityGroups"
            ],
            "Resource": "*"
        }
    ]
}
```

**💡 Giải thích thêm**

So với các destination ở trang [Capturing discarded batches](03-11-01-11-kafka-on-failure.md), Kafka topic có hai ràng buộc riêng: phải bật provisioned mode và phải cùng cluster với topic nguồn. Đổi lại, bạn không phải cấu hình authentication lần nữa.

Policy ví dụ dùng `*` cho Region, account, cluster và topic. Khi dùng thật, hãy thu hẹp lại theo cluster và topic của bạn.
