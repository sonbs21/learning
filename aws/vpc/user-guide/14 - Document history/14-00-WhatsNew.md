# Document history

> Nguồn: **Amazon VPC User Guide — Document history**
> <https://docs.aws.amazon.com/vpc/latest/userguide/WhatsNew.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bảng sau mô tả các thay đổi quan trọng trong mỗi lần phát hành của *Amazon VPC User Guide*. Cột ngày ghi theo dạng ngày/tháng/năm.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| [Maximum rules for security groups](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-max-rules) | Bạn giờ có thể đặt số quy tắc tối đa (MaxRules) cho từng security group, và liên kết các security group có giới hạn quy tắc khác nhau với cùng một network interface. | 18/12/2026 |
| [EKS fields for VPC Flow Logs](../08%20-%20Monitoring/08-01-02-flow-log-records.md#flow-logs-fields) | VPC Flow Logs giờ có thể gồm metadata từ Amazon EKS, chẳng hạn cluster ARN, node name, pod name, pod UID, namespace và pod label, trong các flow log record. | 20/11/2026 |
| [VPC encryption controls](../09%20-%20Security/09-02-vpc-encryption-controls.md) | Bạn giờ có thể bắt buộc mã hóa khi truyền (encryption in transit) cho network traffic trong VPC bằng VPC encryption controls. Tính năng này cung cấp khả năng thực thi chính sách mã hóa và giám sát tập trung. | 21/11/2025 |
| [Regional NAT gateways for automatic multi-AZ expansion](../07%20-%20Connect%20your%20VPC/07-03-01-03-nat-gateways-regional.md) | Bạn giờ có thể dùng regional NAT gateway, tự động mở rộng trên các Availability Zone dựa trên phạm vi workload của bạn. Regional NAT gateway cho thiết lập đơn giản hơn, bảo mật tốt hơn và tính sẵn sàng cao tự động mà không cần can thiệp thủ công. | 19/11/2025 |
| [Route inbound VPC traffic to public IP addresses](../06%20-%20Subnets/06-05-11-01-igw-ingress-routing.md) | Bạn giờ có thể cấu hình các quy tắc định tuyến nâng cao để dẫn inbound traffic từ internet tới các địa chỉ public IP cụ thể trong VPC, cho phép kiểm soát chi tiết hơn luồng traffic và quyết định định tuyến trong các tình huống ingress. | 13/08/2025 |
| [Dynamic routing in your VPC using Amazon VPC Route Server](../06%20-%20Subnets/06-05-11-02-00-dynamic-routing-route-server.md) | Amazon VPC Route Server đơn giản hóa việc định tuyến traffic giữa các workload được triển khai trong một VPC và các internet gateway của nó. Với tính năng này, VPC Route Server cập nhật động các VPC route table và gateway route table bằng các route IPv4 hoặc IPv6 bạn ưu tiên để đạt khả năng chịu lỗi định tuyến cho các workload đó. Điều này cho phép bạn tự động định tuyến lại traffic trong VPC, giúp việc định tuyến VPC dễ quản lý hơn và tương tác tốt hơn với các workload của bên thứ ba. | 31/03/2025 |
| [AWS managed policy update](../09%20-%20Security/09-03-04-security-iam-awsmanpol.md#security-iam-awsmanpol-updates) | Amazon VPC cập nhật các managed policy AmazonVPCFullAccess và AmazonVPCReadOnlyAccess. | 09/12/2024 |
| [Declarative policy support for VPC BPA](../09%20-%20Security/09-09-01-security-vpc-bpa-basics.md#security-vpc-bpa-exclusions-orgs) | Nếu dùng AWS Organizations để quản lý các tài khoản trong tổ chức, bạn có thể dùng declarative policy để bắt buộc VPC BPA trên các tài khoản trong tổ chức. | 01/12/2024 |
| [VPC Block Public Access (BPA)](../09%20-%20Security/09-09-00-security-vpc-bpa.md) | VPC Block Public Access (BPA) cho phép bạn chặn các tài nguyên trong VPC và subnet mà bạn sở hữu trong một Region truy cập ra internet hoặc bị truy cập từ internet qua internet gateway và egress-only internet gateway. | 19/11/2024 |
| [Shared Security Groups](../09%20-%20Security/09-05-08-security-group-sharing.md) | Tính năng này cho phép bạn chia sẻ một security group với các tài khoản AWS Organizations khác. | 30/10/2024 |
| [Security Group VPC Associations](../09%20-%20Security/09-05-07-security-group-assoc.md) | Tính năng này cho phép bạn liên kết một security group với nhiều VPC trong cùng Region. | 30/10/2024 |
| [NAT gateway MTU support](../07%20-%20Connect%20your%20VPC/07-03-01-01-nat-gateway-basics.md) | NAT gateway hỗ trợ traffic có maximum transmission unit (MTU) là 8500. | 10/09/2024 |
| [Private IPv6 addressing](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md#vpc-ipv6-addresses-private) | Thông tin về địa chỉ private IPv6 được thêm vào. Địa chỉ private IPv6 chỉ có trong Amazon VPC IP Address Manager. | 08/08/2024 |
| [IPv6 preferred lease time](../05%20-%20Virtual%20private%20clouds/05-07-01-DHCPOptionSetConcepts.md) | Bạn giờ có thể chọn tần suất một instance đang chạy có IPv6 được gán thực hiện gia hạn DHCPv6 lease. | 20/02/2024 |
| [Guide structure review and improvements](14-00-WhatsNew.md) | Cấu trúc của hướng dẫn được xem xét và cải tiến để người dùng tìm thông tin cho các tình huống cụ thể dễ hơn. | 20/02/2024 |
| [AWS managed policy update](../09%20-%20Security/09-03-04-security-iam-awsmanpol.md#security-iam-awsmanpol-updates) | Amazon VPC cập nhật các managed policy AmazonVPCFullAccess và AmazonVPCReadOnlyAccess. | 08/02/2024 |
| [AWS managed policy update](../09%20-%20Security/09-03-04-security-iam-awsmanpol.md#security-iam-awsmanpol-updates) | Amazon VPC cập nhật managed policy AmazonVPCCrossAccountNetworkInterfaceOperations. | 25/09/2023 |
| [EC2-Classic is deprecated](14-00-WhatsNew.md) | Với EC2-Classic, các EC2 instance chạy trong một mạng phẳng duy nhất dùng chung với các khách hàng khác. Amazon VPC thay thế EC2-Classic. Với Amazon VPC, các instance của bạn chạy trong một virtual private cloud (VPC) cô lập về mặt logic cho tài khoản AWS của bạn. | 31/07/2023 |
| [Add secondary IPv4 addresses to NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-02-nat-gateway-working-with.md#nat-gateway-edit-secondary) | Bạn có thể thêm các địa chỉ private IPv4 phụ cho public NAT gateway và private NAT gateway. Các địa chỉ IPv4 phụ tăng số cổng khả dụng, do đó tăng giới hạn số kết nối đồng thời mà workload của bạn có thể thiết lập qua một NAT gateway. | 31/01/2023 |
| [Aligning with IAM best practices](14-00-WhatsNew.md) | Cập nhật hướng dẫn cho phù hợp với các IAM best practice. Để biết thêm thông tin, xem [Security best practices in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html). | 04/01/2023 |
| [Pick the private IP address of your NAT gateway](../07%20-%20Connect%20your%20VPC/07-03-01-02-nat-gateway-working-with.md#nat-gateway-creating) | Khi tạo NAT gateway, bạn giờ có thể chọn địa chỉ private IP được gán cho NAT gateway. Trước đây, địa chỉ private IP được tự động gán từ dải địa chỉ IP của subnet. | 17/11/2022 |
| [IPv6 default gateway router configuration](../04%20-%20IP%20addressing/04-02-subnet-sizing.md) | Ba địa chỉ IPv6 giờ được dành riêng cho default VPC router sử dụng. | 11/11/2022 |
| [Transfer Elastic IP addresses](../07%20-%20Connect%20your%20VPC/07-04-02-WorkWithEIPs.md#transfer-EIPs-intro) | Bạn giờ có thể chuyển địa chỉ Elastic IP từ một tài khoản AWS sang tài khoản khác. | 31/10/2022 |
| [Network Address Usage metrics](../05%20-%20Virtual%20private%20clouds/05-09-network-address-usage.md) | Bạn có thể bật các metric Network Address Usage cho VPC để giúp lên kế hoạch và giám sát kích thước của VPC. | 04/10/2022 |
| [Publish Flow Logs to Amazon Data Firehose](../08%20-%20Monitoring/08-01-08-00-flow-logs-firehose.md) | Bạn có thể chỉ định một Amazon Data Firehose delivery stream làm đích cho dữ liệu flow log. | 08/09/2022 |
| [NAT gateway bandwidth](../07%20-%20Connect%20your%20VPC/07-03-01-01-nat-gateway-basics.md) | NAT gateway giờ hỗ trợ băng thông tới 100 Gbps (tăng từ 45 Gbps) và có thể xử lý tới 10 triệu gói tin mỗi giây (tăng từ bốn triệu gói tin). | 15/06/2022 |
| [Multiple IPv6 CIDR blocks](14-00-WhatsNew.md) | Bạn có thể liên kết tối đa năm IPv6 CIDR block với một VPC. | 12/05/2022 |
| [Reorganization](14-00-WhatsNew.md) | Sắp xếp lại tổng thể Amazon Virtual Private Cloud User Guide này. | 02/01/2022 |
| [NAT gateway IPv6 to IPv4](../07%20-%20Connect%20your%20VPC/07-03-01-05-nat-gateway-nat64-dns64.md) | NAT gateway hỗ trợ network address translation từ IPv6 sang IPv4, thường được gọi là NAT64. | 24/11/2021 |
| [IPv6-only subnets in VPCs](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md) | Bạn có thể tạo các subnet chỉ có IPv6 để khởi chạy các EC2 instance chỉ có IPv6 trong đó. | 23/11/2021 |
| [VPC Flow Logs delivery options to Amazon S3](../08%20-%20Monitoring/08-01-07-00-flow-logs-s3.md) | Bạn có thể chỉ định định dạng file log Apache Parquet, phân vùng theo giờ và các S3 prefix tương thích Hive. | 13/10/2021 |
| [Amazon EC2 Global View](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/Using_Filtering.html#global-view) | Amazon EC2 Global View cho phép bạn xem VPC, subnet, instance, security group và volume trên nhiều AWS Region trong một console duy nhất. | 01/09/2021 |
| [More specific routes](14-00-WhatsNew.md) | Bạn có thể thêm vào route table một route cụ thể hơn local route. Bạn có thể dùng các route cụ thể hơn để chuyển hướng traffic giữa các subnet trong một VPC (East-West traffic) tới một middlebox appliance. Bạn có thể đặt đích của route khớp với toàn bộ IPv4 hoặc IPv6 CIDR block của một subnet trong VPC. | 30/08/2021 |
| [Resource IDs and tagging support for security group rules](14-00-WhatsNew.md) | Bạn có thể tham chiếu các quy tắc security group bằng resource ID. Bạn cũng có thể thêm tag cho quy tắc security group. | 07/07/2021 |
| [Private NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-00-vpc-nat-gateway.md) | Bạn có thể dùng private NAT gateway cho giao tiếp private chỉ chiều ra (outbound-only) giữa các VPC hoặc giữa một VPC và mạng on-premises. | 10/06/2021 |
| [Tag on create](14-00-WhatsNew.md) | Bạn có thể thêm tag khi tạo VPC, DHCP options, internet gateway, egress-only gateway, network ACL và security group. | 30/06/2020 |
| [Managed prefix lists](../04%20-%20IP%20addressing/04-04-00-managed-prefix-lists.md) | Bạn có thể tạo và quản lý một tập CIDR block trong prefix list. | 29/06/2020 |
| [Flow logs enhancements](../08%20-%20Monitoring/08-01-00-flow-logs.md) | Có các flow log field mới, và bạn có thể chỉ định định dạng tùy chỉnh cho các flow log publish tới CloudWatch Logs. | 04/05/2020 |
| [Tagging support for flow logs](../08%20-%20Monitoring/08-01-05-working-with-flow-logs.md#modify-tags-flow-logs) | Bạn có thể thêm tag cho flow log. | 16/03/2020 |
| [Tag on NAT gateway creation](../07%20-%20Connect%20your%20VPC/07-03-01-02-nat-gateway-working-with.md#nat-gateway-creating) | Bạn có thể thêm tag khi tạo NAT gateway. | 09/03/2020 |
| [Maximum aggregation interval for flow logs](../08%20-%20Monitoring/08-01-02-flow-log-records.md#flow-logs-aggregration-interval) | Bạn có thể chỉ định khoảng thời gian tối đa mà một flow được ghi lại và gộp thành một flow log record. | 04/02/2020 |
| [Network border group configuration](14-00-WhatsNew.md) | Bạn có thể cấu hình network border group cho VPC từ Amazon VPC console. | 22/01/2020 |
| [Gateway route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md#gateway-route-table) | Bạn có thể liên kết một route table với một gateway và định tuyến inbound VPC traffic tới một network interface cụ thể trong VPC. | 03/12/2019 |
| [Flow logs enhancements](../08%20-%20Monitoring/08-01-00-flow-logs.md) | Bạn có thể chỉ định định dạng tùy chỉnh cho flow log và chọn các field trả về trong flow log record. | 11/09/2019 |
| [VPC Sharing](../05%20-%20Virtual%20private%20clouds/05-10-00-vpc-sharing.md) | Bạn có thể chia sẻ các subnet trong cùng một VPC với nhiều tài khoản trong cùng tổ chức AWS. | 27/11/2018 |
| [Create default subnet](../05%20-%20Virtual%20private%20clouds/05-03-03-work-with-default-vpc.md#create-default-subnet) | Bạn có thể tạo default subnet trong một Availability Zone chưa có. | 09/11/2017 |
| [Tagging support for NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-02-nat-gateway-working-with.md#nat-gateway-tagging) | Bạn có thể gắn tag cho NAT gateway. | 07/09/2017 |
| [Amazon CloudWatch metrics for NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-07-00-vpc-nat-gateway-cloudwatch.md) | Bạn có thể xem các CloudWatch metric cho NAT gateway. | 07/09/2017 |
| [Security group rule descriptions](../09%20-%20Security/09-05-01-security-group-rules.md) | Bạn có thể thêm mô tả cho quy tắc security group. | 31/08/2017 |
| [Secondary IPv4 CIDR blocks for your VPC](14-00-WhatsNew.md) | Bạn có thể thêm nhiều IPv4 CIDR block vào VPC. | 29/08/2017 |
| [Recover Elastic IP addresses](../07%20-%20Connect%20your%20VPC/07-04-02-WorkWithEIPs.md) | Nếu bạn release một địa chỉ Elastic IP, bạn có thể khôi phục được nó. | 11/08/2017 |
| [Create default VPC](../05%20-%20Virtual%20private%20clouds/05-03-03-work-with-default-vpc.md#create-default-vpc) | Bạn có thể tạo một default VPC mới nếu xóa default VPC hiện có. | 27/07/2017 |
| [IPv6 support](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md) | Bạn có thể liên kết một IPv6 CIDR block với VPC và gán địa chỉ IPv6 cho tài nguyên trong VPC. | 01/12/2016 |
| [DNS resolution support for non-RFC 1918 IP address ranges](14-00-WhatsNew.md) | Amazon DNS server giờ có thể phân giải các private DNS hostname thành địa chỉ private IP cho mọi không gian địa chỉ. | 24/10/2016 |
| [NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-00-vpc-nat-gateway.md) | Bạn có thể tạo NAT gateway trong một public subnet và cho phép instance trong private subnet khởi tạo outbound traffic tới internet hoặc các dịch vụ AWS khác. | 17/12/2015 |
| [VPC flow logs](../08%20-%20Monitoring/08-01-00-flow-logs.md) | Bạn có thể tạo flow log để ghi lại thông tin về IP traffic đi tới và đi từ các network interface trong VPC. | 10/06/2015 |
| [ClassicLink](14-00-WhatsNew.md) | Bạn có thể dùng ClassicLink để liên kết EC2-Classic instance với một VPC trong tài khoản. Bạn có thể liên kết các VPC security group với EC2-Classic instance, cho phép giao tiếp giữa EC2-Classic instance và các instance trong VPC bằng địa chỉ private IP. | 07/01/2015 |
| [Use private hosted zones](../05%20-%20Virtual%20private%20clouds/05-08-01-AmazonDNS-concepts.md#vpc-private-hosted-zones) | Bạn có thể truy cập tài nguyên trong VPC bằng các tên miền DNS tùy chỉnh mà bạn định nghĩa trong một private hosted zone ở Route 53. | 05/11/2014 |
| [Modify a subnet's public IP addressing attribute](../06%20-%20Subnets/06-03-subnet-public-ip.md) | Bạn có thể sửa thuộc tính public IP addressing của subnet để cho biết các instance khởi chạy trong subnet đó có nhận địa chỉ public IP hay không. | 21/06/2014 |
| [Assigning a public IP address](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md#vpc-public-ip) | Bạn có thể gán địa chỉ public IP cho instance khi khởi chạy. | 20/08/2013 |
| [Enabling DNS hostnames and disabling DNS resolution](../05%20-%20Virtual%20private%20clouds/05-08-00-vpc-dns.md) | Bạn có thể sửa các mặc định của VPC, tắt DNS resolution và bật DNS hostname. | 11/03/2013 |
| [VPC Everywhere](14-00-WhatsNew.md) | Thêm hỗ trợ VPC ở năm AWS Region, VPC ở nhiều Availability Zone, nhiều VPC cho mỗi tài khoản AWS, và nhiều VPN connection cho mỗi VPC. | 03/08/2011 |
| [Dedicated Instances](14-00-WhatsNew.md) | Dedicated Instances là các Amazon EC2 instance khởi chạy trong VPC, chạy trên phần cứng dành riêng cho một khách hàng. | 27/03/2011 |
