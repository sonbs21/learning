# Access service networks through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access service networks through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-service-networks.html>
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
7. [Giám sát service network endpoint](#7-giám-sát-service-network-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể kết nối riêng tư tới một service network từ VPC bằng service network VPC endpoint (service-network endpoint). Service-network endpoint cho phép bạn truy cập riêng tư và an toàn các tài nguyên và dịch vụ được liên kết với service network. Bằng cách này, bạn có thể truy cập riêng tư nhiều tài nguyên và dịch vụ qua một VPC endpoint duy nhất.

Service network là một tập hợp logic gồm các resource configuration và các VPC Lattice service. Bằng service-network endpoint, bạn có thể kết nối một service network tới VPC, và truy cập riêng tư các tài nguyên và dịch vụ đó từ VPC hoặc từ on-premises. Một service-network endpoint cho phép bạn kết nối tới một service network. Để kết nối tới nhiều service network từ VPC, bạn có thể tạo nhiều service-network endpoint, mỗi cái trỏ tới một service network khác nhau.

Service network được tích hợp với AWS Resource Access Manager (AWS RAM). Bạn có thể share service network của mình với tài khoản khác qua AWS RAM. Khi bạn share một service network với một tài khoản AWS khác, tài khoản đó có thể tạo một service-network endpoint để kết nối tới service network. Bạn có thể share một service network bằng một [resource share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing.html) trong AWS RAM.

Dùng AWS RAM console để xem các resource share mà bạn đã được thêm vào, các service network được share mà bạn truy cập được, và các tài khoản AWS đã share tài nguyên với bạn. Để biết thêm thông tin, xem [Resources shared with you](https://docs.aws.amazon.com/ram/latest/userguide/working-with-shared.html) trong *AWS RAM User Guide*.

**Giá**

Bạn bị tính phí theo giờ cho các resource configuration được liên kết với service network của bạn. Bạn cũng bị tính phí theo mỗi GB dữ liệu được xử lý khi truy cập tài nguyên qua service network VPC endpoint. Bạn không bị tính phí theo giờ cho bản thân service-network VPC endpoint. Để biết thêm thông tin, xem [Amazon VPC Lattice pricing](https://aws.amazon.com/vpc/lattice/pricing/).

**Các chủ đề**

- [Create a service-network endpoint](09-01-access-with-service-network-endpoint.md)
- [Manage service-network endpoints](09-02-manage-sn-endpoint.md)

---

<a id="sn-network-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể tạo service network của riêng mình, hoặc được share một service network từ tài khoản khác. Dù theo cách nào, bạn đều có thể tạo một service-network endpoint để kết nối tới nó từ VPC. Để biết thêm về cách tạo service network và liên kết resource configuration với nó, xem [Amazon VPC Lattice User Guide](https://docs.aws.amazon.com/vpc-lattice/latest/ug/).

Sơ đồ sau cho thấy cách một service-network endpoint trong VPC của bạn truy cập một service network.

![Một service-network endpoint kết nối tới một service network.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/service-network-endpoint.png)

Kết nối mạng chỉ có thể được khởi tạo từ VPC có service-network endpoint tới các tài nguyên và dịch vụ trong service network. VPC chứa các tài nguyên và dịch vụ không thể khởi tạo kết nối mạng vào endpoint VPC.

**💡 Giải thích thêm**

- **Resource endpoint**: 1 endpoint → 1 resource configuration. **Service-network endpoint**: 1 endpoint → 1 service network → **nhiều** tài nguyên và dịch vụ bên trong.

---

<a id="sn-endpoint-dns"></a>

## 2. DNS hostname

**📘 Theo docs AWS**

Với AWS PrivateLink, bạn gửi lưu lượng tới service network bằng các endpoint riêng tư. Khi bạn tạo một service-network VPC endpoint, AWS tạo các tên DNS Regional (gọi là default DNS name) cho từng tài nguyên và dịch vụ, mà bạn có thể dùng để giao tiếp với tài nguyên và dịch vụ đó từ VPC và từ on-premises. Các địa chỉ IP gắn với endpoint có thể thay đổi. AWS khuyến nghị dùng DNS thay vì IP của endpoint để kết nối tới service network.

Default DNS name của một tài nguyên trong service network có cú pháp sau:

```
endpointId-snraId.rcfgId.randomHash.vpc-lattice-rsc.region.on.aws
```

Default DNS name của một Lattice service trong service network có cú pháp sau:

```
endpointId-snsaId.randomHash.vpc-lattice-svcs.region.on.aws
```

Nếu dùng AWS Management Console, bạn có thể tìm tên DNS dưới tab **Associations**. Nếu dùng AWS CLI, dùng lệnh [describe-vpc-endpoint-associations](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoint-associations.html).

Bạn có thể bật private DNS cho các resource configuration có tên miền tùy chỉnh, và cho các resource configuration loại ARN (database Amazon RDS). Với private DNS, client có thể kết nối bằng tên miền tùy chỉnh của tài nguyên hoặc, với Amazon RDS, tên DNS mà dịch vụ provision cho database, trong khi lưu lượng của chúng đi qua service-network VPC endpoint. Để biết thêm thông tin, xem [Private DNS](#sn-endpoint-private-dns).

---

<a id="sn-endpoint-dns-resolution"></a>

## 3. Phân giải DNS

**📘 Theo docs AWS**

Khi bạn tạo một service network endpoint, AWS tạo tên DNS cho từng resource configuration và Lattice service được liên kết với service network. Các DNS record này là công khai. Vì vậy, các tên DNS này phân giải được công khai. Tuy nhiên, DNS request từ ngoài VPC vẫn trả về địa chỉ IP private của các network interface của service network endpoint. Bạn có thể dùng các tên DNS này để truy cập tài nguyên và dịch vụ từ on-premises, miễn là bạn có quyền truy cập VPC chứa service network endpoint, qua VPN hoặc Direct Connect.

---

<a id="sn-endpoint-private-dns"></a>

## 4. Private DNS

**📘 Theo docs AWS**

Nếu bạn bật private DNS cho service-network VPC endpoint, và VPC của bạn bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating), AWS tạo các private hosted zone ẩn do AWS quản lý cho những resource configuration có tên DNS tùy chỉnh. Hosted zone chứa một record set cho default DNS name của tài nguyên, phân giải nó thành địa chỉ IP private của các network interface của service-network endpoint trong VPC.

Amazon cung cấp một DNS server cho VPC của bạn, gọi là [Route 53 Resolver](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver.html). Route 53 Resolver tự động phân giải các tên miền cục bộ của VPC và các record trong private hosted zone. Tuy nhiên, bạn không dùng được Route 53 Resolver từ bên ngoài VPC. Nếu muốn truy cập VPC endpoint từ mạng on-premises, bạn có thể dùng các default DNS name, hoặc dùng Route 53 Resolver endpoint và Resolver rule. Để biết thêm thông tin, xem [Integrating AWS Transit Gateway with AWS PrivateLink and Amazon Route 53 Resolver](https://aws.amazon.com/blogs/networking-and-content-delivery/integrating-aws-transit-gateway-with-aws-privatelink-and-amazon-route-53-resolver/).

Bạn có thể bật hoặc tắt private DNS, và thay đổi private DNS preference cùng các domain được chỉ định, sau khi tạo endpoint. Thay đổi chỉ áp dụng cho các resource configuration được thêm sau đó. Để biết thêm thông tin, xem [Update an endpoint](../07%20-%20Access%20VPC%20resources/07-02-manage-resource-endpoint.md#update-resource-endpoint).

---

<a id="sn-endpoint-subnets-zones"></a>

## 5. Subnet và Availability Zone

**📘 Theo docs AWS**

Bạn có thể cấu hình service-network endpoint với một subnet cho mỗi Availability Zone. AWS tạo một elastic network interface cho VPC endpoint trong mỗi subnet bạn chỉ định. AWS gán địa chỉ IP cho mỗi elastic network interface từ subnet của nó như sau:

- **VPC Lattice service (Layer 7)** – AWS gán một block /28 (16 địa chỉ IPv4 liền kề) cho mỗi Availability Zone, dùng cho mọi VPC Lattice service được liên kết với service network. Block /28 này được cấp phát khi tạo service-network endpoint, kể cả khi service network hiện chưa có dịch vụ nào. Block /28 phải gồm 16 địa chỉ IPv4 liền kề, chưa bị chiếm dụng, và không được chồng lấn với năm địa chỉ AWS dành riêng (bốn IP đầu và IP cuối). Đảm bảo có đủ không gian địa chỉ liền kề còn trống. Với IPv6, AWS cũng gán một block /80 cho mỗi Availability Zone cho các VPC Lattice service.
- **VPC Lattice resource (Layer 4/TCP)** – AWS gán một địa chỉ IPv4 cho mỗi resource configuration cho mỗi Availability Zone. VPC Lattice resource không cần không gian địa chỉ liền kề. AWS cấp phát tới 63 địa chỉ IP cho mỗi elastic network interface. Khi số resource configuration vượt giới hạn này, AWS tạo thêm một elastic network interface trong cùng subnet. Với IPv6, AWS gán một block /80 trên elastic network interface đầu tiên được tạo cho các tài nguyên; không có elastic network interface nào được tạo thêm khi dùng IPv6. Khi bạn gỡ một resource configuration khỏi service network, AWS giải phóng địa chỉ IP gắn với nó. Khi mọi địa chỉ IPv4 trên một elastic network interface đã được giải phóng, AWS gỡ elastic network interface đó.

Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị cấu hình ít nhất hai Availability Zone cho mỗi service-network endpoint và đảm bảo mỗi subnet có đủ địa chỉ IPv4 khả dụng.

Sau khi tạo service-network endpoint, bạn có thể thêm subnet ở các Availability Zone khác. Mỗi subnet bạn thêm phải có ít nhất 32 địa chỉ IPv4 trống, có sẵn dưới dạng các block /28, cộng thêm 16 địa chỉ cho mỗi 16 resource configuration vượt quá 16 cái đầu tiên. Ở một Availability Zone mới, một resource configuration chỉ nhận được địa chỉ IP của endpoint nếu resource gateway của nó cũng có subnet ở Availability Zone đó. Nếu không, việc thêm subnet vẫn thành công, nhưng endpoint không nhận được địa chỉ IP nào cho resource configuration đó ở Availability Zone đó. Bạn không thể gỡ subnet. Để gỡ một subnet, xóa service-network endpoint rồi tạo lại.

**💡 Giải thích thêm**

- Điểm dễ hết IP: chỉ riêng việc **tạo endpoint** đã lấy một block /28 liền kề ở mỗi AZ, dù chưa có dịch vụ nào.
- Subnet chỉ **thêm được, không gỡ được**.

---

<a id="sn-endpoint-ip-address-type"></a>

## 6. IP address type

**📘 Theo docs AWS**

Service-network endpoint có thể hỗ trợ địa chỉ IPv4, IPv6 hoặc dual-stack. Endpoint hỗ trợ IPv6 có thể trả lời DNS query bằng AAAA record. IP address type của service-network endpoint phải tương thích với các subnet của resource endpoint, như mô tả sau:

- **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4.
- **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
- **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.

Nếu một service-network VPC endpoint hỗ trợ IPv4, các endpoint network interface có địa chỉ IPv4. Nếu một service-network VPC endpoint hỗ trợ IPv6, các endpoint network interface có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Nếu bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.

---

<a id="sn-endpoint-monitoring"></a>

## 7. Giám sát service network endpoint

**📘 Theo docs AWS**

Amazon VPC Lattice publish các Amazon CloudWatch metric cho lưu lượng từ service-network endpoint tới các resource configuration trong service network. Các metric được publish vào namespace `AWS/VpcLattice`, dùng dimension `VPC Endpoint Id`. Để biết thêm thông tin, xem [Resource endpoint and service-network endpoint metrics](../13%20-%20CloudWatch%20metrics/13-00-privatelink-cloudwatch-metrics.md#resource-endpoint-service-network-endpoint-metrics).

Chủ sở hữu tài nguyên thấy lưu lượng này dưới cả hai dimension `Service Network Resource Association Id` và `VPC Endpoint Association Id`. Để biết thêm thông tin, xem [Resource gateway and resource configuration metrics](https://docs.aws.amazon.com/vpc-lattice/latest/ug/monitoring-cloudwatch.html#resource-gateway-resource-configuration-metrics) trong *Amazon VPC Lattice User Guide*.
