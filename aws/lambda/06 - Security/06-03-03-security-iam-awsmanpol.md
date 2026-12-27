# AWS managed policies for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — AWS managed policies for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-iam-awsmanpol.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS managed policy: AWSLambda_FullAccess](#1-aws-managed-policy-awslambda_fullaccess)
2. [AWS managed policy: AWSLambda_ReadOnlyAccess](#2-aws-managed-policy-awslambda_readonlyaccess)
3. [AWS managed policy: AWSLambdaBasicExecutionRole](#3-aws-managed-policy-awslambdabasicexecutionrole)
4. [AWS managed policy: AWSLambdaBasicDurableExecutionRolePolicy](#4-aws-managed-policy-awslambdabasicdurableexecutionrolepolicy)
5. [AWS managed policy: AWSLambdaDynamoDBExecutionRole](#5-aws-managed-policy-awslambdadynamodbexecutionrole)
6. [AWS managed policy: AWSLambdaENIManagementAccess](#6-aws-managed-policy-awslambdaenimanagementaccess)
7. [AWS managed policy: AWSLambdaInvocation-DynamoDB](#7-aws-managed-policy-awslambdainvocation-dynamodb)
8. [AWS managed policy: AWSLambdaKinesisExecutionRole](#8-aws-managed-policy-awslambdakinesisexecutionrole)
9. [AWS managed policy: AWSLambdaMSKExecutionRole](#9-aws-managed-policy-awslambdamskexecutionrole)
10. [AWS managed policy: AWSLambdaRole](#10-aws-managed-policy-awslambdarole)
11. [AWS managed policy: AWSLambdaSQSQueueExecutionRole](#11-aws-managed-policy-awslambdasqsqueueexecutionrole)
12. [AWS managed policy: AWSLambdaVPCAccessExecutionRole](#12-aws-managed-policy-awslambdavpcaccessexecutionrole)
13. [AWS managed policy: AWSLambdaManagedEC2ResourceOperator](#13-aws-managed-policy-awslambdamanagedec2resourceoperator)
14. [AWS managed policy: AWSLambdaServiceRolePolicy](#14-aws-managed-policy-awslambdaservicerolepolicy)
15. [AWS managed policy: AWSLambdaNetworkConnectorOperatorPolicy](#15-aws-managed-policy-awslambdanetworkconnectoroperatorpolicy)
   - [15.1. Chi tiết quyền](#151-chi-tiết-quyền)
16. [AWS managed policy: AWSLambdaInvokeWebFunctionEndpointAccess](#16-aws-managed-policy-awslambdainvokewebfunctionendpointaccess)
17. [Các cập nhật của Lambda với AWS managed policy](#17-các-cập-nhật-của-lambda-với-aws-managed-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một AWS managed policy là một policy độc lập do AWS tạo và quản trị. AWS managed policy được thiết kế để cung cấp quyền cho nhiều use case phổ biến, để bạn có thể bắt đầu gán quyền cho user, group và role.

Hãy nhớ rằng AWS managed policy có thể không cấp quyền tối thiểu cho use case cụ thể của bạn vì chúng dành cho mọi khách hàng AWS. Chúng tôi khuyến nghị bạn giảm quyền thêm nữa bằng cách định nghĩa các [customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies) riêng cho use case của mình.

Bạn không thể thay đổi các quyền được định nghĩa trong AWS managed policy. Nếu AWS cập nhật các quyền được định nghĩa trong một AWS managed policy, bản cập nhật ảnh hưởng tới mọi principal identity (user, group và role) mà policy được gắn vào. AWS thường cập nhật một AWS managed policy khi một dịch vụ AWS mới ra mắt hoặc khi có các thao tác API mới cho dịch vụ có sẵn.

Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) trong *IAM User Guide*.

**💡 Giải thích thêm**

Trang gốc nói policy nào cũng "có thể gắn vào user, group và role". Trên thực tế chúng chia theo mục đích:

| Bạn cần | Policy | Gắn vào |
| --- | --- | --- |
| Quản trị Lambda | `AWSLambda_FullAccess` | Người dùng |
| Chỉ xem | `AWSLambda_ReadOnlyAccess` | Người dùng |
| Function chỉ ghi log | `AWSLambdaBasicExecutionRole` | Execution role |
| Đọc SQS | `AWSLambdaSQSQueueExecutionRole` | Execution role |
| Đọc DynamoDB stream | `AWSLambdaDynamoDBExecutionRole` | Execution role |
| Đọc Kinesis | `AWSLambdaKinesisExecutionRole` | Execution role |
| Đọc Amazon MSK | `AWSLambdaMSKExecutionRole` | Execution role |
| Function nằm trong VPC | `AWSLambdaVPCAccessExecutionRole` | Execution role |
| Durable function | `AWSLambdaBasicDurableExecutionRolePolicy` | Execution role |
| Gọi function khác | `AWSLambdaRole` | Bên gọi |

## 1. AWS managed policy: AWSLambda_FullAccess

**📘 Theo docs AWS**

Policy này cấp toàn quyền truy cập các action của Lambda. Nó cũng cấp quyền tới các dịch vụ AWS khác được dùng để phát triển và duy trì tài nguyên Lambda.

Bạn có thể gắn policy `AWSLambda_FullAccess` vào user, group và role.

**Chi tiết quyền**

Policy này gồm các quyền sau:

- `lambda` – Cho phép principal toàn quyền truy cập Lambda.
- `cloudformation` – Cho phép principal mô tả các AWS CloudFormation stack và liệt kê tài nguyên trong các stack đó.
- `cloudwatch` – Cho phép principal liệt kê các Amazon CloudWatch metric và lấy dữ liệu metric.
- `ec2` – Cho phép principal mô tả security group, subnet và VPC.
- `iam` – Cho phép principal lấy policy, phiên bản policy, role, role policy, các role policy được gắn, và danh sách role. Policy này cũng cho phép principal truyền role cho Lambda. Quyền `PassRole` được dùng khi bạn gán một execution role cho một function. Quyền `CreateServiceLinkedRole` được dùng khi tạo một service-linked role.
- `kms` – Cho phép principal liệt kê alias và mô tả key cho mã hóa volume.
- `logs` – Cho phép principal mô tả log stream, lấy log event, lọc log event, và bắt đầu cùng dừng các phiên Live Tail.
- `states` – Cho phép principal mô tả và liệt kê các AWS Step Functions state machine.
- `tag` – Cho phép principal lấy tài nguyên dựa trên tag của chúng.
- `xray` – Cho phép principal lấy tóm tắt AWS X-Ray trace và lấy danh sách trace được chỉ định theo ID.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambda_FullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_FullAccess.html) trong *AWS Managed Policy Reference Guide*.

## 2. AWS managed policy: AWSLambda_ReadOnlyAccess

**📘 Theo docs AWS**

Policy này cấp quyền chỉ đọc tới tài nguyên Lambda và tới các dịch vụ AWS khác được dùng để phát triển và duy trì tài nguyên Lambda.

Bạn có thể gắn policy `AWSLambda_ReadOnlyAccess` vào user, group và role.

**Chi tiết quyền**

Policy này gồm các quyền sau:

- `lambda` – Cho phép principal lấy và liệt kê mọi tài nguyên.
- `cloudformation` – Cho phép principal mô tả và liệt kê các AWS CloudFormation stack và liệt kê tài nguyên trong các stack đó.
- `cloudwatch` – Cho phép principal liệt kê các Amazon CloudWatch metric và lấy dữ liệu metric.
- `ec2` – Cho phép principal mô tả security group, subnet và VPC.
- `iam` – Cho phép principal lấy policy, phiên bản policy, role, role policy, các role policy được gắn, và danh sách role.
- `kms` – Cho phép principal liệt kê alias.
- `logs` – Cho phép principal mô tả log stream, lấy log event, lọc log event, và bắt đầu cùng dừng các phiên Live Tail.
- `states` – Cho phép principal mô tả và liệt kê các AWS Step Functions state machine.
- `tag` – Cho phép principal lấy tài nguyên dựa trên tag của chúng.
- `xray` – Cho phép principal lấy tóm tắt AWS X-Ray trace và lấy danh sách trace được chỉ định theo ID.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambda_ReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_ReadOnlyAccess.html) trong *AWS Managed Policy Reference Guide*.

## 3. AWS managed policy: AWSLambdaBasicExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền upload log lên CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaBasicExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaBasicExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaBasicExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

## 4. AWS managed policy: AWSLambdaBasicDurableExecutionRolePolicy

**📘 Theo docs AWS**

Policy này cung cấp quyền ghi vào CloudWatch Logs và quyền đọc/ghi tới các durable execution API mà Lambda durable function dùng. Policy này cung cấp các quyền thiết yếu cần cho Lambda durable function, loại function dùng durable execution API để lưu tiến độ và duy trì state qua các lần invoke function.

Bạn có thể gắn policy `AWSLambdaBasicDurableExecutionRolePolicy` vào user, group và role.

**Chi tiết quyền**

Policy này gồm các quyền sau:

- `logs` – Cho phép principal tạo log group và log stream, và ghi log event vào CloudWatch Logs.
- `lambda` – Cho phép principal checkpoint state của durable execution và lấy state của durable execution cho Lambda durable function.

Để xem thêm chi tiết về policy, gồm phiên bản mới nhất của tài liệu JSON policy, xem [AWSLambdaBasicDurableExecutionRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaBasicDurableExecutionRolePolicy.html) trong *AWS Managed Policy Reference Guide*.

## 5. AWS managed policy: AWSLambdaDynamoDBExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền đọc record từ một Amazon DynamoDB stream và ghi vào CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaDynamoDBExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaDynamoDBExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaDynamoDBExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

**💡 Giải thích thêm**

Policy này chỉ cho đọc **stream**, không cho đọc hay ghi **table**. Nếu function còn gọi `GetItem` hoặc `PutItem`, bạn phải cấp thêm các quyền đó.

## 6. AWS managed policy: AWSLambdaENIManagementAccess

**📘 Theo docs AWS**

Policy này cấp quyền tạo, mô tả và xóa các elastic network interface được một Lambda function có bật VPC sử dụng.

Bạn có thể gắn policy `AWSLambdaENIManagementAccess` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaENIManagementAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaENIManagementAccess.html) trong *AWS Managed Policy Reference Guide*.

## 7. AWS managed policy: AWSLambdaInvocation-DynamoDB

**📘 Theo docs AWS**

Policy này cấp quyền đọc Amazon DynamoDB Streams.

Bạn có thể gắn policy `AWSLambdaInvocation-DynamoDB` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaInvocation-DynamoDB](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaInvocation-DynamoDB.html) trong *AWS Managed Policy Reference Guide*.

## 8. AWS managed policy: AWSLambdaKinesisExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền đọc event từ một Amazon Kinesis data stream và ghi vào CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaKinesisExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaKinesisExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaKinesisExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

## 9. AWS managed policy: AWSLambdaMSKExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền đọc và truy cập record từ một Amazon Managed Streaming for Apache Kafka cluster, quản lý elastic network interface, và ghi vào CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaMSKExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaMSKExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaMSKExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

## 10. AWS managed policy: AWSLambdaRole

**📘 Theo docs AWS**

Policy này cấp quyền invoke Lambda function.

Bạn có thể gắn policy `AWSLambdaRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaRole.html) trong *AWS Managed Policy Reference Guide*.

**💡 Giải thích thêm**

Tên dễ gây nhầm: `AWSLambdaRole` không phải quyền cơ bản để function chạy, mà là quyền **gọi** function. Quyền cơ bản để function ghi log là `AWSLambdaBasicExecutionRole`.

## 11. AWS managed policy: AWSLambdaSQSQueueExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền đọc và xóa message từ một Amazon Simple Queue Service queue, và cấp quyền ghi vào CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaSQSQueueExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaSQSQueueExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaSQSQueueExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

## 12. AWS managed policy: AWSLambdaVPCAccessExecutionRole

**📘 Theo docs AWS**

Policy này cấp quyền quản lý elastic network interface trong một Amazon Virtual Private Cloud và ghi vào CloudWatch Logs.

Bạn có thể gắn policy `AWSLambdaVPCAccessExecutionRole` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html) trong *AWS Managed Policy Reference Guide*.

## 13. AWS managed policy: AWSLambdaManagedEC2ResourceOperator

**📘 Theo docs AWS**

Policy này cho phép quản lý tự động Amazon Elastic Compute Cloud instance và ghi log Amazon CloudWatch cho Lambda capacity provider. Nó cấp cho Lambda quyền thực hiện các thao tác vòng đời instance và ghi log thay mặt bạn.

Bạn có thể gắn policy `AWSLambdaManagedEC2ResourceOperator` vào user, group và role.

**Chi tiết quyền**

Policy này gồm các quyền sau:

- `ec2:RunInstances` – Cho phép Lambda khởi chạy Amazon EC2 instance mới với điều kiện ec2:ManagedResourceOperator bằng scaler.lambda.amazonaws.com và giới hạn việc dùng AMI chỉ ở các image do Amazon sở hữu.
- `ec2:DescribeInstances` và `ec2:DescribeInstanceStatus` – Cho phép Lambda giám sát trạng thái instance và lấy thông tin instance.
- `ec2:CreateTags` – Cho phép Lambda gắn tag cho tài nguyên Amazon EC2 vì mục đích quản lý và nhận diện.
- `ec2:DescribeAvailabilityZones` – Cho phép Lambda xem các zone có sẵn để quyết định nơi đặt instance.
- `ec2:DescribeCapacityReservations` – Cho phép Lambda kiểm tra capacity reservation để đặt instance tối ưu.
- `ec2:DescribeInstanceTypes` và `ec2:DescribeInstanceTypeOfferings` – Cho phép Lambda xem các instance type có sẵn và nơi cung cấp chúng.
- `ec2:DescribeSubnets` – Cho phép Lambda xem cấu hình subnet để lập kế hoạch mạng.
- `ec2:DescribeVpcEncryptionControls` – Cho phép Lambda xem các cài đặt VPC encryption control cho cấu hình instance.
- `ec2:DescribeSecurityGroups` – Cho phép Lambda lấy thông tin security group cho cấu hình network interface.
- `ec2:CreateNetworkInterface` – Cho phép Lambda tạo network interface và quản lý liên kết với subnet và security group.
- `ec2:AttachNetworkInterface` – Cho phép Lambda gắn network interface vào Amazon EC2 instance với điều kiện `ec2:ManagedResourceOperator` bằng [scaler.lambda.amazonaws.com](http://scaler.lambda.amazonaws.com/).
- `logs:CreateLogGroup` – Cho phép Lambda tạo CloudWatch Logs log group.
- `logs:CreateLogStream` và `logs:PutLogEvents` – Cho phép Lambda tạo log stream và ghi log event vào CloudWatch Logs.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaManagedEC2ResourceOperator](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaManagedEC2ResourceOperator.html) trong *AWS Managed Policy Reference Guide*.

## 14. AWS managed policy: AWSLambdaServiceRolePolicy

**📘 Theo docs AWS**

Policy này được gắn vào service-linked role tên AWSServiceRoleForLambda để cho phép Lambda 1) terminate các instance được quản lý như một phần của Lambda capacity provider và 2) xóa các Elastic Network Interface (ENI) được quản lý như một phần của Lambda network connector.

**Chi tiết quyền**

Policy này gồm các quyền sau:

- `ec2:TerminateInstances` – Cho phép Lambda terminate EC2 instance với điều kiện ec2:ManagedResourceOperator bằng scaler.lambda.amazonaws.com.
- `ec2:DescribeInstanceStatus` và `ec2:DescribeInstances` – Cho phép Lambda mô tả EC2 instance.
- `ec2:DescribeNetworkInterfaces`, `ec2:DescribeSubnets` và `ec2:DescribeSecurityGroups` – Cho phép Lambda mô tả network interface, subnet và security group.
- `ec2:DeleteNetworkInterface` – Cho phép Lambda xóa ENI với điều kiện ec2:ManagedResourceOperator bằng network-connectors.lambda.amazonaws.com.

Để biết thêm về policy này, xem [Using service-linked roles for Lambda](06-02-using-service-linked-roles.md).

## 15. AWS managed policy: AWSLambdaNetworkConnectorOperatorPolicy

**📘 Theo docs AWS**

Policy này cấp quyền tạo và quản trị các tài nguyên elastic network interface (ENI) do Lambda Network Connector quản lý.

Bạn có thể gắn policy `AWSLambdaNetworkConnectorOperatorPolicy` vào user, group và role.

### 15.1. Chi tiết quyền

Policy này gồm các quyền sau:

- `ec2:CreateNetworkInterface` – Cấp quyền tạo network interface trong bất kỳ subnet nào với các security group liên kết. Với tài nguyên network interface, chỉ cho phép các tag có key `aws:lambda:networkConnectorName` và `aws:lambda:networkConnectorId`.
- `ec2:CreateTags` – Cấp quyền gắn tag cho network interface lúc tạo. Quyền này chỉ áp dụng khi create action là `CreateNetworkInterface` và managed resource operator là `network-connectors.lambda.amazonaws.com`.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaNetworkConnectorOperatorPolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaNetworkConnectorOperatorPolicy.html) trong *AWS Managed Policy Reference Guide*.

## 16. AWS managed policy: AWSLambdaInvokeWebFunctionEndpointAccess

**📘 Theo docs AWS**

Policy này cấp quyền invoke các Lambda web function endpoint.

Bạn có thể gắn policy `AWSLambdaInvokeWebFunctionEndpointAccess` vào user, group và role.

Để biết thêm về policy này, gồm tài liệu JSON policy và các phiên bản policy, xem [AWSLambdaInvokeWebFunctionEndpointAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaInvokeWebFunctionEndpointAccess.html) trong *AWS Managed Policy Reference Guide*.

## 17. Các cập nhật của Lambda với AWS managed policy

**📘 Theo docs AWS**

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| [AWSLambdaInvokeWebFunctionEndpointAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaInvokeWebFunctionEndpointAccess.html) – Policy mới | Lambda thêm một managed policy mới để cấp quyền invoke các Lambda web function endpoint. | 01/10/2026 |
| [AWSLambdaNetworkConnectorOperatorPolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaNetworkConnectorOperatorPolicy.html) – Policy mới | Lambda thêm một managed policy mới để cấp quyền tạo và quản trị các tài nguyên ENI do Lambda Network Connector quản lý. | 19/06/2026 |
| [AWSLambdaManagedEC2ResourceOperator](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaManagedEC2ResourceOperator.html) – Thay đổi | Lambda cập nhật policy `AWSLambdaManagedEC2ResourceOperator` để cho phép các action `logs:CreateLogGroup`, `logs:CreateLogStream` và `logs:PutLogEvents`. Các quyền này cho phép Lambda ghi log vào CloudWatch Logs. | 10/06/2026 |
| [AWSLambdaManagedEC2ResourceOperator](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaManagedEC2ResourceOperator.html) – Thay đổi | Lambda cập nhật policy `AWSLambdaManagedEC2ResourceOperator` để cho phép action `ec2:DescribeVpcEncryptionControls`. Quyền này cho phép Lambda xem các cài đặt VPC encryption control cho cấu hình instance. | 23/04/2026 |
| [AWSLambdaManagedEC2ResourceOperator](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaManagedEC2ResourceOperator.html) – Policy mới | Lambda thêm một managed policy mới để cho phép quản lý tự động Amazon EC2 instance cho Lambda capacity provider, cho phép dịch vụ scaler thực hiện các thao tác vòng đời instance. | 30/11/2025 |
| [AWSLambdaServiceRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaServiceRolePolicy.html) – Policy mới | Lambda thêm một managed policy mới cho service-linked role để cho phép Lambda terminate các instance được quản lý như một phần của Lambda capacity provider. | 30/11/2025 |
| [AWSLambda_FullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_FullAccess.html) – Thay đổi | Lambda cập nhật policy `AWSLambda_FullAccess` để cho phép các action `kms:DescribeKey` và `iam:CreateServiceLinkedRole`. | 30/11/2025 |
| [AWSLambdaBasicDurableExecutionRolePolicy](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaBasicDurableExecutionRolePolicy.html) – Managed policy mới | Lambda phát hành một managed policy mới `AWSLambdaBasicDurableExecutionRolePolicy` cung cấp quyền ghi vào CloudWatch Logs và quyền đọc/ghi tới các durable execution API mà Lambda durable function dùng. | 01/12/2025 |
| [AWSLambda_ReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_ReadOnlyAccess.html) và [AWSLambda_FullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_FullAccess.html) – Thay đổi | Lambda cập nhật các policy `AWSLambda_ReadOnlyAccess` và `AWSLambda_FullAccess` để cho phép các action `logs:StartLiveTail` và `logs:StopLiveTail`. | 17/03/2025 |
| [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html) – Thay đổi | Lambda cập nhật policy `AWSLambdaVPCAccessExecutionRole` để cho phép action `ec2:DescribeSubnets`. | 05/01/2024 |
| [AWSLambda_ReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_ReadOnlyAccess.html) – Thay đổi | Lambda cập nhật policy `AWSLambda_ReadOnlyAccess` để cho phép principal liệt kê các CloudFormation stack. | 27/07/2023 |
| AWS Lambda bắt đầu theo dõi thay đổi | AWS Lambda bắt đầu theo dõi các thay đổi cho AWS managed policy của mình. | 27/07/2023 |

**💡 Giải thích thêm**

Ngày viết theo thứ tự ngày/tháng/năm.
