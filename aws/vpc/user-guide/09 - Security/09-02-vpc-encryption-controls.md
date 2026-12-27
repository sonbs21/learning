# Enforce VPC encryption in transit

> Nguồn: **Amazon VPC User Guide — Enforce VPC encryption in transit**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-encryption-controls.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các mode của Encryption Controls](#1-các-mode-của-encryption-controls)
2. [Giám sát trạng thái mã hóa của các luồng traffic](#2-giám-sát-trạng-thái-mã-hóa-của-các-luồng-traffic)
3. [Exclusion của VPC Encryption Controls](#3-exclusion-của-vpc-encryption-controls)
4. [Quy trình triển khai](#4-quy-trình-triển-khai)
5. [Các trạng thái của VPC Encryption Controls](#5-các-trạng-thái-của-vpc-encryption-controls)
6. [Hỗ trợ và tương thích của các dịch vụ AWS](#6-hỗ-trợ-và-tương-thích-của-các-dịch-vụ-aws)
7. [Giá](#7-giá)
8. [Tham chiếu lệnh AWS CLI](#8-tham-chiếu-lệnh-aws-cli)
9. [Tài nguyên bổ sung](#9-tài-nguyên-bổ-sung)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

VPC Encryption Controls là một tính năng bảo mật và tuân thủ, cho bạn quyền kiểm soát tập trung, có thẩm quyền để giám sát trạng thái mã hóa của các luồng traffic, giúp xác định các tài nguyên cho phép giao tiếp cleartext, và sau cùng cung cấp cơ chế để bắt buộc mã hóa khi truyền (encryption in transit) trong và giữa các VPC trong một Region.

VPC Encryption Controls dùng cả mã hóa ở tầng ứng dụng và khả năng mã hóa khi truyền có sẵn của phần cứng AWS Nitro System để đảm bảo việc bắt buộc mã hóa. Tính năng này cũng mở rộng mã hóa ở tầng phần cứng ra ngoài các Nitro instance hiện đại, tới các dịch vụ AWS khác gồm Fargate, Application Load Balancer, Transit Gateway và nhiều dịch vụ khác.

Tính năng này dành cho bất kỳ ai muốn thấy và kiểm soát được trạng thái mã hóa của toàn bộ traffic. Nó đặc biệt hữu ích trong các ngành mà mã hóa dữ liệu là tối quan trọng để đáp ứng các tiêu chuẩn tuân thủ như HIPAA, FedRamp và PCI DSS. Quản trị viên bảo mật và cloud architect có thể dùng nó để thực thi tập trung các chính sách mã hóa khi truyền trên toàn môi trường AWS.

Tính năng này có thể dùng ở hai mode: monitor mode và enforce mode.

---

<a id="encryption-controls-modes"></a>

## 1. Các mode của Encryption Controls

**📘 Theo docs AWS**

**Monitor mode**

Ở monitor mode, Encryption Controls cho bạn thấy trạng thái mã hóa của các luồng traffic giữa tài nguyên AWS trong và giữa các VPC. Nó cũng giúp xác định các tài nguyên VPC không bắt buộc mã hóa khi truyền. Bạn có thể cấu hình VPC flow log để xuất field bổ sung `encryption-status`, cho biết traffic có được mã hóa hay không. Bạn cũng có thể dùng console hoặc lệnh `GetVpcResourcesBlockingEncryptionEnforcement` để xác định các tài nguyên không bắt buộc mã hóa khi truyền.

> **Lưu ý**
>
> Các VPC đang có chỉ có thể được bật ở Monitor Mode trước. Điều này cho bạn thấy các tài nguyên đang hoặc có thể cho phép cleartext traffic. Bạn chỉ có thể bật enforce mode trên VPC khi các tài nguyên này bắt đầu bắt buộc mã hóa (hoặc bạn tạo exclusion cho chúng).

**Enforce mode**

Ở enforce mode, VPC Encryption Controls ngăn bạn dùng mọi tính năng hoặc dịch vụ cho phép traffic không mã hóa trong ranh giới VPC. Bạn không thể bật Encryption Controls trực tiếp ở enforce mode trên các VPC đang có. Trước tiên bạn phải bật Encryption Controls ở monitor mode, xác định và sửa các tài nguyên không tuân thủ để chúng bắt buộc mã hóa khi truyền, rồi bật enforce mode. Tuy nhiên, bạn có thể bật Encryption Controls ở enforce mode cho VPC mới ngay khi tạo.

Khi được bật, enforce mode ngăn bạn tạo hoặc gắn các tài nguyên VPC không mã hóa, chẳng hạn EC2 instance cũ không hỗ trợ mã hóa có sẵn, hoặc internet gateway, v.v. Nếu muốn chạy một tài nguyên không tuân thủ trong VPC bắt buộc mã hóa, bạn phải tạo một exclusion cho tài nguyên đó.

**💡 Giải thích thêm**

- **Monitor** = chỉ quan sát, không chặn gì. **Enforce** = chặn thật.
- VPC đang có: monitor → sửa tài nguyên hoặc tạo exclusion → enforce. VPC mới: bật enforce ngay được.

---

<a id="monitoring-encryption-status"></a>

## 2. Giám sát trạng thái mã hóa của các luồng traffic

**📘 Theo docs AWS**

Bạn có thể kiểm tra trạng thái mã hóa của các luồng traffic trong VPC bằng field `encryption-status` trong VPC Flow Logs. Field này có thể có các giá trị sau:

- `0` = không mã hóa
- `1` = nitro-encrypted (do VPC Encryption Controls quản lý)
- `2` = application-encrypted
  - các luồng trên TCP port 443 cho interface endpoint tới dịch vụ AWS <sup>\*</sup>
  - các luồng trên TCP port 443 cho gateway endpoint <sup>\*</sup>
  - các luồng tới Redshift cluster đã mã hóa qua VPC endpoint <sup>\*\*</sup>
- `3` = mã hóa cả nitro VÀ ở tầng ứng dụng
- `(-)` = Không rõ trạng thái mã hóa, hoặc VPC encryption controls đang tắt

**Lưu ý:**

<sup>\*</sup> Với interface endpoint và gateway endpoint, AWS không xem dữ liệu gói tin để xác định trạng thái mã hóa, mà dựa vào cổng được dùng để giả định trạng thái mã hóa.

<sup>\*\*</sup> Với các AWS managed endpoint đã nêu, AWS xác định trạng thái mã hóa dựa trên yêu cầu TLS trong cấu hình dịch vụ.

**Giới hạn của VPC Flow Log**

- Để bật flow log cho VPC Encryption Controls, bạn cần tự tạo flow log mới có field encryption-status. Field encryption-status không được tự động thêm vào các flow log đang có.
- Nên thêm các field ${traffic-path} và ${flow-direction} vào flow log để có thông tin chi tiết hơn.

  Ví dụ:

  ```
  aws ec2 create-flow-logs \
  --resource-type VPC \
  --resource-ids vpc-12345678901234567 \
  --traffic-type ALL \
  --log-group-name my-flow-logs \
  --deliver-logs-permission-arn arn:aws:iam::123456789101:role/publishFlowLogs
  --log-format '${encryption-status} ${srcaddr} ${dstaddr} ${srcport} ${dstport} ${protocol} ${traffic-path} ${flow-direction} ${reject-reason}'
  ```

**💡 Giải thích thêm**

- Lệnh mẫu của AWS thiếu dấu `\` ở cuối dòng `--deliver-logs-permission-arn …`. Copy nguyên văn thì dòng `--log-format` sẽ bị shell coi là một lệnh riêng, nên hãy thêm `\` vào.

---

<a id="vpc-encryption-controls-exclusions"></a>

## 3. Exclusion của VPC Encryption Controls

**📘 Theo docs AWS**

Enforce mode của VPC encryption controls yêu cầu mọi tài nguyên trong VPC phải bắt buộc mã hóa. Điều này đảm bảo mã hóa bên trong AWS trong một Region. Tuy nhiên, bạn có thể có các tài nguyên như internet gateway, NAT gateway hoặc virtual private gateway cho phép kết nối ra ngoài mạng của AWS, nơi bạn chịu trách nhiệm cấu hình và duy trì mã hóa end-to-end. Để chạy các tài nguyên này trong VPC bắt buộc mã hóa, bạn có thể tạo resource exclusion. Một exclusion tạo ra một ngoại lệ có thể kiểm toán cho các tài nguyên mà khách hàng chịu trách nhiệm duy trì mã hóa (thường ở tầng ứng dụng).

Chỉ có 10 exclusion được hỗ trợ cho VPC Encryption Controls. Nếu có các tài nguyên này trong VPC và muốn chuyển sang enforce mode, bạn phải thêm các exclusion này khi chuyển từ monitor sang enforce mode. Không loại trừ được tài nguyên nào khác. Bạn có thể chuyển VPC sang enforce mode bằng cách tạo exclusion cho các tài nguyên này. Bạn chịu trách nhiệm mã hóa các luồng traffic tới và từ các tài nguyên này.

- Internet Gateway
- NAT Gateway
- Egress-only Internet Gateway
- VPC Peering connection tới các VPC không bắt buộc mã hóa (xem phần hỗ trợ VPC peering để biết các tình huống chi tiết)
- Virtual Private Gateway
- Lambda function trong VPC
- VPC Lattice
- Elastic File System
- AWS Global Accelerator
- Amazon API Gateway V2 (không hỗ trợ API Gateway V1)

---

<a id="implementation-workflow"></a>

## 4. Quy trình triển khai

**📘 Theo docs AWS**

1. **Bật giám sát** - Tạo VPC encryption control ở monitor mode
1. **Phân tích traffic** - Xem Flow Logs để giám sát trạng thái mã hóa của luồng traffic
1. **Phân tích tài nguyên** - Dùng console hoặc lệnh `GetVpcResourcesBlockingEncryptionEnforcement` để xác định các tài nguyên không bắt buộc mã hóa khi truyền.
1. **Chuẩn bị [Tùy chọn]** - Lập kế hoạch di chuyển tài nguyên và các exclusion cần thiết nếu muốn bật enforce mode
1. **Bắt buộc [Tùy chọn]** - Chuyển sang enforce mode với các exclusion cần thiết đã cấu hình
1. **Kiểm toán** - Giám sát tuân thủ liên tục qua Flow Logs

Để xem hướng dẫn thiết lập chi tiết, xem bài blog [Introducing VPC encryption controls: enforce encryption in transit within and across VPCs in a region](https://aws.amazon.com/blogs/aws/introducing-vpc-encryption-controls-enforce-encryption-in-transit-within-and-across-vpcs-in-a-region).

---

<a id="vpc-encryption-controls-states"></a>

## 5. Các trạng thái của VPC Encryption Controls

**📘 Theo docs AWS**

VPC Encryption controls có thể có một trong các trạng thái sau:

**creating**

VPC encryption controls đang được tạo trên VPC.

**modify-in-progress**

VPC Encryption controls đang được sửa trên VPC

**deleting**

VPC Encryption controls đang được xóa trên VPC

**available**

VPC Encryption controls đã triển khai thành công monitor mode hoặc enforce mode trên VPC

---

<a id="aws-service-support-compatibility"></a>

## 6. Hỗ trợ và tương thích của các dịch vụ AWS

**📘 Theo docs AWS**

Để tuân thủ mã hóa, một tài nguyên phải luôn bắt buộc mã hóa khi truyền, ở tầng phần cứng hoặc tầng ứng dụng. Với đa số tài nguyên, bạn không cần làm gì.

<a id="services-automatic-compliance"></a>

### 6.1. Các dịch vụ tự động tuân thủ

Đa số dịch vụ AWS được PrivateLink hỗ trợ, gồm cả Cross-Region PrivateLink, sẽ nhận traffic được mã hóa ở tầng ứng dụng. Bạn không cần thay đổi gì với các tài nguyên này. AWS tự động loại bỏ mọi traffic không được mã hóa ở tầng ứng dụng. Một số ngoại lệ gồm Redshift cluster (cả provisioned và serverless, bạn cần tự di chuyển các tài nguyên bên dưới).

<a id="resources-migrate-automatically"></a>

### 6.2. Các tài nguyên tự động di chuyển

Network Load Balancer, Application Load Balancer, Fargate cluster và EKS Control Plane sẽ tự động di chuyển sang phần cứng hỗ trợ sẵn mã hóa khi bạn bật monitor mode. Bạn không cần sửa các tài nguyên này. AWS tự động xử lý việc di chuyển.

<a id="resources-requiring-manual-migration"></a>

### 6.3. Các tài nguyên cần tự di chuyển

Một số tài nguyên và dịch vụ VPC yêu cầu bạn chọn instance type bên dưới. Mọi EC2 instance hiện đại đều hỗ trợ mã hóa khi truyền. Bạn không cần thay đổi gì nếu các dịch vụ đã dùng EC2 instance hiện đại. Bạn có thể dùng console hoặc lệnh GetVpcResourcesBlockingEncryptionEnforcement để biết có dịch vụ nào đang dùng instance cũ không. Nếu tìm thấy các tài nguyên như vậy, bạn phải nâng cấp chúng lên một EC2 instance hiện đại hỗ trợ mã hóa sẵn có của phần cứng Nitro System. Các dịch vụ này gồm EC2 instance, Auto Scaling Group, RDS (mọi Database và Document-DB), Elasticache Provisioned, Amazon Redshift Provisioned Cluster, EKS, ECS-EC2, OpenSearch Provisioned và EMR.

**Các tài nguyên tương thích:**

Các tài nguyên sau tương thích với VPC Encryption Controls:

- [EC2 instance chạy trên Nitro](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/data-protection.html#encryption-transit)
- Network Load Balancer (có giới hạn)
- Application Load Balancer
- AWS Fargate cluster
- Amazon Elastic Kubernetes Service (EKS)
- Amazon EC2 Auto Scaling Group
- Amazon Relational Database Service (RDS - mọi Database)
- Amazon ElastiCache node-based cluster
- Amazon Redshift Provisioned và Serverless Cluster
- Amazon Elastic Container Service (ECS) - EC2 container instance
- Amazon OpenSearch Service
- Amazon Elastic MapReduce (EMR)
- Amazon Managed Streaming for Apache Kafka (Amazon MSK)
- VPC Encryption controls bắt buộc mã hóa ở tầng ứng dụng cho mọi dịch vụ AWS được truy cập qua PrivateLink. Mọi traffic không được mã hóa ở tầng ứng dụng bị loại bỏ bởi các PrivateLink endpoint đặt trong VPC có Encryption controls ở enforce mode

<a id="service-specific-limitations"></a>

### 6.4. Giới hạn riêng của từng dịch vụ

**Giới hạn của Network Load Balancer**

Cấu hình TLS: Bạn không thể dùng TLS listener để chuyển việc mã hóa và giải mã cho load balancer khi bắt buộc Encryption Controls trên VPC chứa nó. Tuy nhiên, bạn có thể cấu hình các target để thực hiện mã hóa và giải mã TLS.

**Redshift Provisioned và Serverless**

Khách hàng không thể chuyển sang Enforce mode trên VPC đang có cluster / endpoint. Để dùng VPC Encryption Controls với Redshift, bạn phải khôi phục cluster hoặc namespace từ snapshot. Với Provisioned Cluster, tạo snapshot của Redshift cluster đang có rồi khôi phục từ snapshot bằng thao tác restore from cluster snapshot. Với Serverless, tạo snapshot của namespace đang có rồi khôi phục từ snapshot bằng thao tác restore from snapshot trên serverless workgroup. Lưu ý rằng không thể bật VPC Encryption Controls trên cluster hoặc namespace đang có nếu không thực hiện quá trình snapshot và khôi phục. Xem [Amazon Redshift documentation](https://docs.aws.amazon.com/redshift/latest/mgmt/welcome.html) để biết cách tạo snapshot.

**Amazon MSK (Managed streaming for Apache Kafka)**

Chức năng này được hỗ trợ ở các cluster mới dùng 4.1 trong VPC riêng của chúng. Các bước sau giúp bạn dùng VPC Encryption với MSK.

- Khách hàng bật VPC Encryption trên một VPC không có MSK cluster nào khác
- Khách hàng tạo cluster với Kafka version 4.1 và instance type là M7g

**Gateway Load Balancer và AWS Network Firewall**

Gateway Load Balancer và AWS Network Firewall không được hỗ trợ với VPC ở enforce mode. Nếu có các tài nguyên này trong VPC, bạn phải chạy VPC ở monitor mode.

<a id="efs-encryption-compliance"></a>

### 6.5. Tuân thủ mã hóa của Elastic File System (EFS)

Elastic File System (EFS) có thể được làm cho tuân thủ mã hóa đối với VPC Encryption Controls, thay vì chỉ dựa vào EFS exclusion. EFS exclusion vẫn có sẵn và không đổi để tương thích ngược, nên việc làm EFS tuân thủ là một hành động bạn chủ động chọn.

- Nếu không muốn làm EFS tuân thủ, tiếp tục dùng EFS exclusion. Không cần làm gì.
- Để làm EFS tuân thủ, gắn vào EFS file system một file system policy từ chối mọi truy cập khi kết nối không dùng TLS (xem policy mẫu ở dưới).

Cách làm EFS tuân thủ phụ thuộc vào mode hiện tại của bạn:

- Monitor mode – Khi VPC đang ở monitor mode, gắn EFS policy để file system tuân thủ, rồi chuyển VPC sang enforce mode.
- Đã ở enforce mode với EFS exclusion – Hoàn thành các bước làm EFS tuân thủ bằng cách gắn policy vào các EFS file system. Khi EFS đã tuân thủ, bạn có thể tắt EFS exclusion, kể cả khi VPC vẫn ở enforce mode.
- EFS file system mới – Trước khi mount một EFS file system mới trong VPC bắt buộc mã hóa, file system policy phải có sẵn.

File system policy mẫu sau từ chối mọi truy cập EFS không được mã hóa khi truyền:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Deny",
      "Principal": "*",
      "Action": "elasticfilesystem:*",
      "Resource": "*",
      "Condition": {
        "Bool": {
          "aws:SecureTransport": "false"
        }
      }
    }
  ]
}
```

<a id="regional-zone-limitations"></a>

### 6.6. Giới hạn về Region và zone

- **Local Zone subnet**: Không được hỗ trợ ở enforce mode - phải xóa khỏi VPC

<a id="vpc-peering-support"></a>

### 6.7. Hỗ trợ VPC peering

Để đảm bảo mã hóa khi truyền với VPC peering giữa hai VPC, hai VPC phải nằm trong cùng Region và đã bật encryption controls ở enforce mode mà không có exclusion nào. Bạn phải tạo peering exclusion nếu muốn peer một VPC bắt buộc mã hóa với một VPC khác nằm ở Region khác hoặc không bật encryption controls ở enforce mode (không có exclusion).

Nếu hai VPC đang ở enforce mode và peer với nhau, bạn không thể đổi mode từ enforce sang monitor. Bạn phải tạo peering exclusion trước, rồi mới sửa mode của VPC Encryption Controls sang monitor.

<a id="transit-gateway-encryption-support"></a>

### 6.8. Hỗ trợ mã hóa của Transit Gateway

Bạn phải chủ động bật hỗ trợ mã hóa trên Transit Gateway để mã hóa traffic giữa các VPC đã bật encryption controls. Việc bật mã hóa trên Transit Gateway đang có không làm gián đoạn các luồng traffic hiện có, và việc di chuyển các VPC attachment sang các làn được mã hóa diễn ra liền mạch và tự động. Traffic giữa hai VPC ở enforce mode (không có exclusion) qua Transit Gateway đi hoàn toàn trên các làn được mã hóa 100%. Mã hóa trên Transit Gateway cũng cho phép bạn kết nối hai VPC ở các mode Encryption Controls khác nhau. Bạn nên dùng nó khi muốn bắt buộc encryption controls trong một VPC được kết nối với một VPC không bắt buộc mã hóa. Trong tình huống đó, toàn bộ traffic bên trong VPC bắt buộc mã hóa, gồm cả traffic giữa các VPC, được mã hóa. Traffic giữa các VPC được mã hóa giữa các tài nguyên trong VPC bắt buộc mã hóa và Transit Gateway. Sau đó, việc mã hóa phụ thuộc vào các tài nguyên mà traffic đi tới trong VPC không bắt buộc, và không được đảm bảo là có mã hóa (vì VPC đó không ở enforce mode). Mọi VPC phải nằm trong cùng Region (xem chi tiết [tại đây](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-encryption-support.html)).

![Luồng traffic giữa các VPC có trạng thái encryption controls khác nhau.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-enc-control-arch.png)

- Trong sơ đồ này, VPC 1, VPC 2 và VPC 3 có encryption controls ở enforce mode, và được kết nối với VPC 4 có Encryption Controls chạy ở monitor mode.
- Mọi traffic giữa VPC 1, VPC 2 và VPC 3 sẽ được mã hóa.
- Cụ thể hơn, mọi traffic giữa một tài nguyên trong VPC 1 và một tài nguyên trong VPC 4 được mã hóa cho tới Transit Gateway, bằng mã hóa của phần cứng Nitro System. Sau đó, trạng thái mã hóa phụ thuộc vào tài nguyên trong VPC 4 và không được đảm bảo là có mã hóa.

Để biết thêm chi tiết về hỗ trợ mã hóa của Transit Gateway, xem [tài liệu transit gateway](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-encryption-support.html).

<a id="account-level-encryption-controls"></a>

### 6.9. Bật VPC Encryption Controls ở cấp tài khoản

VPC Encryption Controls ở cấp tài khoản cho phép bạn đặt encryption control mode và các resource exclusion áp dụng cho mọi VPC trong tài khoản. Nhờ đó bạn quản lý tập trung các chính sách mã hóa mà không cần cấu hình từng VPC riêng lẻ.

Encryption controls ở cấp tài khoản hỗ trợ cùng mười resource exclusion như ở cấp VPC: Internet Gateway, NAT Gateway, Egress-only Internet Gateway, VPC Peering, Virtual Private Gateway, Lambda, VPC Lattice, Elastic File System, AWS Global Accelerator và Amazon API Gateway V2.

<a id="account-encryption-controls-modes"></a>

#### Các mode của Encryption Controls ở cấp tài khoản

Bạn có thể đặt các mode sau ở cấp tài khoản:

**Unmanaged**

VPC Encryption Controls giữ nguyên mode hiện tại và có thể được quản lý ở cấp VPC.

**Attempt Monitor**

Cố chuyển mọi VPC trong tài khoản sang monitor mode. Xác định các tài nguyên không mã hóa mà không chặn việc tạo.

**Attempt Enforce**

Cố chuyển mọi VPC trong tài khoản sang enforce mode. Chặn việc tạo các tài nguyên không mã hóa.

<a id="account-encryption-controls-states"></a>

#### Các trạng thái của Encryption Controls ở cấp tài khoản

VPC Encryption Controls ở cấp tài khoản có thể có một trong các trạng thái sau:

**default-state**

VPC Encryption Control ở cấp tài khoản chưa được bật.

**transitions-in-progress**

Các VPC trong tài khoản đang được chuyển sang mode đã chỉ định.

**transitions-partially-successful**

Một hoặc nhiều VPC không chuyển được sang mode mong đợi.

**transitions-successful**

Mọi VPC đã chuyển thành công sang mode mong đợi.

**transitions-failed**

Mọi VPC đều không chuyển được sang mode mong đợi.

<a id="organization-level-encryption-controls"></a>

### 6.10. Bật VPC Encryption Controls ở cấp tổ chức

Nếu dùng AWS Organizations để quản lý các tài khoản trong tổ chức, bạn có thể dùng [AWS Organizations declarative policy](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_declarative_policies.html) để bắt buộc VPC Encryption Controls trên các tài khoản trong tổ chức. Để biết thêm về declarative policy của VPC Encryption Controls, xem [Supported declarative policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_ec2_syntax.html#declarative-policy-vpc-block-public-access) trong AWS Organizations User Guide.

---

<a id="pricing"></a>

## 7. Giá

**📘 Theo docs AWS**

Để biết thông tin về giá, xem [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

---

<a id="cli-commands-reference"></a>

## 8. Tham chiếu lệnh AWS CLI

**📘 Theo docs AWS**

<a id="setup-configuration"></a>

### 8.1. Thiết lập và cấu hình

- [aws ec2 create-vpc-encryption-control](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-encryption-control.html)
- [aws ec2 modify-vpc-encryption-control](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-encryption-control.html)
- [aws ec2 modify-account-vpc-encryption-control](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-account-vpc-encryption-control.html)
- [aws ec2 describe-account-vpc-encryption-control](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-account-vpc-encryption-control.html)
- [aws ec2 tgw modify-transit-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-transit-gateway.html)

<a id="monitoring-troubleshooting"></a>

### 8.2. Giám sát và xử lý sự cố

- [aws ec2 describe-vpc-encryption-controls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-encryption-controls.html)
- [aws ec2 get-vpc-resources-blocking-encryption-enforcement](https://docs.aws.amazon.com/cli/latest/reference/ec2/get-vpc-resources-blocking-encryption-enforcement.html)
- [aws ec2 create-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-flow-logs.html)
- [aws ec2 describe-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-flow-logs.html)
- [aws logs query](https://docs.aws.amazon.com/cli/latest/reference/logs/query.html)

<a id="cleanup"></a>

### 8.3. Dọn dẹp

- [aws ec2 delete-vpc-encryption-control](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-encryption-control.html)

---

<a id="additional-resources"></a>

## 9. Tài nguyên bổ sung

**📘 Theo docs AWS**

Để xem hướng dẫn thiết lập chi tiết, xem bài blog [Introducing VPC encryption controls: enforce encryption in transit within and across VPCs in a region](https://aws.amazon.com/blogs/aws/introducing-vpc-encryption-controls-enforce-encryption-in-transit-within-and-across-vpcs-in-a-region).

Để biết thông tin API chi tiết hơn, xem [EC2 API Reference Guide](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/Welcome.html).
