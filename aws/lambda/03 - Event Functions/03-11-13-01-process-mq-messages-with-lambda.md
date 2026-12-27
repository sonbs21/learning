# Configuring Amazon MQ event source for Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring Amazon MQ event source for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/process-mq-messages-with-lambda.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình bảo mật mạng](#1-cấu-hình-bảo-mật-mạng)
2. [Tạo event source mapping](#2-tạo-event-source-mapping)

---

## 0. Phần mở đầu

Trang gốc không có nội dung mở đầu, chỉ có danh sách hai phần bên dưới.

## 1. Cấu hình bảo mật mạng

**📘 Theo docs AWS**

Để Lambda có toàn quyền truy cập Amazon MQ qua event source mapping, hoặc broker của bạn phải dùng một public endpoint (địa chỉ IP public), hoặc bạn phải cung cấp quyền truy cập vào Amazon VPC mà bạn đã tạo broker trong đó.

Khi dùng Amazon MQ với Lambda, tạo các [AWS PrivateLink VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html) để Event Function truy cập được các resource trong Amazon VPC.

> **Lưu ý**
>
> AWS PrivateLink VPC endpoint là bắt buộc với các function có event source mapping dùng mode mặc định (on-demand) cho event poller. Nếu event source mapping dùng [provisioned mode](03-08-03-00-invocation-eventsourcemapping.md), bạn không cần cấu hình AWS PrivateLink VPC endpoint.

Tạo endpoint để cho phép truy cập các resource sau:

- Lambda — Tạo một endpoint cho Lambda service principal.
- AWS STS — Tạo một endpoint cho AWS STS để một service principal assume được role thay cho bạn.
- Secrets Manager — Nếu broker dùng Secrets Manager để lưu credential, tạo một endpoint cho Secrets Manager.

Hoặc bạn có thể cấu hình một NAT gateway trên mỗi public subnet trong Amazon VPC. Để biết thêm thông tin, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md).

Khi bạn tạo event source mapping cho Amazon MQ, Lambda kiểm tra xem đã có Elastic Network Interface (ENI) nào cho các subnet và security group được cấu hình cho Amazon VPC chưa. Nếu tìm thấy ENI có sẵn, Lambda cố dùng lại chúng. Nếu không, Lambda tạo ENI mới để kết nối tới event source và gọi function.

> **Lưu ý**
>
> Lambda Event Function luôn chạy bên trong các VPC thuộc sở hữu của Lambda service. Cấu hình VPC của function không ảnh hưởng tới event source mapping. Chỉ cấu hình mạng của event source quyết định cách Lambda kết nối tới event source.

Cấu hình các security group cho Amazon VPC chứa broker. Mặc định, Amazon MQ dùng các port sau: `61617` (Amazon MQ for ActiveMQ) và `5671` (Amazon MQ for RabbitMQ).

- Inbound rule – Cho phép mọi traffic trên port broker mặc định cho security group gắn với event source. Hoặc bạn có thể dùng một security group rule tự tham chiếu (self-referencing) để cho phép truy cập từ các instance trong cùng security group.
- Outbound rule – Cho phép mọi traffic trên port `443` tới các đích bên ngoài nếu function cần giao tiếp với các AWS service. Hoặc bạn có thể dùng security group rule tự tham chiếu để giới hạn truy cập tới broker nếu không cần giao tiếp với các AWS service khác.
- Inbound rule của Amazon VPC endpoint — Nếu bạn dùng Amazon VPC endpoint, security group gắn với Amazon VPC endpoint phải cho phép inbound traffic trên port `443` từ security group của broker.

Nếu broker dùng authentication, bạn cũng có thể hạn chế endpoint policy cho Secrets Manager endpoint. Để gọi Secrets Manager API, Lambda dùng role của function, không dùng Lambda service principal.

**Ví dụ VPC endpoint policy — Secrets Manager endpoint**

```JSON
{
      "Statement": [
          {
              "Action": "secretsmanager:GetSecretValue",
              "Effect": "Allow",
              "Principal": {
                  "AWS": [
                      "arn:aws::iam::123456789012:role/my-role"
                  ]
              },
              "Resource": "arn:aws::secretsmanager:us-west-2:123456789012:secret:my-secret"
          }
      ]
  }
```

Khi bạn dùng Amazon VPC endpoint, AWS định tuyến các API call gọi function qua Elastic Network Interface (ENI) của endpoint. Lambda service principal cần gọi được `lambda:InvokeFunction` trên mọi role và function dùng các ENI đó.

Mặc định, Amazon VPC endpoint có IAM policy mở, cho phép truy cập rộng tới các resource. Best practice là hạn chế các policy này để chỉ thực hiện những action cần thiết qua endpoint đó. Để đảm bảo event source mapping gọi được Lambda Event Function, VPC endpoint policy phải cho phép Lambda service principal gọi `sts:AssumeRole` và `lambda:InvokeFunction`. Hạn chế VPC endpoint policy để chỉ cho phép API call xuất phát từ bên trong organization của bạn sẽ làm event source mapping không hoạt động đúng, nên `"Resource": "*"` là bắt buộc trong các policy này.

Các VPC endpoint policy ví dụ sau cho thấy cách cấp quyền truy cập cần thiết cho Lambda service principal với AWS STS endpoint và Lambda endpoint.

**Ví dụ VPC endpoint policy — AWS STS endpoint**

```JSON
{
      "Statement": [
          {
              "Action": "sts:AssumeRole",
              "Effect": "Allow",
              "Principal": {
                  "Service": [
                      "lambda.amazonaws.com"
                  ]
              },
              "Resource": "*"
          }
      ]
    }
```

**Ví dụ VPC endpoint policy — Lambda endpoint**

