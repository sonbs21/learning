# Configuring Lambda permissions for Amazon MSK event source mappings

> Nguồn: **AWS Lambda Developer Guide — Configuring Lambda permissions for Amazon MSK event source mappings**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-msk-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Permission bắt buộc](#1-permission-bắt-buộc)
   - [1.1. CloudWatch Logs permission](#11-cloudwatch-logs-permission)
   - [1.2. MSK cluster permission](#12-msk-cluster-permission)
   - [1.3. VPC permission](#13-vpc-permission)
2. [Permission tùy chọn](#2-permission-tùy-chọn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để truy cập Amazon MSK cluster, Event Function và event source mapping của bạn cần permission thực hiện nhiều Amazon MSK API action. Thêm các permission này vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function. Nếu người dùng của bạn cần truy cập, thêm các permission cần thiết vào identity policy của user hoặc role đó.

Managed policy [AWSLambdaMSKExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaMSKExecutionRole.html) chứa các permission tối thiểu cần cho Amazon MSK Lambda event source mapping. Để đơn giản hóa việc cấp permission, bạn có thể:

- Gắn managed policy [AWSLambdaMSKExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaMSKExecutionRole.html) vào execution role.
- Để Lambda console tạo permission cho bạn. Khi bạn [tạo Amazon MSK event source mapping trong console](03-11-01-01-03-02-msk-esm-create.md), Lambda đánh giá execution role của bạn và cảnh báo nếu thiếu permission. Chọn **Generate permissions** để tự động cập nhật execution role. Cách này không hoạt động nếu bạn tự tạo hoặc sửa thủ công các policy của execution role, hoặc nếu các policy được gắn với nhiều role. Lưu ý rằng execution role vẫn có thể cần thêm permission khi dùng các tính năng nâng cao như [On-Failure Destination](03-11-01-11-kafka-on-failure.md) hoặc [AWS Glue Schema Registry](03-11-01-08-services-consume-kafka-events.md).

## 1. Permission bắt buộc

**📘 Theo docs AWS**

Execution role của Lambda Event Function phải có các permission bắt buộc sau cho Amazon MSK event source mapping. Các permission này có trong managed policy [AWSLambdaMSKExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaMSKExecutionRole.html).

### 1.1. CloudWatch Logs permission

**📘 Theo docs AWS**

Các permission sau cho phép Lambda tạo và lưu log trong Amazon CloudWatch Logs.

- [logs:CreateLogGroup](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogGroup.html)
- [logs:CreateLogStream](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogStream.html)
- [logs:PutLogEvents](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_PutLogEvents.html)

### 1.2. MSK cluster permission

**📘 Theo docs AWS**

Các permission sau cho phép Lambda thay mặt bạn truy cập Amazon MSK cluster:

- [kafka:DescribeCluster](https://docs.aws.amazon.com/msk/1.0/apireference/clusters-clusterarn.html)
- [kafka:DescribeClusterV2](https://docs.aws.amazon.com/MSK/2.0/APIReference/v2-clusters-clusterarn.html)
- [kafka:GetBootstrapBrokers](https://docs.aws.amazon.com/msk/1.0/apireference/clusters-clusterarn-bootstrap-brokers.html)

Chúng tôi khuyến nghị dùng [kafka:DescribeClusterV2](https://docs.aws.amazon.com/MSK/2.0/APIReference/v2-clusters-clusterarn.html) thay cho [kafka:DescribeCluster](https://docs.aws.amazon.com/msk/1.0/apireference/clusters-clusterarn.html). Permission v2 hoạt động với cả Amazon MSK cluster dạng provisioned lẫn serverless. Bạn chỉ cần một trong hai permission này trong policy.

### 1.3. VPC permission

**📘 Theo docs AWS**

Các permission sau cho phép Lambda tạo và quản lý network interface khi kết nối tới Amazon MSK cluster:

- [ec2:CreateNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateNetworkInterface.html)
- [ec2:DescribeNetworkInterfaces](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeNetworkInterfaces.html)
- [ec2:DescribeVpcs](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeVpcs.html)
- [ec2:DeleteNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DeleteNetworkInterface.html)
- [ec2:DescribeSubnets](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSubnets.html)
- [ec2:DescribeSecurityGroups](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSecurityGroups.html)

## 2. Permission tùy chọn

**📘 Theo docs AWS**

Lambda Event Function của bạn cũng có thể cần permission để:

- Truy cập Amazon MSK cluster ở account khác. Với cross-account event source mapping, bạn cần [kafka:DescribeVpcConnection](https://docs.aws.amazon.com/msk/1.0/apireference/vpc-connection-arn.html) trong execution role. IAM principal tạo cross-account event source mapping cần [kafka:ListVpcConnections](https://docs.aws.amazon.com/msk/1.0/apireference/vpc-connections.html).
- Truy cập SCRAM secret, nếu bạn dùng [SASL/SCRAM authentication](03-11-01-01-03-01-msk-cluster-auth.md). Nhờ đó function có thể dùng username và password để kết nối tới Kafka.
- Mô tả (describe) Secrets Manager secret, nếu bạn dùng SASL/SCRAM hoặc [mTLS authentication](03-11-01-01-03-01-msk-cluster-auth.md). Với permission này, function có thể lấy credential hoặc certificate cần cho kết nối an toàn.
- Truy cập AWS KMS customer managed key, nếu AWS Secrets Manager secret của bạn được mã hóa bằng một AWS KMS customer managed key.
- Truy cập các secret của schema registry, nếu bạn dùng schema registry có authentication:
  - Với AWS Glue Schema Registry: Function cần permission `glue:GetRegistry` và `glue:GetSchemaVersion`. Các permission này cho phép function tra cứu và dùng các quy tắc định dạng message lưu trong AWS Glue.
  - Với [Confluent Schema Registry](https://docs.confluent.io/platform/current/schema-registry/security/index.html) dùng `BASIC_AUTH` hoặc `CLIENT_CERTIFICATE_TLS_AUTH`: Function cần permission `secretsmanager:GetSecretValue` cho secret chứa authentication credential. Nhờ đó function lấy được username/password hoặc certificate cần để truy cập Confluent Schema Registry.
  - Với private CA certificate: Function cần permission secretsmanager:GetSecretValue cho secret chứa certificate. Với permission này, function có thể xác minh danh tính của các schema registry dùng certificate tùy chỉnh.
- Truy cập consumer group của Kafka cluster và poll message từ topic, nếu bạn dùng IAM authentication cho event source mapping.

Những mục trên tương ứng với các permission cần có sau:

- [kafka:ListScramSecrets](https://docs.aws.amazon.com/msk/1.0/apireference/clusters-clusterarn-scram-secrets.html) - Cho phép liệt kê SCRAM secret dùng cho Kafka authentication
- [secretsmanager:GetSecretValue](https://docs.aws.amazon.com/secretsmanager/latest/apireference/API_GetSecretValue.html) - Cho phép lấy secret từ Secrets Manager
- [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html) - Cho phép giải mã dữ liệu đã mã hóa bằng AWS KMS
- [glue:GetRegistry](https://docs.aws.amazon.com/glue/latest/webapi/API_GetRegistry.html) - Cho phép truy cập AWS Glue Schema Registry
- [glue:GetSchemaVersion](https://docs.aws.amazon.com/glue/latest/webapi/API_GetSchemaVersion.html) - Cho phép lấy các schema version cụ thể từ AWS Glue Schema Registry
- [kafka-cluster:Connect](https://docs.aws.amazon.com/service-authorization/latest/reference/list_apachekafkaapisforamazonmskclusters.html) - Cấp permission kết nối và xác thực với cluster
- [kafka-cluster:AlterGroup](https://docs.aws.amazon.com/service-authorization/latest/reference/list_apachekafkaapisforamazonmskclusters.html) - Cấp permission tham gia các group trên cluster, tương đương READ GROUP ACL của Apache Kafka
- [kafka-cluster:DescribeGroup](https://docs.aws.amazon.com/service-authorization/latest/reference/list_apachekafkaapisforamazonmskclusters.html) - Cấp permission mô tả các group trên cluster, tương đương DESCRIBE GROUP ACL của Apache Kafka
- [kafka-cluster:DescribeTopic](https://docs.aws.amazon.com/service-authorization/latest/reference/list_apachekafkaapisforamazonmskclusters.html) - Cấp permission mô tả các topic trên cluster, tương đương DESCRIBE TOPIC ACL của Apache Kafka
- [kafka-cluster:ReadData](https://docs.aws.amazon.com/service-authorization/latest/reference/list_apachekafkaapisforamazonmskclusters.html) - Cấp permission đọc dữ liệu từ các topic trên cluster, tương đương READ TOPIC ACL của Apache Kafka

Ngoài ra, nếu bạn muốn gửi record của các invocation thất bại tới một on-failure destination, bạn cần các permission sau tùy loại destination:

- Với Amazon SQS destination: [sqs:SendMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_SendMessage.html) - Cho phép gửi message tới một Amazon SQS queue
- Với Amazon SNS destination: [sns:Publish](https://docs.aws.amazon.com/sns/latest/api/API_Publish.html) - Cho phép publish message tới một Amazon SNS topic
- Với Amazon S3 bucket destination: [s3:PutObject](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutObject.html) và [s3:ListBucket](https://docs.aws.amazon.com/AmazonS3/latest/API/API_ListBucket.html) - Cho phép ghi và liệt kê object trong một Amazon S3 bucket

Để xử lý sự cố lỗi authentication và authorization, xem [Troubleshooting Kafka event source mapping errors](03-11-01-14-with-kafka-troubleshoot.md).

**💡 Giải thích thêm**

Hai tiền tố permission dễ nhầm trên trang này:

| Tiền tố | Dùng để |
| --- | --- |
| `kafka:` | Gọi Amazon MSK API: mô tả cluster, lấy địa chỉ broker |
| `kafka-cluster:` | Làm việc bên trong cluster khi dùng IAM authentication: kết nối, vào group, đọc topic; tương đương ACL của Kafka |

Phần "Permission bắt buộc" không có `kafka-cluster:` nào, nên nếu dùng IAM authentication thì bạn phải thêm nhóm này, ngoài managed policy.
