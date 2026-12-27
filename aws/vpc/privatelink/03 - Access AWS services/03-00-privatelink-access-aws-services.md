# Access AWS services through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access AWS services through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-aws-services.html>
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
7. [DNS record IP type](#7-dns-record-ip-type)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn truy cập một dịch vụ AWS bằng một endpoint. Các service endpoint mặc định là interface công khai, nên bạn phải thêm internet gateway vào VPC để lưu lượng đi được từ VPC tới dịch vụ AWS. Nếu cấu hình này không đáp ứng yêu cầu bảo mật mạng của bạn, bạn có thể dùng AWS PrivateLink để kết nối VPC tới các dịch vụ AWS như thể chúng nằm trong VPC của bạn, không cần dùng internet gateway.

Bạn có thể truy cập riêng tư các dịch vụ AWS tích hợp với AWS PrivateLink bằng VPC endpoint. Bạn có thể xây dựng và quản lý mọi tầng của application stack mà không cần dùng internet gateway.

**Giá**

Bạn bị tính phí cho mỗi giờ interface VPC endpoint được provision trong mỗi Availability Zone. Bạn cũng bị tính phí theo mỗi GB dữ liệu được xử lý. Để biết thêm thông tin, xem [AWS PrivateLink Pricing](https://aws.amazon.com/privatelink/pricing/).

**Các chủ đề**

- [Services that integrate](03-01-aws-services-privatelink-support.md)
- [Cross-region enabled AWS services](03-02-aws-services-cross-region-privatelink-support.md)
- [Create an interface endpoint](03-03-create-interface-endpoint.md)
- [Configure an interface endpoint](03-04-interface-endpoints.md)
- [Receive alerts for interface endpoint events](03-05-manage-notifications-endpoint.md)
- [Delete an interface endpoint](03-06-delete-interface-endpoint.md)
- [Gateway endpoints](03-07-00-gateway-endpoints.md)

---

<a id="interface-endpoint-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể truy cập các dịch vụ AWS qua public service endpoint của chúng, hoặc kết nối tới các dịch vụ AWS được hỗ trợ bằng AWS PrivateLink. Phần tổng quan này so sánh hai cách đó.

**Truy cập qua public service endpoint**

Sơ đồ sau cho thấy cách các instance truy cập dịch vụ AWS qua public service endpoint. Lưu lượng tới dịch vụ AWS từ một instance trong public subnet được định tuyến tới internet gateway của VPC rồi tới dịch vụ AWS. Lưu lượng tới dịch vụ AWS từ một instance trong private subnet được định tuyến tới NAT gateway, rồi tới internet gateway của VPC, rồi tới dịch vụ AWS. Dù lưu lượng này đi qua internet gateway, nó không rời khỏi mạng AWS.

![Lưu lượng tới dịch vụ AWS rời VPC qua internet gateway nhưng vẫn nằm trong mạng AWS.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/access-with-igw.png)

**Kết nối qua AWS PrivateLink**

Sơ đồ sau cho thấy cách các instance truy cập dịch vụ AWS qua AWS PrivateLink. Trước hết, bạn tạo một interface VPC endpoint, thứ thiết lập kết nối giữa các subnet trong VPC và một dịch vụ AWS bằng các network interface. Lưu lượng đi tới dịch vụ AWS được phân giải thành địa chỉ IP private của các endpoint network interface bằng DNS, rồi được gửi tới dịch vụ AWS qua kết nối giữa VPC endpoint và dịch vụ AWS.

![Lưu lượng từ một subnet dùng interface VPC endpoint để kết nối tới dịch vụ AWS.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/access-with-privatelink.png)

Dịch vụ AWS tự động chấp nhận các connection request. Dịch vụ không thể khởi tạo request tới tài nguyên qua VPC endpoint.

**💡 Giải thích thêm**

- Cả hai cách đều **không rời mạng AWS**. Khác biệt là cách thứ hai **không cần internet gateway hay NAT gateway** trong VPC.

---

<a id="interface-endpoint-dns-hostnames"></a>

## 2. DNS hostname

**📘 Theo docs AWS**

Hầu hết dịch vụ AWS cung cấp các Regional endpoint công khai, có cú pháp như sau.

```
protocol://service_code.region_code.amazonaws.com
```

Ví dụ, public endpoint của Amazon CloudWatch ở us-east-2 như sau.

```
https://monitoring.us-east-2.amazonaws.com
```

Với AWS PrivateLink, bạn gửi lưu lượng tới dịch vụ bằng các endpoint riêng tư. Khi bạn tạo một interface VPC endpoint, AWS tạo các tên DNS Regional và zonal mà bạn có thể dùng để giao tiếp với dịch vụ AWS từ VPC.

Tên DNS Regional của interface VPC endpoint có cú pháp sau:

```
endpoint_id.service_id.region.vpce.amazonaws.com
```

Các tên DNS zonal có cú pháp sau:

```
endpoint_id-az_name.service_id.region.vpce.amazonaws.com
```

Khi tạo interface VPC endpoint cho một dịch vụ AWS, bạn có thể bật [private DNS](#interface-endpoint-private-dns). Với private DNS, bạn có thể tiếp tục gửi request tới dịch vụ bằng tên DNS của public endpoint, đồng thời tận dụng kết nối riêng tư qua interface VPC endpoint. Để biết thêm thông tin, xem [Phân giải DNS](#interface-endpoint-dns-resolution).

Lệnh [describe-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoints.html) sau hiển thị các mục DNS của một interface endpoint.

```
aws ec2 describe-vpc-endpoints --vpc-endpoint-id vpce-099deb00b40f00e22 --query VpcEndpoints[*].DnsEntries
```

Dưới đây là output ví dụ của một interface endpoint cho Amazon CloudWatch có bật private DNS name. Mục đầu tiên là private Regional endpoint. Ba mục tiếp theo là các private zonal endpoint. Mục cuối cùng đến từ private hosted zone ẩn, phân giải các request tới public endpoint thành địa chỉ IP private của các endpoint network interface.

```json
[
    [
        {
            "DnsName": "vpce-099deb00b40f00e22-lj2wisx3.monitoring.us-east-2.vpce.amazonaws.com",
            "HostedZoneId": "ZC8PG0KIFKBRI"
        },
        {
            "DnsName": "vpce-099deb00b40f00e22-lj2wisx3-us-east-2c.monitoring.us-east-2.vpce.amazonaws.com",
            "HostedZoneId": "ZC8PG0KIFKBRI"
        },
        {
            "DnsName": "vpce-099deb00b40f00e22-lj2wisx3-us-east-2a.monitoring.us-east-2.vpce.amazonaws.com",
            "HostedZoneId": "ZC8PG0KIFKBRI"
        },
        {
            "DnsName": "vpce-099deb00b40f00e22-lj2wisx3-us-east-2b.monitoring.us-east-2.vpce.amazonaws.com",
            "HostedZoneId": "ZC8PG0KIFKBRI"
        },
        {
            "DnsName": "monitoring.us-east-2.amazonaws.com",
            "HostedZoneId": "Z06320943MMOWYG6MAVL9"
        }
    ]
]
```

---

<a id="interface-endpoint-dns-resolution"></a>

## 3. Phân giải DNS

**📘 Theo docs AWS**

Các DNS record AWS tạo cho interface VPC endpoint là công khai. Vì vậy, các tên DNS này phân giải được công khai. Tuy nhiên, DNS request từ ngoài VPC vẫn trả về địa chỉ IP private của các endpoint network interface, nên không thể dùng các địa chỉ IP này để truy cập endpoint service trừ khi bạn có quyền truy cập VPC.

---

<a id="interface-endpoint-private-dns"></a>

## 4. Private DNS

**📘 Theo docs AWS**

Nếu bạn bật private DNS cho interface VPC endpoint, và VPC của bạn bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating), AWS tạo cho bạn một private hosted zone ẩn do AWS quản lý. Hosted zone này chứa một record set cho tên DNS mặc định của dịch vụ, phân giải nó thành địa chỉ IP private của các endpoint network interface trong VPC. Vì vậy, nếu bạn có các ứng dụng đang gửi request tới dịch vụ AWS bằng Regional endpoint công khai, các request đó giờ sẽ đi qua endpoint network interface mà bạn không phải thay đổi gì ở ứng dụng.

AWS khuyến nghị bật private DNS name cho các VPC endpoint của dịch vụ AWS. Điều này đảm bảo các request dùng public service endpoint, chẳng hạn request gửi qua AWS SDK, được phân giải tới VPC endpoint của bạn.

Amazon cung cấp một DNS server cho VPC của bạn, gọi là [Route 53 Resolver](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver.html). Route 53 Resolver tự động phân giải các tên miền cục bộ của VPC và các record trong private hosted zone. Tuy nhiên, bạn không dùng được Route 53 Resolver từ bên ngoài VPC. Nếu muốn truy cập VPC endpoint từ mạng on-premises, bạn có thể dùng Route 53 Resolver endpoint và Resolver rule. Để biết thêm thông tin, xem [Integrating AWS Transit Gateway with AWS PrivateLink and Amazon Route 53 Resolver](https://aws.amazon.com/blogs/networking-and-content-delivery/integrating-aws-transit-gateway-with-aws-privatelink-and-amazon-route-53-resolver/).

**💡 Giải thích thêm**

- Private DNS cho phép **giữ nguyên code**: ứng dụng vẫn gọi tên miền công khai quen thuộc, còn DNS trong VPC trả về IP private của endpoint.

---

<a id="aws-service-subnets-zones"></a>

## 5. Subnet và Availability Zone

**📘 Theo docs AWS**

Bạn có thể cấu hình VPC endpoint với một subnet cho mỗi Availability Zone. AWS tạo một endpoint network interface cho VPC endpoint trong subnet của bạn. AWS gán địa chỉ IP cho mỗi endpoint network interface từ subnet của nó, dựa trên [IP address type](#aws-service-ip-address-type) của VPC endpoint. Địa chỉ IP của một endpoint network interface sẽ không đổi trong suốt vòng đời của VPC endpoint.

Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị như sau:

- Cấu hình ít nhất hai Availability Zone cho mỗi VPC endpoint, và triển khai các tài nguyên AWS cần truy cập dịch vụ AWS trong các Availability Zone này.
- Cấu hình private DNS name cho VPC endpoint.
- Truy cập dịch vụ AWS bằng tên DNS Regional của nó, còn gọi là public endpoint.

Sơ đồ sau cho thấy một VPC endpoint cho Amazon CloudWatch có một endpoint network interface trong một Availability Zone duy nhất. Khi bất kỳ tài nguyên nào trong bất kỳ subnet nào của VPC truy cập Amazon CloudWatch bằng public endpoint của nó, AWS phân giải lưu lượng thành địa chỉ IP của endpoint network interface. Điều này bao gồm cả lưu lượng từ các subnet ở Availability Zone khác. Tuy nhiên, nếu Availability Zone 1 gặp sự cố, các tài nguyên ở Availability Zone 2 mất quyền truy cập Amazon CloudWatch.

![Interface VPC endpoint cho Amazon CloudWatch được bật cho một Availability Zone duy nhất.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/interface-endpoint-single-az.png)

Sơ đồ sau cho thấy một VPC endpoint cho Amazon CloudWatch có endpoint network interface ở hai Availability Zone. Khi bất kỳ tài nguyên nào trong bất kỳ subnet nào của VPC truy cập Amazon CloudWatch bằng public endpoint của nó, AWS chọn một endpoint network interface khỏe mạnh, dùng thuật toán round robin để luân phiên giữa chúng. Sau đó AWS phân giải lưu lượng thành địa chỉ IP của endpoint network interface được chọn.

![Interface VPC endpoint cho Amazon CloudWatch được bật cho nhiều Availability Zone.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/interface-endpoint-multi-az.png)

Nếu phù hợp hơn với use case của bạn, bạn có thể gửi lưu lượng từ tài nguyên tới dịch vụ AWS bằng endpoint network interface trong cùng Availability Zone. Để làm vậy, dùng private zonal endpoint hoặc địa chỉ IP của endpoint network interface.

![Interface VPC endpoint có lưu lượng dùng các private zonal endpoint.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/interface-endpoint-multi-az-zonal.png)

**💡 Giải thích thêm**

- **Một AZ**: chạy được cho cả VPC, nhưng AZ đó hỏng là mọi AZ khác cũng mất đường.
- **Nhiều AZ + tên Regional**: AWS luân phiên giữa các interface khỏe mạnh.
- **Nhiều AZ + tên zonal**: lưu lượng ở lại trong cùng AZ, do bạn tự chọn.

---

<a id="aws-service-ip-address-type"></a>

## 6. IP address type

**📘 Theo docs AWS**

Các dịch vụ AWS có thể hỗ trợ IPv6 qua private endpoint ngay cả khi chúng không hỗ trợ IPv6 qua public endpoint. Endpoint hỗ trợ IPv6 có thể trả lời DNS query bằng AAAA record.

**Yêu cầu để bật IPv6 cho interface endpoint**

- Dịch vụ AWS phải cung cấp service endpoint của mình qua IPv6. Để biết thêm thông tin, xem [View IPv6 support](03-01-aws-services-privatelink-support.md#vpce-ipv6-support).
- IP address type của interface endpoint phải tương thích với các subnet của interface endpoint, như mô tả sau:
  - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4.
  - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
  - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.

Nếu một interface VPC endpoint hỗ trợ IPv4, các endpoint network interface có địa chỉ IPv4. Nếu một interface VPC endpoint hỗ trợ IPv6, các endpoint network interface có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Nếu bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.

---

<a id="aws-services-dns-record-ip-type"></a>

## 7. DNS record IP type

**📘 Theo docs AWS**

Tùy theo IP address type, khi bạn gọi một VPC endpoint, dịch vụ AWS có thể trả về A record, AAAA record, hoặc cả A và AAAA record. Bạn có thể tùy chỉnh loại record mà dịch vụ AWS trả về bằng cách sửa DNS record IP type. Bảng sau cho thấy các DNS record IP type được hỗ trợ và loại record được trả về:

| DNS record IP type | Loại record trả về |
| --- | --- |
| IPv4 | A |
| IPv6 | AAAA |
| Dualstack | A và AAAA |

Mặc định, loại DNS record giống với IP address type. Bạn có thể chọn DNS record IP type khác, nhưng phải dùng một IP address type tương thích cho endpoint service. Bảng sau cho thấy các DNS record IP type được hỗ trợ cho từng IP address type của interface endpoint:

| IP address type | DNS record IP type được hỗ trợ |
| --- | --- |
| IPv4 | IPv4 |
| IPv6 | IPv6 |
| Dualstack | Dualstack\*, IPv4, IPv6, service-defined |

\* Là DNS record IP type mặc định.

DNS record IP type dạng service-defined trả về DNS record dựa trên service endpoint mà bạn gọi. Nếu dùng DNS record IP type dạng service-defined, hãy đảm bảo dịch vụ của bạn xử lý được các lời gọi khác nhau từ service endpoint. Để xem các DNS record mà interface endpoint hỗ trợ, xem các tên DNS của VPC endpoint trong AWS Management Console, hoặc dùng [DescribeVpcEndpoints](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeVpcEndpoints.html).

Hành vi của DNS record IP type khác đi với gateway endpoint. Để biết thêm thông tin, xem [DNS record IP type for gateway endpoints](03-07-00-gateway-endpoints.md#gateway-endpoint-dns-record-ip-type).

**💡 Giải thích thêm**

- Nhắc lại: **A record** trả về địa chỉ IPv4, **AAAA record** trả về địa chỉ IPv6. "Dualstack" nghĩa là có cả hai.
