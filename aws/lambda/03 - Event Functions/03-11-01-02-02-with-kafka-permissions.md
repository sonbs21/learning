# Configuring Lambda execution role permissions

> Nguồn: **AWS Lambda Developer Guide — Configuring Lambda execution role permissions**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kafka-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Permission bắt buộc của Lambda Event Function](#1-permission-bắt-buộc-của-lambda-event-function)
2. [Permission tùy chọn của Lambda Event Function](#2-permission-tùy-chọn-của-lambda-event-function)
   - [2.1. Secrets Manager và AWS KMS permission](#21-secrets-manager-và-aws-kms-permission)
   - [2.2. VPC permission](#22-vpc-permission)
3. [Thêm permission vào execution role](#3-thêm-permission-vào-execution-role)
4. [Cấp quyền cho người dùng bằng IAM policy](#4-cấp-quyền-cho-người-dùng-bằng-iam-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ngoài việc [truy cập self-managed Kafka cluster](03-11-01-02-03-01-kafka-cluster-auth.md), Lambda Event Function của bạn cần permission thực hiện nhiều API action. Bạn thêm các permission này vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function. Nếu người dùng của bạn cần truy cập bất kỳ API action nào, thêm các permission cần thiết vào identity policy của AWS Identity and Access Management (IAM) user hoặc role đó.

## 1. Permission bắt buộc của Lambda Event Function

**📘 Theo docs AWS**

Để tạo và lưu log trong một log group ở Amazon CloudWatch Logs, Lambda Event Function phải có các permission sau trong execution role:

- [logs:CreateLogGroup](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogGroup.html)
- [logs:CreateLogStream](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogStream.html)
- [logs:PutLogEvents](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_PutLogEvents.html)

## 2. Permission tùy chọn của Lambda Event Function

**📘 Theo docs AWS**

Lambda Event Function của bạn cũng có thể cần permission để:

- Mô tả (describe) Secrets Manager secret.
- Truy cập AWS Key Management Service (AWS KMS) customer managed key.
- Truy cập Amazon VPC.
- Gửi record của các invocation thất bại tới một destination.

### 2.1. Secrets Manager và AWS KMS permission

**📘 Theo docs AWS**

Tùy loại kiểm soát truy cập bạn cấu hình cho Kafka broker, Lambda Event Function có thể cần permission truy cập Secrets Manager secret hoặc giải mã AWS KMS customer managed key. Để truy cập các resource này, execution role của function phải có các permission sau:

- [secretsmanager:GetSecretValue](https://docs.aws.amazon.com/secretsmanager/latest/apireference/API_GetSecretValue.html)
- [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html)

### 2.2. VPC permission

**📘 Theo docs AWS**

Nếu chỉ người dùng trong một VPC mới truy cập được self-managed Apache Kafka cluster, Lambda Event Function phải có permission truy cập các Amazon VPC resource của bạn. Các resource này gồm VPC, subnet, security group và network interface. Để truy cập chúng, execution role của function phải có các permission sau:

- [ec2:CreateNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateNetworkInterface.html)
- [ec2:DescribeNetworkInterfaces](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeNetworkInterfaces.html)
- [ec2:DescribeVpcs](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeVpcs.html)
- [ec2:DeleteNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DeleteNetworkInterface.html)
- [ec2:DescribeSubnets](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSubnets.html)
- [ec2:DescribeSecurityGroups](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSecurityGroups.html)

## 3. Thêm permission vào execution role

**📘 Theo docs AWS**

Để truy cập các AWS service khác mà self-managed Apache Kafka cluster dùng, Lambda dùng các permission policy bạn định nghĩa trong [execution role](03-23-01-00-lambda-intro-execution-role.md) của Lambda Event Function.

Mặc định, Lambda không được phép thực hiện các action bắt buộc hoặc tùy chọn cho một self-managed Apache Kafka cluster. Bạn phải tạo và định nghĩa các action này trong một [IAM trust policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_update-role-trust-policy.html) cho execution role. Ví dụ sau cho thấy cách bạn có thể tạo một policy cho phép Lambda truy cập các Amazon VPC resource.

```json
{
        "Version":"2012-10-17",		 	 	 
        "Statement":[
           {
              "Effect":"Allow",
              "Action":[
                 "ec2:CreateNetworkInterface",
                 "ec2:DescribeNetworkInterfaces",
                 "ec2:DescribeVpcs",
                 "ec2:DeleteNetworkInterface",
                 "ec2:DescribeSubnets",
                 "ec2:DescribeSecurityGroups"
              ],
              "Resource":"*"
           }
        ]
     }
```

**💡 Giải thích thêm**

Bản gốc gọi đây là "trust policy", nhưng JSON ví dụ liệt kê các action `ec2:…` với `Resource` và không có `Principal`, tức là một permissions policy: thứ quy định role được làm gì. Hãy gắn nó vào phần permission của execution role, đúng như câu đầu mục này nói.

## 4. Cấp quyền cho người dùng bằng IAM policy

**📘 Theo docs AWS**

Mặc định, user và role không có permission thực hiện các [event source API operation](03-08-03-00-invocation-eventsourcemapping.md). Để cấp quyền cho người dùng trong organization hoặc account, bạn tạo hoặc cập nhật một identity-based policy. Để biết thêm thông tin, xem [Controlling access to AWS resources using policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_controlling.html) trong *IAM User Guide*.

Để xử lý sự cố lỗi authentication và authorization, xem [Troubleshooting Kafka event source mapping errors](03-11-01-14-with-kafka-troubleshoot.md).
