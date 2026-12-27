# Infrastructure security in Amazon VPC

> Nguồn: **Amazon VPC User Guide — Infrastructure security in Amazon VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/infrastructure-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cô lập mạng](#1-cô-lập-mạng)
2. [Kiểm soát network traffic](#2-kiểm-soát-network-traffic)
3. [So sánh security group và network ACL](#3-so-sánh-security-group-và-network-acl)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Là một dịch vụ được quản lý, Amazon Virtual Private Cloud được bảo vệ bởi bảo mật mạng toàn cầu của AWS. Để biết về các dịch vụ bảo mật AWS và cách AWS bảo vệ hạ tầng, xem [AWS Cloud Security](https://aws.amazon.com/security/). Để thiết kế môi trường AWS theo các best practice về bảo mật hạ tầng, xem [Infrastructure Protection](https://docs.aws.amazon.com/wellarchitected/latest/security-pillar/infrastructure-protection.html) trong *Security Pillar AWS Well‐Architected Framework*.

Bạn dùng các API call do AWS công bố để truy cập Amazon VPC qua mạng. Client phải hỗ trợ các mục sau:

- Transport Layer Security (TLS). AWS yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Các cipher suite có perfect forward secrecy (PFS) như DHE (Ephemeral Diffie-Hellman) hoặc ECDHE (Elliptic Curve Ephemeral Diffie-Hellman). Đa số hệ thống hiện đại, chẳng hạn Java 7 trở lên, hỗ trợ các mode này.

**Các chủ đề**

---

<a id="network-isolation"></a>

## 1. Cô lập mạng

**📘 Theo docs AWS**

Virtual private cloud (VPC) là một mạng ảo trong khu vực được cô lập về mặt logic của riêng bạn trong AWS Cloud. Dùng các VPC riêng để cô lập hạ tầng theo workload hoặc đơn vị tổ chức.

Subnet là một dải địa chỉ IP trong VPC. Khi khởi chạy instance, bạn khởi chạy nó vào một subnet trong VPC. Dùng subnet để cô lập các tầng của ứng dụng (ví dụ web, ứng dụng và database) trong một VPC. Dùng private subnet cho các instance không nên được truy cập trực tiếp từ internet.

Bạn có thể dùng [AWS PrivateLink](https://docs.aws.amazon.com/vpc/latest/privatelink/) để cho phép tài nguyên trong VPC kết nối tới các dịch vụ AWS bằng địa chỉ private IP, như thể các dịch vụ đó được đặt trực tiếp trong VPC. Do đó, bạn không cần dùng internet gateway hoặc NAT device để truy cập dịch vụ AWS.

---

<a id="control-network-traffic"></a>

## 2. Kiểm soát network traffic

**📘 Theo docs AWS**

Cân nhắc các tùy chọn sau để kiểm soát network traffic tới các tài nguyên trong VPC, chẳng hạn EC2 instance:

- Dùng [security group](09-05-00-vpc-security-groups.md) làm cơ chế chính để kiểm soát truy cập mạng tới VPC. Khi cần, dùng [network ACL](09-06-00-vpc-network-acls.md) để kiểm soát mạng stateless ở mức thô. Security group linh hoạt hơn network ACL vì có khả năng lọc gói tin stateful và tạo quy tắc tham chiếu các security group khác. Network ACL có thể hiệu quả với vai trò kiểm soát phụ (ví dụ, để từ chối một tập con traffic cụ thể) hoặc làm rào chắn cấp cao cho subnet. Ngoài ra, vì network ACL áp dụng cho cả subnet, chúng có thể được dùng làm lớp phòng thủ theo chiều sâu, phòng khi có instance được khởi chạy mà không có security group đúng.
- Dùng private subnet cho các instance không nên được truy cập trực tiếp từ internet. Dùng bastion host hoặc NAT gateway để các instance trong private subnet truy cập internet.
- Cấu hình [route table](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md) của subnet với số route tối thiểu để đáp ứng yêu cầu kết nối.
- Cân nhắc dùng thêm security group hoặc network interface để kiểm soát và kiểm toán traffic quản trị Amazon EC2 instance tách biệt với traffic ứng dụng thông thường. Nhờ đó, bạn có thể triển khai các IAM policy đặc biệt để kiểm soát thay đổi, giúp kiểm toán các thay đổi với quy tắc security group hoặc các script tự động xác minh quy tắc dễ hơn. Nhiều network interface cũng cho thêm tùy chọn kiểm soát network traffic, gồm khả năng tạo host-based routing policy hoặc dùng các quy tắc định tuyến VPC subnet khác nhau dựa trên các network interface được gán cho subnet.
- Dùng AWS Virtual Private Network hoặc Direct Connect để thiết lập kết nối private từ các mạng từ xa tới VPC. Để biết thêm thông tin, xem [Network-to-Amazon VPC connectivity options](https://docs.aws.amazon.com/whitepapers/latest/aws-vpc-connectivity-options/network-to-amazon-vpc-connectivity-options.html).
- Dùng [VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md) để giám sát traffic tới các instance.
- Dùng [AWS Security Hub CSPM](https://aws.amazon.com/security-hub/) để kiểm tra khả năng truy cập mạng ngoài ý muốn từ các instance.
- Dùng [AWS Network Firewall](../10%20-%20Use%20with%20other%20services/10-02-network-firewall.md) để bảo vệ các subnet trong VPC khỏi các mối đe dọa mạng phổ biến.

---

<a id="VPC_Security_Comparison"></a>

## 3. So sánh security group và network ACL

**📘 Theo docs AWS**

Bảng sau tóm tắt các khác biệt cơ bản giữa security group và network ACL.

| Đặc điểm | Security group | Network ACL |
| --- | --- | --- |
| Cấp hoạt động | Cấp instance | Cấp subnet |
| Phạm vi | Áp dụng cho mọi instance liên kết với security group | Áp dụng cho mọi instance trong các subnet liên kết |
| Loại quy tắc | Chỉ có quy tắc allow | Quy tắc allow và deny |
| Đánh giá quy tắc | Đánh giá mọi quy tắc trước khi quyết định có cho phép traffic hay không | Đánh giá các quy tắc theo thứ tự tăng dần cho tới khi có quy tắc khớp với traffic |
| Traffic trả về | Tự động được cho phép (stateful) | Phải được cho phép tường minh (stateless) |

Sơ đồ sau minh họa các lớp bảo mật do security group và network ACL cung cấp. Ví dụ, traffic từ internet gateway được định tuyến tới subnet phù hợp bằng các route trong routing table. Các quy tắc của network ACL liên kết với subnet kiểm soát traffic nào được phép vào subnet. Các quy tắc của security group liên kết với instance kiểm soát traffic nào được phép tới instance.

![Traffic được kiểm soát bằng security group và network ACL.](https://docs.aws.amazon.com/vpc/latest/userguide/images/security-comparison.png)

Bạn có thể bảo vệ các instance chỉ bằng security group. Tuy nhiên, bạn có thể thêm network ACL làm một lớp phòng thủ bổ sung. Để biết thêm thông tin, xem [Example: Control access to instances in a subnet](09-06-08-nacl-examples.md).
