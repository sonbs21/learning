# Example: VPC for a test environment

> Nguồn: **Amazon VPC User Guide — Example: VPC for a test environment**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-dev-test.html>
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

Ví dụ này minh họa cách tạo một VPC bạn có thể dùng làm môi trường development hoặc test. Vì VPC này không dành cho production, không cần triển khai server ở nhiều Availability Zone. Để giữ chi phí và độ phức tạp thấp, bạn có thể triển khai server trong một Availability Zone.

---

<a id="overview-vpc-one-public-subnet"></a>

## 0. Tổng quan

**📘 Theo docs AWS**

Sơ đồ sau cho cái nhìn tổng quan về các tài nguyên trong ví dụ này. VPC có một public subnet trong một Availability Zone và một internet gateway. Server là một EC2 instance chạy trong public subnet. Security group của instance cho phép SSH traffic từ máy tính của bạn, cùng mọi traffic khác mà hoạt động development hoặc test của bạn cần.

![VPC có một public subnet trong một Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-example-dev-test.png)

<a id="routing-vpc-one-public-subnet"></a>

### 0.1. Routing

Khi bạn tạo VPC này bằng Amazon VPC console, AWS tạo một route table cho public subnet với các local route và các route tới internet gateway. Sau đây là ví dụ về route table có route cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4 thay vì subnet dual stack, route table chỉ có các route IPv4.

| Đích | Target |
| --- | --- |
| *10.0.0.0/16* | local |
| *2001:db8:1234:1a00::/56* | local |
| 0.0.0.0/0 | *igw-id* |
| ::/0 | *igw-id* |

<a id="security-vpc-one-public-subnet"></a>

### 0.2. Bảo mật

Với cấu hình ví dụ này, bạn phải tạo một security group cho instance, cho phép traffic mà ứng dụng cần. Ví dụ, bạn có thể cần thêm quy tắc cho phép SSH traffic từ máy tính của bạn hoặc HTTP traffic từ mạng của bạn.

Sau đây là các quy tắc inbound ví dụ của một security group, có quy tắc cho cả IPv4 và IPv6. Nếu bạn tạo subnet chỉ có IPv4 thay vì subnet dual stack, bạn chỉ cần các quy tắc cho IPv4.

| Nguồn | Giao thức | Dải cổng | Mô tả |
| --- | --- | --- | --- |
| 0.0.0.0/0 | TCP | 80 | Cho phép truy cập HTTP inbound từ mọi địa chỉ IPv4 |
| ::/0 | TCP | 80 | Cho phép truy cập HTTP inbound từ mọi địa chỉ IPv6 |
| 0.0.0.0/0 | TCP | 443 | Cho phép truy cập HTTPS inbound từ mọi địa chỉ IPv4 |
| ::/0 | TCP | 443 | Cho phép truy cập HTTPS inbound từ mọi địa chỉ IPv6 |
| *Dải địa chỉ public IPv4 của mạng bạn* | TCP | 22 | (Tùy chọn) Cho phép truy cập SSH inbound từ các địa chỉ IPv4 trong mạng của bạn |
| *Dải địa chỉ IPv6 của mạng bạn* | TCP | 22 | (Tùy chọn) Cho phép truy cập SSH inbound từ các địa chỉ IPv6 trong mạng của bạn |
| *Dải địa chỉ public IPv4 của mạng bạn* | TCP | 3389 | (Tùy chọn) Cho phép truy cập RDP inbound từ các địa chỉ IPv4 trong mạng của bạn |
| *Dải địa chỉ IPv6 của mạng bạn* | TCP | 3389 | (Tùy chọn) Cho phép truy cập RDP inbound từ các địa chỉ IPv6 trong mạng của bạn |

---

<a id="create-vpc-one-public-subnet"></a>

## 1. Tạo VPC

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC có public subnet trong một Availability Zone. Cấu hình này phù hợp cho môi trường development hoặc test.

**Tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trên dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. **Cấu hình VPC**
   1. Với **Name tag auto-generation**, nhập tên cho VPC.
   1. Với **IPv4 CIDR block**, bạn có thể giữ gợi ý mặc định, hoặc nhập CIDR block mà ứng dụng hoặc mạng của bạn cần. Để biết thêm thông tin, xem [VPC CIDR blocks](../04%20-%20IP%20addressing/04-01-vpc-cidr-blocks.md).
   1. (Tùy chọn) Nếu ứng dụng giao tiếp bằng địa chỉ IPv6, chọn **IPv6 CIDR block**, **Amazon-provided IPv6 CIDR block**.
1. **Cấu hình các subnet**
   1. Với **Number of Availability Zones**, chọn **1**. Bạn có thể giữ Availability Zone mặc định, hoặc mở **Customize AZs** và chọn một Availability Zone.
   1. Với **Number of public subnets**, chọn **1**.
   1. Với **Number of private subnets**, chọn **0**.
   1. Bạn có thể giữ CIDR block mặc định cho public subnet, hoặc mở **Customize subnet CIDR blocks** và nhập một CIDR block. Để biết thêm thông tin, xem [Subnet CIDR blocks](../04%20-%20IP%20addressing/04-02-subnet-sizing.md).
1. Với **NAT gateways**, giữ giá trị mặc định **None**.
1. Với **VPC endpoints**, chọn **None**. Gateway VPC endpoint cho S3 chỉ được dùng để truy cập Amazon S3 từ private subnet.
1. Với **DNS options**, giữ cả hai tùy chọn được chọn. Nhờ vậy, instance sẽ nhận một public DNS hostname tương ứng với địa chỉ public IP của nó.
1. Chọn **Create VPC**.

---

<a id="deploy-dev-test"></a>

## 2. Triển khai ứng dụng

**📘 Theo docs AWS**

Có nhiều cách triển khai EC2 instance. Ví dụ:

- [Amazon EC2 launch instance wizard](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html)
- [Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/autoscaling/ec2/userguide/)
- [AWS CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/)
- [Amazon Elastic Container Service (Amazon ECS)](https://docs.aws.amazon.com/ecs/)

Sau khi triển khai một EC2 instance, bạn có thể kết nối tới instance, cài phần mềm ứng dụng cần, rồi tạo một image để dùng về sau. Để biết thêm thông tin, xem [Create an AMI](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/creating-an-ami-ebs.html) trong *Amazon EC2 User Guide*. Bạn cũng có thể dùng [EC2 Image Builder](https://aws.amazon.com/image-builder/) để tạo và quản lý Amazon Machine Image (AMI).

---

<a id="test-dev-test"></a>

## 3. Kiểm thử cấu hình

**📘 Theo docs AWS**

Sau khi triển khai xong ứng dụng, bạn có thể kiểm thử nó. Nếu không kết nối được tới EC2 instance, hoặc ứng dụng không gửi hay nhận được traffic như mong đợi, bạn có thể dùng Reachability Analyzer để hỗ trợ xử lý sự cố. Ví dụ, Reachability Analyzer có thể xác định các vấn đề cấu hình của route table hoặc security group. Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).

---

<a id="clean-up-dev-test"></a>

## 4. Dọn dẹp

**📘 Theo docs AWS**

Khi không còn dùng cấu hình này, bạn có thể xóa nó. Trước khi xóa được VPC, bạn phải terminate instance. Để biết thêm thông tin, xem [Delete your VPC](../05%20-%20Virtual%20private%20clouds/05-12-delete-vpc.md).
