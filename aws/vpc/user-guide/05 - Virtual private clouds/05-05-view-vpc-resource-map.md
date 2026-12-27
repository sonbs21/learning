# Visualize the resources in your VPC

> Nguồn: **Amazon VPC User Guide — Visualize the resources in your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/view-vpc-resource-map.html>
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

Phần này mô tả cách xem hình biểu diễn trực quan các tài nguyên trong VPC bằng tab **Resource map**. Resource map hiển thị các tài nguyên sau:

- VPC
- Subnet
  - Availability Zone được biểu diễn bằng một chữ cái.
  - Public subnet có màu xanh lá.
  - Private subnet có màu xanh dương.
- Route table
- Internet gateway
- Egress-only internet gateway
- NAT gateway
- Gateway endpoint (Amazon S3 và Amazon DynamoDB)

Resource map cho thấy quan hệ giữa các tài nguyên bên trong VPC và cách traffic đi từ subnet tới NAT gateway, internet gateway và gateway endpoint.

Bạn có thể dùng resource map để hiểu kiến trúc của một VPC, xem nó có bao nhiêu subnet, subnet nào liên kết với route table nào, và route table nào có route tới NAT gateway, internet gateway và gateway endpoint.

Bạn cũng có thể dùng resource map để phát hiện các cấu hình không mong muốn hoặc sai, chẳng hạn private subnet không nối với NAT gateway, hoặc private subnet có route thẳng tới internet gateway. Bạn có thể chọn tài nguyên ngay trong resource map, chẳng hạn route table, và sửa cấu hình của chúng.

**Xem trực quan các tài nguyên trong VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **VPCs**.
1. Chọn VPC.
1. Chọn tab **Resource map** để hiển thị hình biểu diễn các tài nguyên.
1. Chọn **Show details** để xem thêm chi tiết ngoài ID tài nguyên và zone được hiển thị mặc định.
   - **VPC**: Các dải IPv4 và IPv6 CIDR được gán cho VPC.
   - **Subnets**: Các dải IPv4 và IPv6 CIDR được gán cho mỗi subnet.
   - **Route tables**: Các liên kết với subnet, và số route trong route table.
   - **Network connections**: Chi tiết của từng loại kết nối:
     - Nếu VPC có public subnet, sẽ có một tài nguyên internet gateway cùng số route và các subnet nguồn, đích của traffic dùng internet gateway.
     - Nếu có egress-only internet gateway, sẽ có một tài nguyên egress-only internet gateway cùng số route và các subnet nguồn, đích của traffic dùng egress-only internet gateway.
     - Nếu có NAT gateway, sẽ có một tài nguyên NAT gateway cùng số network interface và số địa chỉ Elastic IP của NAT gateway.
     - Nếu có gateway endpoint, sẽ có một tài nguyên gateway endpoint cùng tên dịch vụ AWS (Amazon S3 hoặc Amazon DynamoDB) mà bạn kết nối tới được bằng endpoint.
1. Di chuột lên một tài nguyên để xem quan hệ giữa các tài nguyên. Đường liền nét thể hiện quan hệ giữa các tài nguyên. Đường chấm thể hiện network traffic tới các kết nối mạng.
