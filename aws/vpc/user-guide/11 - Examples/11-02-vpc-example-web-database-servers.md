# Example: VPC for web and database servers

> Nguồn: **Amazon VPC User Guide — Example: VPC for web and database servers**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-web-database-servers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
0. [Tổng quan](#0-tổng-quan)
1. [Tạo VPC](#1-tạo-vpc)
2. [Triển khai ứng dụng](#2-triển-khai-ứng-dụng)
3. [Kiểm thử cấu hình](#3-kiểm-thử-cấu-hình)
4. [Dọn dẹp](#4-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ví dụ này minh họa cách tạo một VPC bạn có thể dùng cho kiến trúc hai tầng trong môi trường production. Để tăng khả năng phục hồi, bạn triển khai server ở hai Availability Zone.

---

<a id="overview-vpc-public-private-subnets-multi-az"></a>

## 0. Tổng quan

**📘 Theo docs AWS**

Sơ đồ sau cho cái nhìn tổng quan về các tài nguyên trong ví dụ này. VPC có public subnet và private subnet ở hai Availability Zone. Các web server chạy trong public subnet và nhận traffic từ client qua load balancer. Security group của web server cho phép traffic từ load balancer. Các database server chạy trong private subnet và nhận traffic từ web server. Security group của database server cho phép traffic từ web server. Các database server có thể kết nối tới Amazon S3 bằng gateway VPC endpoint.

![VPC có các subnet ở hai Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-example-web-database.png)

<a id="routing-vpc-public-private-subnets-multi-az"></a>

### 0.1. Routing

Khi bạn tạo VPC này bằng Amazon VPC console, AWS tạo một route table cho các public subnet với các local route và các route tới internet gateway, và một route table cho mỗi private subnet với các local route và một route tới gateway VPC endpoint.

Sau đây là ví dụ về route table của các public subnet, có route cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4 thay vì subnet dual stack, route table chỉ có các route IPv4.

| Đích | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *2001:db8:1234:1a00::/56* | local |
| 0.0.0.0/0 | *igw-id* |
| ::/0 | *igw-id* |

Sau đây là ví dụ về route table của các private subnet, có local route cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4, route table chỉ có route IPv4. Route cuối cùng gửi traffic có đích là Amazon S3 tới gateway VPC endpoint.

| Đích | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *2001:db8:1234:1a00::/56* | local |
| *s3-prefix-list-id* | *s3-gateway-id* |

<a id="security-vpc-public-private-subnets-multi-az"></a>

### 0.2. Bảo mật

Với cấu hình ví dụ này, bạn tạo một security group cho load balancer, một security group cho web server và một security group cho database server.

**Load balancer**

Security group của Application Load Balancer hoặc Network Load Balancer phải cho phép inbound traffic từ client trên listener port của load balancer. Để nhận traffic từ mọi nơi trên internet, chỉ định 0.0.0.0/0 làm nguồn. Security group của load balancer cũng phải cho phép outbound traffic từ load balancer tới các target instance trên listener port và health check port của instance.

**Web server**

Các quy tắc security group sau cho phép web server nhận HTTP và HTTPS traffic từ load balancer. Bạn có thể tùy chọn cho phép web server nhận SSH hoặc RDP traffic từ mạng của bạn. Web server có thể gửi SQL hoặc MySQL traffic tới database server.

| Nguồn | Giao thức | Dải cổng | Mô tả |
| --- | --- | --- | --- |
| *ID của security group của load balancer* | TCP | 80 | Cho phép truy cập HTTP inbound từ load balancer |
| *ID của security group của load balancer* | TCP | 443 | Cho phép truy cập HTTPS inbound từ load balancer |
| *Dải địa chỉ public IPv4 của mạng bạn* | TCP | 22 | (Tùy chọn) Cho phép truy cập SSH inbound từ các địa chỉ IPv4 trong mạng của bạn |
| *Dải địa chỉ IPv6 của mạng bạn* | TCP | 22 | (Tùy chọn) Cho phép truy cập SSH inbound từ các địa chỉ IPv6 trong mạng của bạn |
| *Dải địa chỉ public IPv4 của mạng bạn* | TCP | 3389 | (Tùy chọn) Cho phép truy cập RDP inbound từ các địa chỉ IPv4 trong mạng của bạn |
| *Dải địa chỉ IPv6 của mạng bạn* | TCP | 3389 | (Tùy chọn) Cho phép truy cập RDP inbound từ các địa chỉ IPv6 trong mạng của bạn |

| Đích | Giao thức | Dải cổng | Mô tả |
| --- | --- | --- | --- |
| *ID của security group của các instance chạy Microsoft SQL Server* | TCP | 1433 | Cho phép truy cập Microsoft SQL Server outbound tới database server |
| *ID của security group của các instance chạy MySQL* | TCP | 3306 | Cho phép truy cập MySQL outbound tới database server |

**Database server**

Các quy tắc security group sau cho phép database server nhận các request đọc và ghi từ web server.

| Nguồn | Giao thức | Dải cổng | Ghi chú |
| --- | --- | --- | --- |
| *ID của security group của web server* | TCP | 1433 | Cho phép truy cập Microsoft SQL Server inbound từ web server |
| *ID của security group của web server* | TCP | 3306 | Cho phép truy cập MySQL Server inbound từ web server |

| Đích | Giao thức | Dải cổng | Ghi chú |
| --- | --- | --- | --- |
| 0.0.0.0/0 | TCP | 80 | Cho phép truy cập HTTP outbound ra internet qua IPv4 |
| 0.0.0.0/0 | TCP | 443 | Cho phép truy cập HTTPS outbound ra internet qua IPv4 |

Để biết thêm về security group cho các Amazon RDS DB instance, xem [Controlling access with security groups](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Overview.RDSSecurityGroups.html) trong *Amazon RDS User Guide*.

**💡 Giải thích thêm**

- Security group của database server mở outbound 80 và 443 ra internet, nhưng route table của private subnet ở trên chỉ có local route và route tới S3, và bước tạo VPC để **NAT gateways** là **None**. Vì vậy, với đúng cấu hình này, database server chưa ra được internet: security group cho phép nhưng không có route nào dẫn ra.

---

<a id="create-vpc-public-private-subnets-multi-az"></a>

## 1. Tạo VPC

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC có public subnet và private subnet ở hai Availability Zone.

**Tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trên dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. Cấu hình VPC:
   1. Giữ **Name tag auto-generation** được chọn để tạo Name tag cho các tài nguyên VPC, hoặc bỏ chọn để tự cung cấp Name tag cho các tài nguyên VPC.
   1. Với **IPv4 CIDR block**, bạn có thể giữ gợi ý mặc định, hoặc nhập CIDR block mà ứng dụng hoặc mạng của bạn cần. Để biết thêm thông tin, xem [VPC CIDR blocks](../04%20-%20IP%20addressing/04-01-vpc-cidr-blocks.md).
   1. (Tùy chọn) Nếu ứng dụng giao tiếp bằng địa chỉ IPv6, chọn **IPv6 CIDR block**, **Amazon-provided IPv6 CIDR block**.
   1. Chọn một tùy chọn **Tenancy**. Tùy chọn này xác định EC2 instance bạn khởi chạy trong VPC sẽ chạy trên phần cứng dùng chung với các tài khoản AWS khác hay trên phần cứng dành riêng cho bạn. Nếu chọn tenancy của VPC là `Default`, EC2 instance khởi chạy trong VPC này dùng thuộc tính tenancy được chỉ định khi bạn khởi chạy instance. Để biết thêm thông tin, xem [Launch an instance using defined parameters](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html) trong *Amazon EC2 User Guide*. Nếu chọn tenancy của VPC là `Dedicated`, các instance luôn chạy dưới dạng [Dedicated Instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html) trên phần cứng dành riêng cho bạn.
1. Cấu hình các subnet:
   1. Với **Number of Availability Zones**, chọn **2** để có thể khởi chạy instance ở hai Availability Zone, tăng khả năng phục hồi.
   1. Với **Number of public subnets**, chọn **2**.
   1. Với **Number of private subnets**, chọn **2**.
   1. Bạn có thể giữ các CIDR block mặc định cho subnet, hoặc mở **Customize subnets CIDR blocks** và nhập một CIDR block. Để biết thêm thông tin, xem [Subnet CIDR blocks](../04%20-%20IP%20addressing/04-02-subnet-sizing.md).
1. Với **NAT gateways**, giữ giá trị mặc định **None**.
1. Với **VPC endpoints**, giữ giá trị mặc định **S3 Gateway**. Dù không có tác dụng trừ khi bạn truy cập một S3 bucket, việc bật VPC endpoint này không mất phí.
1. Với **DNS options**, giữ cả hai tùy chọn được chọn. Nhờ vậy, web server sẽ nhận các public DNS hostname tương ứng với địa chỉ public IP của chúng.
1. Chọn **Create VPC**.

---

<a id="deploy-web-database-servers"></a>

## 2. Triển khai ứng dụng

**📘 Theo docs AWS**

Lý tưởng nhất là bạn đã thử web server và database server trong môi trường development hoặc test, và đã tạo các script hoặc image sẽ dùng để triển khai ứng dụng trong production.

Bạn có thể dùng EC2 instance cho web server. Có nhiều cách triển khai EC2 instance. Ví dụ:

- [Amazon EC2 launch instance wizard](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html)
- [AWS CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/)
- [Amazon Elastic Container Service (Amazon ECS)](https://docs.aws.amazon.com/ecs/)

Để tăng tính sẵn sàng, bạn có thể dùng [Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/autoscaling/ec2/userguide/) để triển khai server ở nhiều Availability Zone và duy trì năng lực server tối thiểu mà ứng dụng cần.

Bạn có thể dùng [Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/) để phân phối đều traffic trên các server. Bạn có thể gắn load balancer vào một Auto Scaling group.

Bạn có thể dùng EC2 instance cho database server, hoặc một trong các loại database chuyên dụng của AWS. Để biết thêm thông tin, xem [Databases on AWS: How to choose](https://docs.aws.amazon.com/documentation/latest/databases-on-aws-how-to-choose/).

---

<a id="test-web-database-servers"></a>

## 3. Kiểm thử cấu hình

**📘 Theo docs AWS**

Sau khi triển khai xong ứng dụng, bạn có thể kiểm thử nó. Nếu ứng dụng không gửi hay nhận được traffic như mong đợi, bạn có thể dùng Reachability Analyzer để hỗ trợ xử lý sự cố. Ví dụ, Reachability Analyzer có thể xác định các vấn đề cấu hình của route table hoặc security group. Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).

---

<a id="clean-up-web-database-servers"></a>

## 4. Dọn dẹp

**📘 Theo docs AWS**

Khi không còn dùng cấu hình này, bạn có thể xóa nó. Trước khi xóa được VPC, bạn phải terminate các instance và xóa load balancer. Để biết thêm thông tin, xem [Delete your VPC](../05%20-%20Virtual%20private%20clouds/05-12-delete-vpc.md).
