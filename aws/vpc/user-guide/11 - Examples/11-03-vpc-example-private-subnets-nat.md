# Example: VPC with servers in private subnets and NAT

> Nguồn: **Amazon VPC User Guide — Example: VPC with servers in private subnets and NAT**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-private-subnets-nat.html>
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

Ví dụ này minh họa cách tạo một VPC bạn có thể dùng cho các server trong môi trường production. Để tăng khả năng phục hồi, bạn triển khai server ở hai Availability Zone, bằng một Auto Scaling group và một Application Load Balancer. Để tăng bảo mật, bạn triển khai server trong private subnet. Các server nhận request qua load balancer. Các server có thể kết nối internet bằng NAT gateway. Để tăng khả năng phục hồi, bạn triển khai NAT gateway ở cả hai Availability Zone.

---

<a id="overview-vpc-private-subnets-nat"></a>

## 0. Tổng quan

**📘 Theo docs AWS**

Sơ đồ sau cho cái nhìn tổng quan về các tài nguyên trong ví dụ này. VPC có public subnet và private subnet ở hai Availability Zone. Mỗi public subnet chứa một NAT gateway và một load balancer node. Các server chạy trong private subnet, được khởi chạy và terminate bằng Auto Scaling group, và nhận traffic từ load balancer. Các server có thể kết nối internet bằng NAT gateway. Các server có thể kết nối tới Amazon S3 bằng gateway VPC endpoint.

![VPC có các subnet ở hai Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-example-private-subnets.png)

<a id="routing-vpc-private-subnets-nat"></a>

### 0.1. Routing

Khi bạn tạo VPC này bằng Amazon VPC console, AWS tạo một route table cho các public subnet với các local route và các route tới internet gateway. AWS cũng tạo một route table cho các private subnet với các local route, và các route tới NAT gateway, egress-only internet gateway và gateway VPC endpoint.

Sau đây là ví dụ về route table của các public subnet, có route cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4 thay vì subnet dual stack, route table chỉ gồm các route IPv4.

| Đích | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *2001:db8:1234:1a00::/56* | local |
| 0.0.0.0/0 | *igw-id* |
| ::/0 | *igw-id* |

Sau đây là ví dụ về route table của một trong các private subnet, có route cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4, route table chỉ gồm các route IPv4. Route cuối cùng gửi traffic có đích là Amazon S3 tới gateway VPC endpoint.

| Đích | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *2001:db8:1234:1a00::/56* | local |
| 0.0.0.0/0 | *nat-gateway-id* |
| ::/0 | *eigw-id* |
| *s3-prefix-list-id* | *s3-gateway-id* |

<a id="security-vpc-private-subnets-nat"></a>

### 0.2. Bảo mật

Sau đây là ví dụ về các quy tắc bạn có thể tạo cho security group liên kết với server. Security group phải cho phép traffic từ load balancer qua listener port và giao thức. Nó cũng phải cho phép health check traffic.

| Nguồn | Giao thức | Dải cổng | Ghi chú |
| --- | --- | --- | --- |
| *ID của security group của load balancer* | *giao thức của listener* | *listener port* | Cho phép inbound traffic từ load balancer trên listener port |
| *ID của security group của load balancer* | *giao thức health check* | *health check port* | Cho phép inbound health check traffic từ load balancer |

---

<a id="create-vpc-private-subnets-nat"></a>

## 1. Tạo VPC

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC có public subnet và private subnet ở hai Availability Zone, và một NAT gateway ở mỗi Availability Zone.

**Tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trên dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. **Cấu hình VPC**
   1. Với **Name tag auto-generation**, nhập tên cho VPC.
   1. Với **IPv4 CIDR block**, bạn có thể giữ gợi ý mặc định, hoặc nhập CIDR block mà ứng dụng hoặc mạng của bạn cần.
   1. Nếu ứng dụng giao tiếp bằng địa chỉ IPv6, chọn **IPv6 CIDR block**, **Amazon-provided IPv6 CIDR block**.
