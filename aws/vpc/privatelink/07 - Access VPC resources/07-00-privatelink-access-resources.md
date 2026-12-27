# Access VPC resources through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access VPC resources through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-resources.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [DNS hostname](#2-dns-hostname)
3. [Phân giải DNS](#3-phân-giải-dns)
4. [Private DNS](#4-private-dns)
5. [Subnet và Availability Zone](#5-subnet-và-availability-zone)
6. [IP address type](#6-ip-address-type)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập riêng tư một tài nguyên VPC ở VPC khác bằng resource VPC endpoint (resource endpoint). Resource endpoint cho phép bạn truy cập riêng tư và an toàn các tài nguyên VPC như database, Amazon EC2 instance, application endpoint, domain-name target, hoặc địa chỉ IP có thể nằm trong private subnet của VPC khác hay trong môi trường on-premises. Nếu không có resource endpoint, bạn phải thêm internet gateway vào VPC, hoặc truy cập tài nguyên bằng một AWS PrivateLink interface endpoint cùng một Network Load Balancer. Resource endpoint không cần [load balancer](https://docs.aws.amazon.com/glossary/latest/reference/glos-chap.html#loadbalancer), nên bạn có thể truy cập trực tiếp tài nguyên VPC. Một tài nguyên VPC được đại diện bằng một resource configuration. Resource configuration được liên kết với một resource gateway.

**Giá**

Khi truy cập tài nguyên bằng resource endpoint, bạn bị tính phí cho mỗi giờ resource VPC endpoint được provision. Bạn cũng bị tính phí theo mỗi GB dữ liệu được xử lý khi truy cập tài nguyên. Để biết thêm thông tin, xem [AWS PrivateLink pricing](https://aws.amazon.com/privatelink/pricing/). Khi bạn cho phép truy cập tài nguyên của mình bằng resource configuration và resource gateway, bạn bị tính phí theo mỗi GB dữ liệu được resource gateway xử lý. Để biết thêm thông tin, xem [Amazon VPC Lattice pricing](https://aws.amazon.com/vpc/lattice/pricing/).

**Các chủ đề**

- [Create a resource endpoint](07-01-use-resource-endpoint.md)
- [Manage resource endpoints](07-02-manage-resource-endpoint.md)

---

<a id="resource-endpoint-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể truy cập các tài nguyên trong tài khoản của mình hoặc những tài nguyên được share với bạn từ tài khoản khác. Để truy cập một tài nguyên, bạn tạo một resource VPC endpoint, thứ thiết lập kết nối giữa các subnet trong VPC của bạn và tài nguyên bằng các network interface. Lưu lượng đi tới tài nguyên được phân giải thành địa chỉ IP private của các network interface của resource endpoint bằng DNS. Sau đó, lưu lượng được gửi tới tài nguyên qua kết nối giữa VPC endpoint và tài nguyên, thông qua resource gateway.

Hình sau cho thấy một resource endpoint trong tài khoản consumer truy cập một tài nguyên thuộc sở hữu của tài khoản khác và được share qua AWS RAM:

![Một resource endpoint trong consumer VPC truy cập một tài nguyên ở VPC khác.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/access-resource-via-endpoint.png)

<a id="resource-endpoint-considerations"></a>

### 1.1. Các lưu ý

- Lưu lượng TCP được hỗ trợ. Lưu lượng UDP không được hỗ trợ.
- Kết nối mạng phải được khởi tạo từ VPC chứa resource endpoint, không phải từ VPC chứa tài nguyên. VPC của tài nguyên không thể khởi tạo kết nối mạng vào endpoint VPC.
- Tài nguyên dựa trên ARN duy nhất được hỗ trợ là tài nguyên Amazon RDS.
- VPC endpoint và resource gateway phải có ít nhất một [Availability Zone](https://docs.aws.amazon.com/glossary/latest/reference/glos-chap.html#AZ) trùng nhau.

**💡 Giải thích thêm**

Đường đi của lưu lượng, không có load balancer nào:

```text
Client → resource endpoint (VPC consumer) → resource gateway (VPC chứa tài nguyên) → tài nguyên
```

---

<a id="resource-endpoint-dns"></a>

## 2. DNS hostname

**📘 Theo docs AWS**

Với AWS PrivateLink, bạn gửi lưu lượng tới tài nguyên bằng các endpoint riêng tư. Khi bạn tạo một resource VPC endpoint, AWS tạo các tên DNS Regional (gọi là default DNS name) mà bạn có thể dùng để giao tiếp với tài nguyên từ VPC và từ on-premises. AWS khuyến nghị dùng DNS thay vì IP của endpoint để kết nối tới tài nguyên. Default DNS name của resource VPC endpoint có cú pháp sau:

```
endpoint_id.rcfgId.randomHash.vpc-lattice-rsc.region.on.aws
```

Khi tạo resource VPC endpoint cho một số resource configuration dùng ARN, bạn có thể bật [private DNS](../03%20-%20Access%20AWS%20services/03-00-privatelink-access-aws-services.md#interface-endpoint-private-dns). Với private DNS, bạn có thể tiếp tục gửi request tới tài nguyên bằng tên DNS mà dịch vụ AWS đã provision cho tài nguyên, đồng thời tận dụng kết nối riêng tư qua resource VPC endpoint. Để biết thêm thông tin, xem [Phân giải DNS](#resource-endpoint-dns-resolution).

Lệnh [describe-vpc-endpoint-associations](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoint-associations.html) sau hiển thị các mục DNS của một resource endpoint.

```
aws ec2 describe-vpc-endpoint-associations --vpc-endpoint-id vpce-123456789abcdefgh --query 'VpcEndpointAssociations[*].*'
```

Dưới đây là output ví dụ của một resource endpoint cho database Amazon RDS có bật private DNS name. Tên DNS đầu tiên là default DNS name. Tên DNS thứ hai đến từ private hosted zone ẩn, phân giải các request tới public endpoint thành địa chỉ IP private của các endpoint network interface.

```json
[
    [
        "vpce-rsc-asc-abcd1234abcd",
        "vpce-123456789abcdefgh",
        "Accessible",
        {
            "DnsName": "vpce-1234567890abcdefg-snra-1234567890abcdefg.rcfg-abcdefgh123456789.4232ccc.vpc-lattice-rsc.us-east-1.on.aws",
            "HostedZoneId": "ABCDEFGH123456789000"
        },
        {
            "DnsName": "database-5-test.cluster-ro-example.us-east-1.rds.amazonaws.com",
            "HostedZoneId": "A1B2CD3E4F5G6H8I91234"
        },
        "arn:aws:vpc-lattice:us-east-1:111122223333:resourceconfiguration/rcfg-1234567890abcdefg",
        "arn:aws:vpc-lattice:us-east-1:111122223333:resourceconfiguration/rcfg-1234567890xyz"
    ]
]
```

---

<a id="resource-endpoint-dns-resolution"></a>

## 3. Phân giải DNS

**📘 Theo docs AWS**

Các DNS record AWS tạo cho resource VPC endpoint là công khai. Vì vậy, các tên DNS này phân giải được công khai. Tuy nhiên, DNS request từ ngoài VPC vẫn trả về địa chỉ IP private của các network interface của resource endpoint. Bạn có thể dùng các tên DNS này để truy cập tài nguyên từ on-premises, miễn là bạn có quyền truy cập VPC chứa resource endpoint, qua VPN hoặc Direct Connect.

---

<a id="resource-endpoint-private-dns"></a>

## 4. Private DNS

**📘 Theo docs AWS**

Nếu bạn bật private DNS cho resource VPC endpoint của một số resource configuration dùng ARN, và VPC của bạn bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating), AWS tạo các private hosted zone ẩn do AWS quản lý cho những resource configuration có tên DNS tùy chỉnh. Hosted zone chứa một record set cho default DNS name của tài nguyên, phân giải nó thành địa chỉ IP private của các network interface của resource endpoint trong VPC.

Amazon cung cấp một DNS server cho VPC của bạn, gọi là [Route 53 Resolver](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver.html). Route 53 Resolver tự động phân giải các tên miền cục bộ của VPC và các record trong private hosted zone. Tuy nhiên, bạn không dùng được Route 53 Resolver từ bên ngoài VPC. Nếu muốn truy cập VPC endpoint từ mạng on-premises, bạn có thể dùng tên DNS tùy chỉnh, hoặc dùng Route 53 Resolver endpoint và Resolver rule. Để biết thêm thông tin, xem [Integrating AWS Transit Gateway with AWS PrivateLink and Amazon Route 53 Resolver](https://aws.amazon.com/blogs/networking-and-content-delivery/integrating-aws-transit-gateway-with-aws-privatelink-and-amazon-route-53-resolver/).

Bạn có thể bật hoặc tắt private DNS, và thay đổi private DNS preference cùng các domain được chỉ định, sau khi tạo endpoint. Thay đổi chỉ áp dụng cho các resource configuration được thêm sau đó. Để biết thêm thông tin, xem [Update an endpoint](07-02-manage-resource-endpoint.md#update-resource-endpoint).

---

<a id="resource-endpoint-subnets-zones"></a>

## 5. Subnet và Availability Zone

**📘 Theo docs AWS**

Bạn có thể cấu hình VPC endpoint với một subnet cho mỗi Availability Zone. AWS tạo một endpoint network interface cho VPC endpoint trong subnet của bạn. AWS gán địa chỉ IP cho mỗi endpoint network interface từ subnet của nó, dựa trên [IP address type](#resource-endpoint-ip-address-type) của VPC endpoint. Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị cấu hình ít nhất hai Availability Zone cho mỗi VPC endpoint.

---

<a id="resource-endpoint-ip-address-type"></a>

## 6. IP address type

**📘 Theo docs AWS**

Resource endpoint có thể hỗ trợ địa chỉ IPv4, IPv6 hoặc dualstack. Endpoint hỗ trợ IPv6 có thể trả lời DNS query bằng AAAA record. IP address type của resource endpoint phải tương thích với các subnet của resource endpoint, như mô tả sau:

- **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4.
- **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
- **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.

Nếu một resource VPC endpoint hỗ trợ IPv4, các endpoint network interface có địa chỉ IPv4. Nếu một resource VPC endpoint hỗ trợ IPv6, các endpoint network interface có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Nếu bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.
