# Configuring your Amazon MSK cluster and Amazon VPC network for Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring your Amazon MSK cluster and Amazon VPC network for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-msk-cluster-network.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan yêu cầu cấu hình mạng khi tích hợp Lambda và MSK](#1-tổng-quan-yêu-cầu-cấu-hình-mạng-khi-tích-hợp-lambda-và-msk)
2. [Cấu hình NAT gateway cho MSK event source](#2-cấu-hình-nat-gateway-cho-msk-event-source)
3. [Cấu hình AWS PrivateLink endpoint cho MSK event source](#3-cấu-hình-aws-privatelink-endpoint-cho-msk-event-source)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để kết nối AWS Lambda Event Function với Amazon MSK cluster, bạn cần cấu hình đúng cluster và [Amazon Virtual Private Cloud (VPC)](https://docs.aws.amazon.com/vpc/latest/userguide/what-is-amazon-vpc.html) chứa nó. Trang này mô tả cách cấu hình cluster và VPC. Nếu cluster và VPC của bạn đã được cấu hình đúng, xem [Configuring Amazon MSK event sources for Lambda](03-11-01-01-03-00-with-msk-configure.md) để cấu hình event source mapping.

## 1. Tổng quan yêu cầu cấu hình mạng khi tích hợp Lambda và MSK

**📘 Theo docs AWS**

Cấu hình mạng cần cho việc tích hợp Lambda và MSK phụ thuộc vào kiến trúc mạng của ứng dụng. Có ba resource chính tham gia: Amazon MSK cluster, Lambda Event Function và Lambda event source mapping. Mỗi resource nằm trong một VPC khác nhau:

- Amazon MSK cluster của bạn thường nằm trong một private subnet của một VPC do bạn quản lý.
- Lambda Event Function của bạn nằm trong một VPC do AWS quản lý, thuộc sở hữu của Lambda.
- Lambda event source mapping của bạn nằm trong một VPC khác do AWS quản lý, cũng thuộc sở hữu của Lambda, tách biệt với VPC chứa function.

[Event source mapping](03-08-03-00-invocation-eventsourcemapping.md) là resource trung gian giữa MSK cluster và Lambda Event Function. Event source mapping có hai việc chính. Thứ nhất, nó poll MSK cluster của bạn để lấy message mới. Sau đó, nó gọi Lambda Event Function của bạn với các message đó. Vì ba resource này nằm ở các VPC khác nhau, cả thao tác poll lẫn invoke đều cần network call xuyên VPC.

Yêu cầu cấu hình mạng cho event source mapping phụ thuộc vào việc nó dùng [provisioned mode](03-08-03-00-invocation-eventsourcemapping.md) hay on-demand mode, như trong sơ đồ sau:

![So sánh network call của Kafka ESM ở on-demand mode và provisioned mode.](https://docs.aws.amazon.com/lambda/latest/dg/images/MSK-esm-network-overview.png)

Cách Lambda event source mapping poll MSK cluster để lấy message mới là giống nhau ở cả hai mode. Để thiết lập kết nối giữa event source mapping và MSK cluster, Lambda tạo một [hyperplane ENI](03-07-09-configuration-vpc.md) (hoặc dùng lại một ENI đã có, nếu có sẵn) trong private subnet của bạn để thiết lập kết nối an toàn. Như minh họa trong sơ đồ, hyperplane ENI này dùng cấu hình subnet và security group của MSK cluster, không phải của Lambda Event Function.

Sau khi poll được message từ cluster, cách Lambda gọi function khác nhau ở mỗi mode:

- Ở provisioned mode, Lambda tự động xử lý kết nối giữa VPC của event source mapping và VPC của function. Vì vậy, bạn không cần thêm thành phần mạng nào để gọi function thành công.
- Ở on-demand mode, Lambda event source mapping gọi function qua một đường đi xuyên qua VPC do bạn quản lý. Vì vậy, bạn cần cấu hình một [NAT gateway](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html) trong public subnet của VPC, hoặc các [AWS PrivateLink](https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html) endpoint trong private subnet của VPC để cho phép truy cập Lambda, [AWS Security Token Service (STS)](https://docs.aws.amazon.com/STS/latest/APIReference/welcome.html), và tùy chọn là [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html). Cấu hình đúng một trong hai lựa chọn này sẽ cho phép kết nối giữa VPC của bạn và runtime VPC do Lambda quản lý, điều cần thiết để gọi function.

NAT gateway cho phép các resource trong private subnet truy cập internet công cộng. Dùng cấu hình này nghĩa là traffic của bạn đi qua internet trước khi gọi Lambda Event Function. AWS PrivateLink endpoint cho phép private subnet kết nối an toàn tới các AWS service hoặc các resource trong private VPC khác mà không đi qua internet công cộng. Xem [Cấu hình NAT gateway cho MSK event source](#2-cấu-hình-nat-gateway-cho-msk-event-source) hoặc [Cấu hình AWS PrivateLink endpoint cho MSK event source](#3-cấu-hình-aws-privatelink-endpoint-cho-msk-event-source) để biết chi tiết về cách cấu hình các resource này.

Tới đây, chúng ta giả định MSK cluster nằm trong private subnet của VPC, là trường hợp phổ biến hơn. Tuy nhiên, ngay cả khi MSK cluster nằm trong public subnet của VPC, bạn vẫn phải cấu hình AWS PrivateLink endpoint để có kết nối an toàn. Bảng sau tóm tắt yêu cầu cấu hình mạng theo cách bạn cấu hình MSK cluster và Lambda event source mapping:

| Vị trí MSK cluster (trong VPC do bạn quản lý) | Scaling mode của Lambda event source mapping | Cấu hình mạng cần có |
| --- | --- | --- |
| Private subnet | On-demand mode | NAT gateway (trong public subnet của VPC), hoặc AWS PrivateLink endpoint (trong private subnet của VPC) để truy cập được Lambda, AWS STS và tùy chọn là Secrets Manager. |
| Public subnet | On-demand mode | AWS PrivateLink endpoint (trong public subnet của VPC) để truy cập được Lambda, AWS STS và tùy chọn là Secrets Manager. |
| Private subnet | Provisioned mode | Không cần |
| Public subnet | Provisioned mode | Không cần |

Ngoài ra, các security group gắn với MSK cluster phải cho phép traffic qua đúng port. Đảm bảo bạn đã cấu hình các security group rule sau:

- **Inbound rule** – Cho phép mọi traffic trên port broker mặc định. Port mà MSK dùng phụ thuộc vào loại authentication trên cluster: `9098` cho IAM authentication, `9096` cho SASL/SCRAM và `9094` cho TLS. Hoặc bạn có thể dùng một security group rule tự tham chiếu (self-referencing) để cho phép truy cập từ các instance trong cùng security group.
- **Outbound rule** – Cho phép mọi traffic trên port `443` tới các đích bên ngoài nếu function của bạn cần giao tiếp với các AWS service khác. Hoặc bạn có thể dùng security group rule tự tham chiếu để giới hạn truy cập tới broker nếu không cần giao tiếp với các AWS service khác.
- **Inbound rule của Amazon VPC endpoint** – Nếu bạn dùng Amazon VPC endpoint, security group gắn với endpoint phải cho phép inbound traffic trên port `443` từ security group của cluster.

**💡 Giải thích thêm**

| Đoạn đường | On-demand mode | Provisioned mode |
| --- | --- | --- |
| Poll: ESM → MSK cluster | Qua hyperplane ENI trong subnet của cluster | Giống hệt |
| Invoke: ESM → function | Đi xuyên VPC của bạn, nên cần NAT gateway hoặc PrivateLink | Lambda tự lo, bạn không cần thêm gì |

Port cần nhớ theo loại authentication: IAM `9098`, SASL/SCRAM `9096`, TLS `9094`.

## 2. Cấu hình NAT gateway cho MSK event source

**📘 Theo docs AWS**

Bạn có thể cấu hình một NAT gateway để event source mapping poll message từ cluster và gọi Event Function qua một đường đi xuyên qua VPC của bạn. Việc này chỉ cần khi event source mapping dùng on-demand mode và cluster nằm trong private subnet của VPC. Nếu cluster nằm trong public subnet của VPC, hoặc event source mapping dùng provisioned mode, bạn không cần cấu hình NAT gateway.

[NAT gateway](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html) cho phép các resource trong private subnet truy cập internet công cộng. Nếu bạn cần kết nối riêng tư tới Lambda, xem [Cấu hình AWS PrivateLink endpoint cho MSK event source](#3-cấu-hình-aws-privatelink-endpoint-cho-msk-event-source).

Sau khi cấu hình NAT gateway, bạn phải cấu hình các route table phù hợp. Việc này cho phép traffic từ private subnet được định tuyến ra internet công cộng qua NAT gateway.

![Sơ đồ một VPC do khách hàng quản lý dùng NAT gateway để định tuyến traffic từ private subnet ra internet công cộng.](https://docs.aws.amazon.com/lambda/latest/dg/images/MSK-NAT-Gateway.png)

Các bước sau hướng dẫn bạn cấu hình NAT gateway bằng console. Lặp lại các bước này cho từng Availability Zone (AZ) khi cần.

**Để cấu hình NAT gateway và định tuyến đúng (console)**

1. Làm theo các bước trong [Create a NAT gateway](https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-working-with.html), lưu ý các điểm sau:
   - NAT gateway phải luôn nằm trong public subnet. Tạo NAT gateway với [public connectivity](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html).
   - Nếu MSK cluster được replicate qua nhiều AZ, tạo một NAT gateway cho mỗi AZ. Ví dụ, ở mỗi AZ, VPC của bạn nên có một private subnet chứa cluster và một public subnet chứa NAT gateway. Với thiết lập ba AZ, bạn sẽ có ba private subnet, ba public subnet và ba NAT gateway.
2. Sau khi tạo NAT gateway, mở [Amazon VPC console](https://console.aws.amazon.com/vpc/) và chọn **Route tables** ở menu bên trái.
3. Chọn **Create route table**.
4. Gắn route table này với VPC chứa MSK cluster. Tùy chọn, nhập tên cho route table.
5. Chọn **Create route table**.
6. Chọn route table bạn vừa tạo.
7. Trong tab **Subnet associations**, chọn **Edit subnet associations**.
   - Gắn route table này với private subnet chứa MSK cluster.
8. Chọn **Edit routes**.
9. Chọn **Add route**:
   1. Với **Destination**, chọn `0.0.0.0/0`.
   2. Với **Target**, chọn **NAT gateway**.
   3. Trong ô tìm kiếm, chọn NAT gateway bạn đã tạo ở bước 1. Đây phải là NAT gateway nằm cùng AZ với private subnet chứa MSK cluster (private subnet mà bạn đã gắn với route table này ở bước 6).
10. Chọn **Save changes**.

**💡 Giải thích thêm**

Bước 9 của bản gốc ghi private subnet được gắn "ở bước 6", nhưng theo đúng số thứ tự trên trang thì việc gắn subnet nằm ở bước 7.

## 3. Cấu hình AWS PrivateLink endpoint cho MSK event source

**📘 Theo docs AWS**

Bạn có thể cấu hình AWS PrivateLink endpoint để poll message từ cluster và gọi function qua một đường đi xuyên qua VPC của bạn. Các endpoint này phải cho phép MSK cluster truy cập:

- Lambda service
- [AWS Security Token Service (STS)](https://docs.aws.amazon.com/STS/latest/APIReference/welcome.html)
- Tùy chọn, service [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html). Service này là bắt buộc nếu secret cần cho cluster authentication được lưu trong Secrets Manager.

Chỉ cần cấu hình PrivateLink endpoint khi event source mapping dùng on-demand mode. Nếu event source mapping dùng provisioned mode, Lambda thiết lập các kết nối cần thiết cho bạn.

PrivateLink endpoint cho phép truy cập an toàn, riêng tư tới các AWS service qua AWS PrivateLink. Nếu muốn cấu hình NAT gateway để MSK cluster truy cập được internet công cộng, xem [Cấu hình NAT gateway cho MSK event source](#2-cấu-hình-nat-gateway-cho-msk-event-source).

Sau khi bạn cấu hình VPC endpoint, MSK cluster sẽ có đường truy cập trực tiếp và riêng tư tới Lambda, STS, và tùy chọn là Secrets Manager.

![Sơ đồ một VPC do khách hàng quản lý dùng AWS PrivateLink endpoint để truy cập các AWS service.](https://docs.aws.amazon.com/lambda/latest/dg/images/MSK-PrivateLink-Endpoints.png)

Các bước sau hướng dẫn bạn cấu hình một PrivateLink endpoint bằng console. Lặp lại các bước này cho từng endpoint (Lambda, STS, Secrets Manager) khi cần.

**Để cấu hình VPC PrivateLink endpoint (console)**

1. Mở [Amazon VPC console](https://console.aws.amazon.com/vpc/) và chọn **Endpoints** ở menu bên trái.
2. Chọn **Create endpoint**.
3. Tùy chọn, nhập tên cho endpoint.
4. Với **Type**, chọn **AWS services**.
5. Trong **Services**, bắt đầu gõ tên service. Ví dụ, để tạo endpoint kết nối tới Lambda, gõ `lambda` vào ô tìm kiếm.
6. Trong kết quả, bạn sẽ thấy service endpoint của Region hiện tại. Ví dụ, ở Region US East (N. Virginia), bạn sẽ thấy `com.amazonaws.us-east-2.lambda`. Chọn service này.
7. Trong **Network settings**, chọn VPC chứa MSK cluster.
8. Trong **Subnets**, chọn các AZ mà MSK cluster nằm trong đó.
   - Với mỗi AZ, ở **Subnet ID**, chọn private subnet chứa MSK cluster.
9. Trong **Security groups**, chọn các security group gắn với MSK cluster.
10. Chọn **Create endpoint**.

Mặc định, Amazon VPC endpoint có IAM policy mở, cho phép truy cập rộng tới các resource. Best practice là hạn chế các policy này để chỉ thực hiện những action cần thiết qua endpoint đó. Ví dụ, với Secrets Manager endpoint, bạn có thể sửa policy để chỉ cho phép execution role của function truy cập secret.

**Ví dụ VPC endpoint policy – Secrets Manager endpoint**

```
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

Với AWS STS endpoint và Lambda endpoint, bạn có thể giới hạn principal gọi là Lambda service principal. Tuy nhiên, hãy đảm bảo dùng `"Resource": "*"` trong các policy này.

**Ví dụ VPC endpoint policy – AWS STS endpoint**

```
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

**Ví dụ VPC endpoint policy – Lambda endpoint**

```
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

| Endpoint | Ai gọi (Principal) | Action |
| --- | --- | --- |
| Secrets Manager | Execution role của function | `secretsmanager:GetSecretValue` |
| AWS STS | `lambda.amazonaws.com` | `sts:AssumeRole` |
| Lambda | `lambda.amazonaws.com` | `lambda:InvokeFunction` |

Hai chỗ cần sửa nếu bạn chép theo bản gốc:

- Bước 6 ghi Region US East (N. Virginia) nhưng tên endpoint lại là `us-east-2`. N. Virginia là `us-east-1`; hãy chọn endpoint đúng Region của bạn.
- Policy của Secrets Manager viết `arn:aws::iam::…` và `arn:aws::secretsmanager:…`, thừa một dấu `:` sau `aws`. ARN đúng là `arn:aws:iam::123456789012:role/my-role` và `arn:aws:secretsmanager:us-west-2:…`.