```JSON
{
      "Statement": [
          {
              "Action": "lambda:InvokeFunction",
              "Effect": "Allow",
              "Principal": {
                  "Service": [
                      "lambda.amazonaws.com"
                  ]
              },
              "Resource": "*"
          }
      ]
  }
```

**💡 Giải thích thêm**

| Endpoint | Ai gọi | Action |
| --- | --- | --- |
| Secrets Manager | Role của function | `secretsmanager:GetSecretValue` |
| AWS STS | Lambda service principal | `sts:AssumeRole` |
| Lambda | Lambda service principal | `lambda:InvokeFunction` |

Hai ARN trong policy mẫu của Secrets Manager viết `arn:aws::…`, thừa một dấu `:`. Dạng đúng là `arn:aws:iam::123456789012:role/…` và `arn:aws:secretsmanager:us-west-2:…`.

## 2. Tạo event source mapping

**📘 Theo docs AWS**

Tạo một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) để bảo Lambda gửi record từ một Amazon MQ broker tới một Lambda Event Function. Bạn có thể tạo nhiều event source mapping để xử lý cùng một dữ liệu bằng nhiều function, hoặc để xử lý item từ nhiều nguồn bằng một function duy nhất.

Để cấu hình function đọc từ Amazon MQ, thêm các permission cần thiết và tạo một **MQ** trigger trong Lambda console.

Để đọc record từ một Amazon MQ broker, Lambda Event Function cần các permission sau. Bạn cấp cho Lambda permission tương tác với Amazon MQ broker và các resource bên dưới của nó bằng cách thêm permission statement vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function:

- [mq:DescribeBroker](https://docs.aws.amazon.com/amazon-mq/latest/api-reference/brokers-broker-id.html#brokers-broker-id-http-methods)
- [secretsmanager:GetSecretValue](https://docs.aws.amazon.com/secretsmanager/latest/apireference/API_GetSecretValue.html)
- [ec2:CreateNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateNetworkInterface.html)
- [ec2:DeleteNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DeleteNetworkInterface.html)
- [ec2:DescribeNetworkInterfaces](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeNetworkInterfaces.html)
- [ec2:DescribeSecurityGroups](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSecurityGroups.html)
- [ec2:DescribeSubnets](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSubnets.html)
- [ec2:DescribeVpcs](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeVpcs.html)
- [logs:CreateLogGroup](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogGroup.html)
- [logs:CreateLogStream](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogStream.html)
- [logs:PutLogEvents](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_PutLogEvents.html)

> **Lưu ý**
>
> Khi dùng một encrypted customer managed key, thêm cả permission [`kms:Decrypt`](https://docs.aws.amazon.com/msk/1.0/apireference/clusters-clusterarn-bootstrap-brokers.html#clusters-clusterarn-bootstrap-brokersget).

**Để thêm permission và tạo trigger**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Chọn tab **Configuration**, rồi chọn **Permissions**.
4. Trong **Role name**, chọn link tới execution role. Link này mở role trong IAM console.

   ![Link tới execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/execution-role.png)

5. Chọn **Add permissions**, rồi chọn **Create inline policy**.

   ![Create inline policy trong IAM console.](https://docs.aws.amazon.com/lambda/latest/dg/images/inline-policy.png)

6. Trong **Policy editor**, chọn **JSON**. Nhập policy sau. Function cần các permission này để đọc từ một Amazon MQ broker.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
      {
        "Effect": "Allow",
        "Action": [
          "mq:DescribeBroker",
          "secretsmanager:GetSecretValue",
          "ec2:CreateNetworkInterface",
          "ec2:DeleteNetworkInterface",
          "ec2:DescribeNetworkInterfaces", 
          "ec2:DescribeSecurityGroups",
          "ec2:DescribeSubnets",
          "ec2:DescribeVpcs",
          "logs:CreateLogGroup",
          "logs:CreateLogStream", 
          "logs:PutLogEvents"		
        ],
        "Resource": "*"
      }
    ]
  }
```

   > **Lưu ý**
   >
   > Khi dùng một encrypted customer managed key, bạn cũng phải thêm permission `kms:Decrypt`.

7. Chọn **Next**. Nhập tên policy rồi chọn **Create policy**.
8. Quay lại function trong Lambda console. Trong **Function overview**, chọn **Add trigger**.

   ![Phần Function overview của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/add-trigger.png)

9. Chọn loại trigger **MQ**.
10. Cấu hình các tùy chọn bắt buộc, rồi chọn **Add**.

Lambda hỗ trợ các tùy chọn sau cho Amazon MQ event source:

- **MQ broker** – Chọn một Amazon MQ broker.
- **Batch size** – Đặt số message tối đa lấy trong một batch.
- **Queue name** – Nhập Amazon MQ queue cần tiêu thụ.
- **Source access configuration** – Nhập thông tin virtual host và Secrets Manager secret lưu credential của broker.
- **Enable trigger** – Tắt trigger để ngừng xử lý record.

Để bật hoặc tắt trigger (hoặc xóa nó), chọn **MQ** trigger trong designer. Để cấu hình lại trigger, dùng các API operation của event source mapping.

**💡 Giải thích thêm**

Các permission chia thành bốn nhóm theo mục đích:

| Nhóm | Dùng để |
| --- | --- |
| `mq:*` | Đọc thông tin broker |
| `secretsmanager:*` | Lấy credential của broker |
| `ec2:*` | Tạo và quản lý ENI để kết nối vào VPC |
| `logs:*` | Ghi log vào CloudWatch Logs |

Link `kms:Decrypt` ở trên giữ nguyên theo trang gốc, nhưng nó trỏ tới tài liệu API của Amazon MSK chứ không phải của KMS.
