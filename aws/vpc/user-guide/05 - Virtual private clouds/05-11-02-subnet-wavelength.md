# Subnets in AWS Wavelength

> Nguồn: **Amazon VPC User Guide — Subnets in AWS Wavelength**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-wavelength.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các điểm cần cân nhắc khi dùng nhiều Wavelength Zone](#1-các-điểm-cần-cân-nhắc-khi-dùng-nhiều-wavelength-zone)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*AWS Wavelength* cho phép developer xây dựng các ứng dụng có độ trễ cực thấp tới thiết bị di động và người dùng cuối. Wavelength triển khai các dịch vụ compute và lưu trữ tiêu chuẩn của AWS tới rìa mạng 5G của các nhà mạng viễn thông. Developer có thể mở rộng một virtual private cloud (VPC) tới một hoặc nhiều Wavelength Zone, rồi dùng các tài nguyên AWS như Amazon EC2 instance để chạy các ứng dụng cần độ trễ cực thấp và kết nối tới các dịch vụ AWS trong Region.

Để dùng Wavelength Zone, trước tiên bạn phải đăng ký sử dụng (opt in) Zone đó. Tiếp theo, tạo một subnet trong Wavelength Zone. Bạn có thể tạo Amazon EC2 instance, Amazon EBS volume, Amazon VPC subnet và carrier gateway trong Wavelength Zone. Bạn cũng có thể dùng các dịch vụ điều phối hoặc làm việc với EC2, EBS và VPC, chẳng hạn Amazon EC2 Auto Scaling, Amazon EKS cluster, Amazon ECS cluster, Amazon EC2 Systems Manager, Amazon CloudWatch, AWS CloudTrail và CloudFormation. Các dịch vụ trong Wavelength là một phần của VPC được kết nối tới một AWS Region qua đường truyền tin cậy, băng thông cao, để dễ dàng truy cập các dịch vụ như Amazon DynamoDB và Amazon RDS.

Các quy tắc sau áp dụng cho Wavelength Zone:

- Một VPC mở rộng tới Wavelength Zone khi bạn tạo một subnet trong VPC và liên kết nó với Wavelength Zone.
- Theo mặc định, mọi subnet bạn tạo trong một VPC trải tới Wavelength Zone đều kế thừa main route table của VPC, gồm cả local route.
- Khi bạn khởi chạy một EC2 instance trong subnet ở Wavelength Zone, bạn gán cho nó một địa chỉ carrier IP. Carrier gateway dùng địa chỉ này cho traffic từ interface ra internet hoặc tới thiết bị di động. Carrier gateway dùng NAT để dịch địa chỉ, rồi gửi traffic tới đích. Traffic từ mạng của nhà mạng viễn thông đi qua carrier gateway.
- Bạn có thể đặt target của VPC route table, hoặc của subnet route table trong Wavelength Zone, là một carrier gateway; việc này cho phép inbound traffic từ mạng nhà mạng ở một vị trí cụ thể, và outbound traffic tới mạng nhà mạng và internet. Để biết thêm về các tùy chọn định tuyến trong Wavelength Zone, xem [Routing](https://docs.aws.amazon.com/wavelength/latest/developerguide/how-wavelengths-work.html#wavelength-routing-overview) trong *AWS Wavelength Developer Guide*.
- Subnet trong Wavelength Zone có cùng các thành phần mạng như subnet trong Availability Zone, gồm địa chỉ IPv4, DHCP option set và network ACL.
- Bạn không thể tạo transit gateway attachment tới một subnet trong Wavelength Zone. Thay vào đó, tạo attachment qua một subnet trong Availability Zone mẹ, rồi định tuyến traffic tới các đích mong muốn qua transit gateway. Xem ví dụ ở phần tiếp theo.

---

<a id="multiple-wavelength-zones"></a>

## 1. Các điểm cần cân nhắc khi dùng nhiều Wavelength Zone

**📘 Theo docs AWS**

Các EC2 instance ở những Wavelength Zone khác nhau trong cùng một VPC không được phép giao tiếp với nhau. Nếu cần giao tiếp giữa các Wavelength Zone, AWS khuyến nghị dùng nhiều VPC, mỗi Wavelength Zone một VPC. Bạn có thể dùng transit gateway để kết nối các VPC. Cấu hình này cho phép các instance trong các Wavelength Zone giao tiếp với nhau.

Traffic giữa các Wavelength Zone đi qua AWS Region. Để biết thêm thông tin, xem [AWS Transit Gateway](https://aws.amazon.com/transit-gateway/).

Sơ đồ ở cuối mục cho thấy cách cấu hình mạng để các instance ở hai Wavelength Zone khác nhau giao tiếp được. Bạn có hai Wavelength Zone (Wavelength Zone A và Wavelength Zone B). Bạn cần tạo các tài nguyên sau để bật giao tiếp:

- Với mỗi Wavelength Zone, một subnet trong Availability Zone mẹ của Wavelength Zone đó. Trong ví dụ, bạn tạo subnet 1 và subnet 2. Để biết cách tạo subnet, xem [Create a subnet](../06%20-%20Subnets/06-01-create-subnets.md). Dùng lệnh [describe-availability-zones](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-availability-zones.html) để tìm zone mẹ.
- Một transit gateway. Transit gateway kết nối các VPC. Để biết cách tạo transit gateway, xem [Create a transit gateway](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-transit-gateways.html#create-tgw) trong *Amazon VPC Transit Gateways Guide*.
- Với mỗi VPC, một VPC attachment tới transit gateway trong Availability Zone mẹ của Wavelength Zone. Để biết thêm thông tin, xem [Transit gateway attachments to a VPC](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-vpc-attachments.html) trong *Amazon VPC Transit Gateways Guide*.
- Các entry cho mỗi VPC trong transit gateway route table. Để biết cách tạo route cho transit gateway, xem [Transit gateway route tables](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-route-tables.html) trong *Amazon VPC Transit Gateways Guide*.
- Với mỗi VPC, một entry trong VPC route table có destination là CIDR của VPC kia, và target là ID của transit gateway. Để biết thêm thông tin, xem [Routing for a transit gateway](../06%20-%20Subnets/06-05-05-route-table-options.md#route-tables-tgw).

  Trong ví dụ, route table của VPC 1 có entry sau:

  | Destination | Target |
  | --- | --- |
  | 10.1.0.0/24 | tgw-22222222222222222 |

  Route table của VPC 2 có entry sau:

  | Destination | Target |
  | --- | --- |
  | 10.0.0.0/24 | tgw-22222222222222222 |

![Nhiều Wavelength Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/mult-wavelength-zones.png)
