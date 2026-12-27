# Configuring your self-managed Apache Kafka cluster and network for Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring your self-managed Apache Kafka cluster and network for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kafka-cluster-network.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thiết lập self-managed Apache Kafka cluster](#1-thiết-lập-self-managed-apache-kafka-cluster)
2. [Cấu hình bảo mật mạng](#2-cấu-hình-bảo-mật-mạng)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để kết nối Lambda Event Function với self-managed Apache Kafka cluster, bạn cần cấu hình đúng cluster và mạng chứa nó. Trang này mô tả cách cấu hình cluster và mạng. Nếu cluster và mạng của bạn đã được cấu hình đúng, xem [Configuring self-managed Apache Kafka event sources for Lambda](03-11-01-02-03-00-with-kafka-configure.md) để cấu hình event source mapping.

## 1. Thiết lập self-managed Apache Kafka cluster

**📘 Theo docs AWS**

Bạn có thể host self-managed Apache Kafka cluster ở các cloud provider như [Confluent Cloud](https://www.confluent.io/confluent-cloud/) hoặc [Redpanda](https://www.redpanda.com/), hoặc chạy trên hạ tầng của riêng bạn. Đảm bảo cluster được cấu hình đúng và truy cập được từ mạng mà Lambda event source mapping kết nối vào.

## 2. Cấu hình bảo mật mạng

**📘 Theo docs AWS**

Để Lambda có đầy đủ quyền truy cập self-managed Apache Kafka qua event source mapping, cluster phải dùng public endpoint (địa chỉ IP công khai), hoặc bạn phải cho phép truy cập vào Amazon VPC nơi bạn tạo cluster.

Khi dùng self-managed Apache Kafka với Lambda, hãy tạo các [AWS PrivateLink VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html) để Event Function truy cập được các resource trong Amazon VPC của bạn.

> **Lưu ý**
>
> AWS PrivateLink VPC endpoint là bắt buộc với các function có event source mapping dùng mode mặc định (on-demand) cho event poller. Nếu event source mapping dùng [provisioned mode](03-08-03-00-invocation-eventsourcemapping.md), bạn không cần cấu hình AWS PrivateLink VPC endpoint.

Tạo endpoint để cho phép truy cập các resource sau:

- Lambda — Tạo một endpoint cho Lambda service principal.
- AWS STS — Tạo một endpoint cho AWS STS để service principal có thể thay mặt bạn assume một role.
- Secrets Manager — Nếu cluster dùng Secrets Manager để lưu credential, tạo một endpoint cho Secrets Manager.

Hoặc bạn có thể cấu hình một NAT gateway trên mỗi public subnet trong Amazon VPC. Để biết thêm thông tin, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md).

Khi bạn tạo event source mapping cho self-managed Apache Kafka, Lambda kiểm tra xem đã có Elastic Network Interface (ENI) cho các subnet và security group được cấu hình cho Amazon VPC của bạn hay chưa. Nếu Lambda tìm thấy ENI có sẵn, nó cố gắng dùng lại. Nếu không, Lambda tạo ENI mới để kết nối tới event source và gọi function.

> **Lưu ý**
>
> Lambda Event Function luôn chạy bên trong các VPC do Lambda service sở hữu. Cấu hình VPC của function không ảnh hưởng tới event source mapping. Chỉ cấu hình mạng của event source quyết định cách Lambda kết nối tới event source của bạn.

Cấu hình các security group cho Amazon VPC chứa cluster. Mặc định, self-managed Apache Kafka dùng port sau: `9092`.

- Inbound rule – Cho phép mọi traffic trên port broker mặc định cho security group gắn với event source. Hoặc bạn có thể dùng một security group rule tự tham chiếu để cho phép truy cập từ các instance trong cùng security group.
- Outbound rule – Cho phép mọi traffic trên port `443` tới các đích bên ngoài nếu function cần giao tiếp với các AWS service. Hoặc bạn cũng có thể dùng security group rule tự tham chiếu để giới hạn truy cập tới broker nếu không cần giao tiếp với các AWS service khác.
- Inbound rule của Amazon VPC endpoint — Nếu bạn dùng Amazon VPC endpoint, security group gắn với Amazon VPC endpoint phải cho phép inbound traffic trên port `443` từ security group của cluster.

Nếu cluster dùng authentication, bạn cũng có thể hạn chế endpoint policy của Secrets Manager endpoint. Để gọi Secrets Manager API, Lambda dùng role của function, không phải Lambda service principal.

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

Khi bạn dùng Amazon VPC endpoint, AWS định tuyến các API call gọi function của bạn qua Elastic Network Interface (ENI) của endpoint. Lambda service principal cần gọi `lambda:InvokeFunction` trên mọi role và function dùng các ENI đó.

Mặc định, Amazon VPC endpoint có IAM policy mở, cho phép truy cập rộng tới các resource. Best practice là hạn chế các policy này để chỉ thực hiện những action cần thiết qua endpoint đó. Để đảm bảo event source mapping gọi được Lambda Event Function, VPC endpoint policy phải cho phép Lambda service principal gọi `sts:AssumeRole` và `lambda:InvokeFunction`. Nếu hạn chế VPC endpoint policy để chỉ cho phép các API call xuất phát từ trong organization của bạn, event source mapping sẽ không hoạt động đúng, nên các policy này bắt buộc phải có `"Resource": "*"`.

Các VPC endpoint policy ví dụ sau cho thấy cách cấp quyền truy cập cần thiết cho Lambda service principal ở AWS STS endpoint và Lambda endpoint.

**Ví dụ VPC Endpoint policy — AWS STS endpoint**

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

**Ví dụ VPC Endpoint policy — Lambda endpoint**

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

| Event source mapping | Cần chuẩn bị mạng gì |
| --- | --- |
| On-demand (mặc định) | PrivateLink endpoint cho Lambda, STS (và Secrets Manager nếu lưu credential ở đó), hoặc NAT gateway |
| Provisioned mode | Không cần PrivateLink endpoint |

Policy của Secrets Manager trong bản gốc viết `arn:aws::iam::…` và `arn:aws::secretsmanager:…`, thừa một dấu `:` sau `aws`. ARN đúng bắt đầu bằng `arn:aws:iam::` và `arn:aws:secretsmanager:`.
