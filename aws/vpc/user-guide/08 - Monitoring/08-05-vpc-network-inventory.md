# Describe your VPC network architecture

> Nguồn: **Amazon VPC User Guide — Describe your VPC network architecture**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-network-inventory.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vị trí địa lý](#1-vị-trí-địa-lý)
2. [Subnet](#2-subnet)
3. [Kết nối mạng](#3-kết-nối-mạng)
4. [Kiểm soát bảo mật](#4-kiểm-soát-bảo-mật)
5. [Quản lý traffic](#5-quản-lý-traffic)
6. [Tài nguyên liên quan](#6-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon VPC cho phép bạn định nghĩa một mạng ảo được cô lập về mặt logic trong AWS Cloud, gọi là virtual private cloud (VPC). Tạo các VPC riêng để cô lập hạ tầng theo workload hoặc đơn vị tổ chức. Bạn có thể cấu hình VPC bằng cách chọn các dải địa chỉ IP, cấu hình định tuyến, và thêm các network gateway để kết nối các VPC với nhau, với internet hoặc với mạng doanh nghiệp của bạn. Bạn khởi chạy các tài nguyên AWS, chẳng hạn EC2 instance hoặc RDS instance, trong các VPC.

Bảng sau mô tả các đặc điểm chính của một mạng VPC. Quản trị viên mạng có thể dùng hướng dẫn này để mô tả kiến trúc và cấu hình của mạng VPC. Có thông tin này, họ có thể cấu hình một mạng tương đương về chức năng ở on-premises hoặc trên một nhà cung cấp cloud khác.

| Đặc điểm | Mô tả |
| --- | --- |
| [Vị trí địa lý](#vpc-network-geographic-location) | Amazon VPC có ở mọi AWS Region trên toàn thế giới. Bạn có thể chọn các Region cho mạng VPC để đặt tài nguyên AWS gần khách hàng nhất. |
| [Subnet](#vpc-network-subnets) | Các subnet bạn định nghĩa cho VPC xác định ranh giới mạng và quyết định địa chỉ IP của tài nguyên AWS. Bạn có thể thêm subnet ở nhiều Availability Zone để tăng tính sẵn sàng của tài nguyên. |
| [Kết nối mạng](#vpc-network-connectivity) | Các gateway bạn gắn vào VPC hoặc subnet để cung cấp kết nối giữa mạng VPC và các mạng khác, chẳng hạn VPC hoặc subnet khác, internet hoặc mạng on-premises. |
| [Kiểm soát bảo mật](#vpc-network-security-controls) | Các security group bạn tạo cho VPC kiểm soát traffic tới và từ các tài nguyên liên kết, chẳng hạn tài nguyên tính toán, tài nguyên database và load balancer. Mỗi subnet có một network ACL kiểm soát traffic vào và ra subnet. |
| [Quản lý traffic](#vpc-network-traffic-management) | Các quy tắc định tuyến kiểm soát luồng traffic giữa subnet, VPC và các vị trí bên ngoài. Các load balancer của Elastic Load Balancing phân phối traffic đến trên nhiều target, chẳng hạn EC2 instance, container và Lambda function. |

---

<a id="vpc-network-geographic-location"></a>

## 1. Vị trí địa lý

**📘 Theo docs AWS**

Amazon VPC có ở mọi AWS Region trên toàn thế giới. Mỗi Region là một khu vực địa lý riêng. Bạn có thể giảm độ trễ mạng khi tạo VPC cho tài nguyên ở các Region gần đa số người dùng.

Bạn có thể dùng Amazon EC2 Global View để liệt kê các VPC trên mọi Region bằng giao diện đồ họa (không có giao diện lập trình tương đương). Với Amazon VPC console, AWS API và các giao diện dòng lệnh AWS, bạn phải liệt kê VPC và tài nguyên VPC cho từng Region riêng lẻ.

**Vì sao điều này quan trọng**

Sau khi xác định các VPC nằm ở đâu, bạn có thể quyết định cấu hình một mạng tương đương về chức năng ở cùng vị trí hay vị trí khác, tùy nhu cầu.

**Lấy tóm tắt các VPC trên mọi Region**

1. Mở Amazon EC2 Global View console tại [https://console.aws.amazon.com/ec2globalview/home](https://console.aws.amazon.com/ec2globalview/home).
1. Ở tab **Region explorer**, trong **Summary**, kiểm tra số lượng tài nguyên của **VPCs**, gồm số VPC và số Region. Con số này gồm cả default VPC do AWS tạo giúp bạn và nondefault VPC do bạn tạo. Chọn phần chữ gạch chân để xem số VPC phân bố thế nào trên các Region. Nếu một Region chỉ có một VPC, nhiều khả năng đó là default VPC của Region.
1. Ở tab **Global search**, chọn client filter **Resource type = Vpc**. Bạn có thể lọc thêm kết quả bằng cách chỉ định một Region hoặc tag.

**Lấy các VPC trong một Region bằng AWS CLI**

Dùng lệnh [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpcs.html) sau. Bạn phải chạy lệnh này ở từng Region có VPC. Tham số `--query` chỉ đưa VPC ID vào output. Bạn có thể đưa thêm các field khác khi cần.

```
aws ec2 describe-vpcs \
    --region us-east-2 \
    --query "Vpcs[*].VpcId"
```

Mỗi Region có sẵn một default VPC. Nếu bạn không dùng các default VPC, bạn có thể loại chúng khỏi kết quả bằng cách thêm filter sau.

```
--filters Name=is-default,Values=false
```

---

<a id="vpc-network-subnets"></a>

## 2. Subnet

**📘 Theo docs AWS**

Subnet là một ranh giới mạng logic trong VPC. Khi tạo subnet, bạn gán cho nó một block địa chỉ IP. Các tài nguyên bạn khởi chạy vào subnet được gán địa chỉ IP từ block địa chỉ IP của subnet. Địa chỉ IP cho phép các tài nguyên giao tiếp với nhau qua mạng cục bộ hoặc internet.

Resource map trong Amazon VPC console thể hiện trực quan các subnet của VPC.

**Vì sao điều này quan trọng**

Subnet cho phép quản trị viên mạng triển khai các ranh giới bảo mật và kiểm soát traffic giữa các tầng ứng dụng. Bằng cách ghi lại địa chỉ IP của các subnet, bạn có thể giúp đảm bảo các tài nguyên trong một mạng tương đương về chức năng giao tiếp được với cùng các client hoặc ứng dụng như trong mạng VPC.

**Xem các subnet của VPC bằng resource map**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **VPCs**.
1. Tích checkbox của VPC.
1. Chọn tab **Resource map**.
1. Trong khung VPC, chọn **Show details**. Khung **Subnets** liệt kê mọi subnet trong VPC và hiển thị dải địa chỉ IP của chúng. Di chuột lên một subnet để làm nổi bật route table và kết nối mạng liên kết với nó. Để xem chi tiết hơn, chọn liên kết để mở trang chi tiết subnet.

**Mô tả các subnet của VPC bằng AWS CLI**

Dùng lệnh [describe-subnets](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-subnets.html) sau. Tham số `--filters` giới hạn phạm vi tìm kiếm ở các subnet của VPC đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

```
aws ec2 describe-subnets \
    --filters Name=vpc-id,Values=vpc-1234567890abcdef0 \
    --query Subnets[*].[SubnetId,AvailabilityZoneId,CidrBlock,Ipv6CidrBlockAssociationSet[0].Ipv6CidrBlock] \
    --output table
```

Sau đây là output ví dụ. Các cột là subnet ID, AZ ID, dải địa chỉ IPv4 và dải địa chỉ IPv6 đầu tiên (nếu có).

```
---------------------------------------------------------------------------------------
|                                   DescribeSubnets                                   |
+---------------------------+-----------+----------------+----------------------------+
|  subnet-0d2d1b81e0bc9c6d4 |  usw2-az1 |  10.0.144.0/20 |  2600:1f14:1e6e:a003::/64  |
|  subnet-0e01d500780bb7468 |  usw2-az1 |  10.0.16.0/20  |  2600:1f14:1e6e:a001::/64  |
|  subnet-0eb17d85f5dfd33b1 |  usw2-az2 |  10.0.128.0/20 |  2600:1f14:1e6e:a002::/64  |
|  subnet-0e990c67809773b19 |  usw2-az2 |  10.0.0.0/20   |  2600:1f14:1e6e:a000::/64  |
+---------------------------+-----------+----------------+----------------------------+
```

---

<a id="vpc-network-connectivity"></a>

## 3. Kết nối mạng

**📘 Theo docs AWS**

Các tùy chọn kết nối của Amazon VPC cho phép bạn tạo một mạng trải trên các VPC ở nhiều tài khoản và Region cùng các mạng từ xa.

Bạn có thể dùng resource map trong Amazon VPC console để biết các VPC có dùng internet gateway, egress-only internet gateway, NAT gateway hay gateway VPC endpoint không. Resource map không hiển thị transit gateway, peering connection, virtual private gateway hay các loại VPC endpoint khác đang được dùng. Bạn có thể lấy danh sách đầy đủ các gateway và peering connection của VPC bằng cách mô tả từng loại một bằng console, API hoặc giao diện dòng lệnh.

**Vì sao điều này quan trọng**

Sau khi hiểu các kết nối mà mạng VPC cung cấp, bạn có thể đảm bảo các tài nguyên trong một mạng tương đương về chức năng giao tiếp được với cùng các tài nguyên cục bộ và từ xa.

**Xem các kết nối mạng của VPC bằng resource map**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **VPCs**.
1. Tích checkbox của VPC.
1. Chọn tab **Resource map**.
1. Trong khung VPC, chọn **Show details**. Khung **Network connections** liệt kê các internet gateway, egress-only internet gateway, NAT gateway và gateway VPC endpoint. Nếu không rõ loại tài nguyên, di chuột lên biểu tượng liên kết của kết nối mạng và xem URL hiện ra. URL này là liên kết tới tài nguyên trong console, và chứa loại tài nguyên cùng resource ID (ví dụ internetGatewayId=igw-0123456780abcdef).

**Lấy các kết nối mạng của VPC bằng AWS CLI**

1. Dùng lệnh [describe-internet-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-internet-gateways.html) sau để lấy các internet gateway của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-internet-gateways \
       --region us-east-2 \
       --query InternetGateways[*].[Attachments[0].VpcId,InternetGatewayId] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị VPC ID và internet gateway ID.

   ```
   ----------------------------------------------------
   |             DescribeInternetGateways             |
   +------------------------+-------------------------+
   |  None                  |  igw-04c61dba10EXAMPLE  |
   |  vpc-0bf4c2739bEXAMPLE |  igw-09737a4029EXAMPLE  |
   |  vpc-060415a18fEXAMPLE |  igw-0c562bd22aEXAMPLE  |
   |  vpc-0ea9d41094EXAMPLE |  igw-0e06f7033dEXAMPLE  |
   |  vpc-03b86de356EXAMPLE |  igw-0a9ff72d05EXAMPLE  |
   +------------------------+-------------------------+
   ```

1. Dùng lệnh [describe-egress-only-internet-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-egress-only-internet-gateways.html) sau để lấy các egress-only internet gateway của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-egress-only-internet-gateways \
       --region us-east-2 \
       --query EgressOnlyInternetGateways[*].[Attachments[0].VpcId,EgressOnlyInternetGatewayId] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị VPC ID và egress-only internet gateway ID.

   ```
   -----------------------------------------------------
   |        DescribeEgressOnlyInternetGateways         |
   +------------------------+--------------------------+
   |  vpc-060415a18fEXAMPLE |  eigw-0b8ca558acEXAMPLE  |
   +------------------------+--------------------------+
   ```

1. Dùng lệnh [describe-nat-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-nat-gateways.html) sau để lấy các NAT gateway của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-nat-gateways \
       --region us-east-2 \
       --query NatGateways[*].[VpcId,NatGatewayId,SubnetId] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị VPC ID, NAT gateway ID và subnet ID.

   ```
   ---------------------------------------------------------------------------------
   |                              DescribeNatGateways                              |
   +------------------------+-------------------------+----------------------------+
   |  vpc-060415a18fEXAMPLE |  nat-026316334aEXAMPLE  |  subnet-0eb17d85f5EXAMPLE  |
   |  vpc-060415a18fEXAMPLE |  nat-0f08bc5f52EXAMPLE  |  subnet-0d2d1b81e0EXAMPLE  |
   +------------------------+-------------------------+----------------------------+
   ```

1. Dùng lệnh [describe-transit-gateway-vpc-attachments](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-transit-gateway-vpc-attachments.html) sau để lấy các transit gateway VPC attachment của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-transit-gateway-vpc-attachments \
       --region us-east-2 \
       --query TransitGatewayVpcAttachments[*].[VpcId,TransitGatewayId,length(SubnetIds[])] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị VPC ID, transit gateway ID và số lượng subnet.

   ```
   ---------------------------------------------------------
   |         DescribeTransitGatewayVpcAttachments          |
   +------------------------+-------------------------+----+
   |  vpc-0bf4c2739bEXAMPLE |  tgw-055dc4e47bEXAMPLE  |  4 |
   |  vpc-0ea9d41094EXAMPLE |  tgw-055dc4e47bEXAMPLE  |  2 |
   +------------------------+-------------------------+----+
   ```

1. Dùng lệnh [describe-vpc-peering-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-peering-connections.html) sau để lấy các peering connection của những VPC trong Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-vpc-peering-connections \
       --region us-east-2 \
       --query VpcPeeringConnections[*].[AccepterVpcInfo.VpcId,RequesterVpcInfo.VpcId] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị accepter VPC ID, chủ sở hữu accepter VPC, requester VPC ID và chủ sở hữu requester VPC.

   ```
   ------------------------------------------------------------------------------------
   |                          DescribeVpcPeeringConnections                           |
   +------------------------+---------------+------------------------+----------------+
   |  vpc-0ea9d41094EXAMPLE |  123456789012 |  vpc-03b86de356EXAMPLE |  123456789012  |
   +------------------------+---------------+------------------------+----------------+
   ```

1. Dùng lệnh [describe-vpn-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpn-gateways.html) sau để lấy các virtual private gateway của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-vpn-gateways \
       --region us-east-2 \
       --query VpnGateways[*].[VpcAttachments[0].VpcId,VpnGatewayId] \
       --output table
   ```

   Sau đây là output ví dụ. Các cột hiển thị VPC ID và virtual private gateway ID.

   ```
   ----------------------------------------------------
   |                DescribeVpnGateways               |
   +------------------------+-------------------------+
   |  vpc-0bf4c2739bEXAMPLE |  vgw-0cb3226c4aEXAMPLE  |
   +------------------------+-------------------------+
   ```

1. Dùng lệnh [describe-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoints.html) sau để lấy các VPC endpoint của Region đã chỉ định. Tham số `--query` chỉ đưa các field đã chỉ định vào output. Bạn có thể đưa thêm các field khác khi cần.

   ```
   aws ec2 describe-vpc-endpoints \
       --region us-east-2 \
       --query 'VpcEndpoints[*].[VpcId,VpcEndpointType,ServiceName||ServiceNetworkArn||ResourceConfigurationArn]' \
       --output table
   ```

   Sau đây là output ví dụ. Cột đầu hiển thị VPC ID và cột thứ hai hiển thị loại VPC endpoint. Cột thứ ba phụ thuộc vào loại endpoint, và hiển thị service name, resource configuration ARN hoặc service network ARN.

   ```
   ----------------------------------------------------------------------------------------------------------------------------------------
   |                                                         DescribeVpcEndpoints                                                         |
   +------------------------+-----------------+-------------------------------------------------------------------------------------------+
   |  vpc-060415a18fcc9afde |  Interface      |  com.amazonaws.vpce.us-west-2.vpce-svc-007832a03d60fc387                                  |
   |  vpc-060415a18fcc9afde |  Interface      |  com.amazonaws.vpce.us-west-2.vpce-svc-007832a03d60fc387                                  |
   |  vpc-0bf4c2739bc05a694 |  Gateway        |  com.amazonaws.us-west-2.s3                                                               |
   |  vpc-0ea9d410947d27b7d |  Interface      |  com.amazonaws.us-west-2.logs                                                             |
   |  vpc-0bf4c2739bc05a694 |  Resource       |  arn:aws:vpc-lattice:us-east-2:123456789012:resourceconfiguration/rcfg-07129f3acded87625  |
   |  vpc-0bf4c2739bc05a694 |  ServiceNetwork |  arn:aws:vpc-lattice:us-east-2:123456789012:servicenetwork/sn-0808d1748faee0c1e           |
   |  vpc-0bf4c2739bc05a694 |  ServiceNetwork |  arn:aws:vpc-lattice:us-east-2:123456789012:servicenetwork/sn-0808d1748faee0c1e           |
   +------------------------+-----------------+-------------------------------------------------------------------------------------------+
   ```

**💡 Giải thích thêm**

- Ở bước lấy peering connection, lệnh mẫu của AWS chỉ query **2 cột** (hai VPC ID), nhưng output mẫu có **4 cột**. Muốn ra đúng 4 cột thì phải thêm field chủ sở hữu của mỗi VPC vào `--query`.

---

<a id="vpc-network-security-controls"></a>

## 4. Kiểm soát bảo mật

**📘 Theo docs AWS**

Các biện pháp kiểm soát bảo mật của Amazon VPC quyết định truy cập mạng tới VPC và các tài nguyên triển khai trong VPC.

**Vì sao điều này quan trọng**

Sau khi xác định inbound traffic được phép tới subnet và tài nguyên, và outbound traffic được phép rời subnet và tài nguyên, bạn có thể lập kế hoạch các quy tắc firewall cần cho một mạng tương đương về chức năng.

<a id="vpc-network-security-groups"></a>

### 4.1. Security group

Security group cho phép inbound và outbound traffic cụ thể ở mức tài nguyên. Security group là cơ chế chính để kiểm soát truy cập tới các tài nguyên trong VPC.

**Lấy các security group của VPC**

Dùng lệnh [describe-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-groups.html) sau để hiển thị các security group của VPC đã chỉ định.

```
aws ec2 describe-security-groups \
    --filters Name=vpc-id,Values=vpc-1234567890abcdef0 \
    --query SecurityGroups[*].GroupId
```

**Lấy các quy tắc inbound của một security group**

Dùng lệnh [describe-security-group-rules](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-group-rules.html) sau để hiển thị các quy tắc của security group đã chỉ định, trong đó `IsEgress` là `false`.

```
aws ec2 describe-security-group-rules \
    --filters Name=group-id,Values=sg-0abcdef1234567890 \
    --query 'SecurityGroupRules[?IsEgress==`false`]'
```

**Lấy các quy tắc outbound của một security group**

Dùng lệnh [describe-security-group-rules](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-group-rules.html) sau để hiển thị các quy tắc của security group đã chỉ định, trong đó `IsEgress` là `true`.

```
aws ec2 describe-security-group-rules \
    --filters Name=group-id,Values=sg-0abcdef1234567890 \
    --query 'SecurityGroupRules[?IsEgress==`true`]'
```

<a id="vpc-network-acls-subnet"></a>

### 4.2. Network ACL

Network access control list (ACL) cho phép hoặc từ chối inbound và outbound traffic cụ thể ở mức subnet. Bạn có thể dùng network ACL làm lớp phòng thủ theo chiều sâu, phòng khi một tài nguyên được triển khai mà không có security group đúng.

**Lấy các network ACL của subnet**

Dùng lệnh [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) sau để hiển thị các network ACL của VPC đã chỉ định và liên kết subnet của chúng.

```
aws ec2 describe-network-acls \
    --filters Name=vpc-id,Values=vpc-1234567890abcdef0 \
    --query "NetworkAcls[*].{ID:NetworkAclId,Subnets:Associations[].SubnetId}"
```

**Lấy các quy tắc inbound của một network ACL**

Dùng lệnh [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) sau để hiển thị các quy tắc của network ACL đã chỉ định, trong đó `Egress` là `false`.

```
aws ec2 describe-network-acls \
    --network-acl-ids acl-0abcdef1234567890 \
    --query 'NetworkAcls[*].Entries[?Egress==`false`]'
```

**Lấy các quy tắc outbound của một network ACL**

Dùng lệnh [describe-network-acls](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-acls.html) sau để hiển thị các quy tắc của network ACL đã chỉ định, trong đó `Egress` là `true`.

```
aws ec2 describe-network-acls \
    --network-acl-ids acl-0abcdef1234567890 \
    --query 'NetworkAcls[*].Entries[?Egress==`true`]'
```

---

<a id="vpc-network-traffic-management"></a>

## 5. Quản lý traffic

**📘 Theo docs AWS**

Quản lý traffic hiệu quả kết hợp các quyết định định tuyến ở mức mạng do route table cung cấp với các chiến lược phân phối ở mức ứng dụng do load balancing cung cấp.

**Vì sao điều này quan trọng**

Quản trị viên mạng phải thiết kế subnet, định tuyến, phân giải DNS và load balancing để tối ưu luồng traffic, đồng thời duy trì ranh giới bảo mật và yêu cầu hiệu năng. Bằng cách ghi lại cấu hình của các thành phần này trong mạng VPC, bạn có thể giúp đảm bảo các tài nguyên trong một mạng tương đương về chức năng giao tiếp được với cùng các client hoặc thiết bị như trong mạng VPC.

<a id="vpc-network-traffic-routing"></a>

### 5.1. Route table

Route table quyết định network traffic đi thế nào qua các ranh giới mạng như subnet, VPC, mạng on-premises và internet.

Resource map trong Amazon VPC console thể hiện trực quan các route table của VPC.

**Xem các route table của VPC bằng resource map**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **VPCs**.
1. Tích checkbox của VPC.
1. Chọn tab **Resource map**.
1. Khung **Route tables** liệt kê mọi route table của VPC. Di chuột lên một route table để làm nổi bật các subnet và kết nối mạng liên kết với nó. Để xem chi tiết hơn, chọn liên kết để mở trang chi tiết route table.

**Mô tả các route table**

Dùng lệnh [describe-route-tables](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-route-tables.html) để mô tả các route table của VPC đã chỉ định và liên kết subnet của chúng.

```
aws ec2 describe-route-tables \
    --filters Name=vpc-id,Values=vpc-1234567890abcdef0 \
    --query "RouteTables[*].{ID:RouteTableId,Subnets:Associations[].SubnetId}"
```

**Lấy các route của một route table**

Dùng lệnh [describe-route-tables](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-route-tables.html) để mô tả các route của route table đã chỉ định.

```
aws ec2 describe-route-tables \
    --route-table-ids rtb-02ec01715bEXAMPLE \
    --query RouteTables[*].Routes
```

<a id="vpc-network-dhcp-options"></a>

### 5.2. DHCP option set

VPC có một DHCP option set mà bạn có thể dùng để cấu hình nhiều thiết lập mạng. Ví dụ, bạn có thể cấu hình DNS server tùy chỉnh để các EC2 instance phân giải được host name nội bộ bằng hạ tầng DNS hiện có. Để biết thêm thông tin, xem [DHCP option set concepts](../05%20-%20Virtual%20private%20clouds/05-07-01-DHCPOptionSetConcepts.md).

**Mô tả các DHCP option của VPC**

Dùng lệnh [describe-dhcp-options](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-dhcp-options.html) để mô tả các DHCP option đã chỉ định. Ví dụ này cũng lấy ID của DHCP option thuộc VPC đã chỉ định bằng lệnh [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference//ec2/describe-vpcs.html).

```
aws ec2 describe-dhcp-options \
    --dhcp-options-id "$(aws ec2 describe-vpcs \
        --vpc-id vpc-1234567890abcdef0 \
        --query Vpcs[].DhcpOptionsId --output text)"
```

Sau đây là output ví dụ của một VPC dùng DHCP option mặc định.

```json
{
    "DhcpOptions": [
        {
            "OwnerId": "415546850671",
            "Tags": [],
            "DhcpOptionsId": "dopt-1234567890abcdef0",
            "DhcpConfigurations": [
                {
                    "Key": "domain-name",
                    "Values": [
                        {
                            "Value": "us-west-2.compute.internal"
                        }
                    ]
                },
                {
                    "Key": "domain-name-servers",
                    "Values": [
                        {
                            "Value": "AmazonProvidedDNS"
                        }
                    ]
                }
            ]
        }
    ]
}
```

<a id="vpc-network-traffic-elb"></a>

### 5.3. Load balancer

Load balancing phân phối traffic đến từ client trên nhiều target. Load balancer theo dõi tình trạng của các target và tự động gỡ các target không khỏe khỏi việc phân phối traffic, đảm bảo chỉ dùng các target khỏe. Điều này cải thiện tính sẵn sàng và hiệu năng của ứng dụng và tối ưu việc dùng tài nguyên. Để biết thêm thông tin, xem [Elastic Load Balancing User Guide](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/).

**Mô tả các load balancer**

Dùng lệnh [describe-load-balancers](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-load-balancers.html) để hiển thị các load balancer của VPC đã chỉ định.

```
aws elbv2 describe-load-balancers \
    --query 'LoadBalancers[?VpcId==`vpc-1234567890abcdef0`].LoadBalancerArn'
```

---

<a id="vpc-network-related-resources"></a>

## 6. Tài nguyên liên quan

**📘 Theo docs AWS**

Sau đây là các dịch vụ hoặc tính năng tùy chọn mà có thể bạn đang dùng trong mạng VPC:

- [Direct Connect](https://docs.aws.amazon.com/directconnect/latest/UserGuide/)
- [AWS Network Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/)
- [IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/)
- [Traffic mirroring](https://docs.aws.amazon.com/vpc/latest/mirroring/)
- [VPC flow logs](08-01-00-flow-logs.md)