1. **Cấu hình các subnet**
   1. Với **Number of Availability Zones**, chọn **2** để có thể khởi chạy instance ở nhiều Availability Zone, tăng khả năng phục hồi.
   1. Với **Number of public subnets**, chọn **2**.
   1. Với **Number of private subnets**, chọn **2**.
   1. Bạn có thể giữ CIDR block mặc định cho public subnet, hoặc mở **Customize subnet CIDR blocks** và nhập một CIDR block. Để biết thêm thông tin, xem [Subnet CIDR blocks](../04%20-%20IP%20addressing/04-02-subnet-sizing.md).
1. Với **NAT gateways**, chọn **1 per AZ** để tăng khả năng phục hồi.
1. Nếu ứng dụng giao tiếp bằng địa chỉ IPv6, với **Egress only internet gateway**, chọn **Yes**.
1. Với **VPC endpoints**, nếu các instance phải truy cập một S3 bucket, giữ mặc định **S3 Gateway**. Nếu không, các instance trong private subnet không truy cập được Amazon S3. Tùy chọn này không mất phí, nên bạn có thể giữ mặc định nếu có thể sẽ dùng S3 bucket về sau. Nếu chọn **None**, bạn luôn có thể thêm gateway VPC endpoint sau này.
1. Với **DNS options**, bỏ chọn **Enable DNS hostnames**.
1. Chọn **Create VPC**.

---

<a id="deploy-private-subnets"></a>

## 2. Triển khai ứng dụng

**📘 Theo docs AWS**

Lý tưởng nhất là bạn đã thử xong server trong môi trường development hoặc test, và đã tạo các script hoặc image sẽ dùng để triển khai ứng dụng trong production.

Bạn có thể dùng [Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/autoscaling/ec2/userguide/) để triển khai server ở nhiều Availability Zone và duy trì năng lực server tối thiểu mà ứng dụng cần.

**Khởi chạy instance bằng Auto Scaling group**

1. Tạo launch template để chỉ định thông tin cấu hình cần cho việc khởi chạy EC2 instance bằng Amazon EC2 Auto Scaling. Để xem hướng dẫn từng bước, xem [Create a launch template for your Auto Scaling group](https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-launch-template.html) trong *Amazon EC2 Auto Scaling User Guide*.
1. Tạo Auto Scaling group, là một tập hợp EC2 instance có kích thước tối thiểu, tối đa và mong muốn. Để xem hướng dẫn từng bước, xem [Create an Auto Scaling group using a launch template](https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-asg-launch-template.html) trong *Amazon EC2 Auto Scaling User Guide*.
1. Tạo load balancer, thành phần phân phối đều traffic trên các instance trong Auto Scaling group, và gắn load balancer vào Auto Scaling group. Để biết thêm thông tin, xem [Elastic Load Balancing User Guide](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/) và [Use Elastic Load Balancing](https://docs.aws.amazon.com/autoscaling/ec2/userguide/autoscaling-load-balancer.html) trong *Amazon EC2 Auto Scaling User Guide*.

---

<a id="test-private-subnets"></a>

## 3. Kiểm thử cấu hình

**📘 Theo docs AWS**

Sau khi triển khai xong ứng dụng, bạn có thể kiểm thử nó. Nếu ứng dụng không gửi hay nhận được traffic như mong đợi, bạn có thể dùng Reachability Analyzer để hỗ trợ xử lý sự cố. Ví dụ, Reachability Analyzer có thể xác định các vấn đề cấu hình của route table hoặc security group. Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).

---

<a id="clean-up-private-subnets"></a>

## 4. Dọn dẹp

**📘 Theo docs AWS**

Khi không còn dùng cấu hình này, bạn có thể xóa nó. Trước khi xóa được VPC, bạn phải xóa Auto Scaling group, terminate các instance, xóa các NAT gateway và xóa load balancer. Để biết thêm thông tin, xem [Delete your VPC](../05%20-%20Virtual%20private%20clouds/05-12-delete-vpc.md).
