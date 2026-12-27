# Enable internet access for a VPC using an internet gateway

> Nguồn: **Amazon VPC User Guide — Enable internet access for a VPC using an internet gateway**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Internet_Gateway.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về internet gateway](#1-kiến-thức-cơ-bản-về-internet-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Internet gateway là một thành phần VPC được scale theo chiều ngang, có dự phòng và có tính sẵn sàng cao, cho phép giao tiếp giữa VPC và internet. Nó hỗ trợ traffic IPv4 và IPv6. Nó không gây rủi ro về tính sẵn sàng hay giới hạn băng thông cho network traffic của bạn.

Internet gateway cho phép các tài nguyên trong public subnet (chẳng hạn EC2 instance) kết nối tới internet nếu tài nguyên đó có địa chỉ public IPv4 hoặc địa chỉ IPv6. Tương tự, các tài nguyên trên internet có thể khởi tạo kết nối tới tài nguyên trong subnet của bạn bằng địa chỉ public IPv4 hoặc địa chỉ IPv6. Ví dụ, internet gateway cho phép bạn kết nối tới một EC2 instance trong AWS từ máy tính cá nhân.

Internet gateway cung cấp một target trong VPC route table cho traffic có thể định tuyến ra internet. Với giao tiếp bằng IPv4, internet gateway còn thực hiện network address translation (NAT). Để biết thêm thông tin, xem [Địa chỉ IP và NAT](#ip-addresses-and-nat).

**Giá**

Internet gateway không tính phí, nhưng có phí truyền dữ liệu cho các EC2 instance dùng internet gateway. Để biết thêm thông tin, xem [Amazon EC2 On-Demand Pricing](https://aws.amazon.com/ec2/pricing/on-demand/).

**Các chủ đề**

- [Add internet access to a subnet](07-01-01-working-with-igw.md)
- [Delete an internet gateway](07-01-02-delete-igw.md)

---

<a id="vpc-igw-internet-access"></a>

## 1. Kiến thức cơ bản về internet gateway

**📘 Theo docs AWS**

Để dùng internet gateway, bạn phải gắn nó vào một VPC và cấu hình định tuyến.

**Cấu hình định tuyến**

Nếu một subnet liên kết với route table có route tới internet gateway, nó được gọi là *public subnet*. Nếu một subnet liên kết với route table không có route tới internet gateway, nó được gọi là *private subnet*.

Trong route table của public subnet, bạn có thể chỉ định một route tới internet gateway cho mọi destination không được route table biết tường minh (0.0.0.0/0 cho IPv4 hoặc ::/0 cho IPv6). Hoặc, bạn có thể thu hẹp route về một dải địa chỉ IP nhỏ hơn; ví dụ, địa chỉ public IPv4 của các public endpoint của công ty bạn bên ngoài AWS, hoặc địa chỉ Elastic IP của các Amazon EC2 instance khác bên ngoài VPC.

**Sơ đồ internet gateway**

Trong sơ đồ sau, subnet ở Availability Zone A là public subnet vì route table của nó có một route gửi toàn bộ traffic IPv4 hướng ra internet tới internet gateway. Các instance trong public subnet phải có địa chỉ public IP hoặc Elastic IP để giao tiếp được với internet qua internet gateway. Để so sánh, subnet ở Availability Zone B là private subnet vì route table của nó không có route tới internet gateway. Vì không có route tới internet gateway, các instance trong private subnet không thể giao tiếp với internet, kể cả khi chúng có địa chỉ public IP.

![Một VPC với internet gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/internet-gateway-basics.png)

<a id="ip-addresses-and-nat"></a>

**Địa chỉ IP và NAT**

Để giao tiếp qua internet bằng IPv4, instance phải có địa chỉ public IPv4. Bạn có thể cấu hình VPC để tự động gán địa chỉ public IPv4 cho instance, hoặc gán địa chỉ Elastic IP cho instance. Instance chỉ biết tới không gian địa chỉ private (nội bộ) IP định nghĩa trong VPC và subnet. Internet gateway thực hiện về mặt logic NAT một-một thay cho instance, để khi traffic rời subnet của VPC ra internet, trường địa chỉ trả lời được đặt là địa chỉ public IPv4 hoặc Elastic IP của instance, chứ không phải địa chỉ private IP. Ngược lại, traffic có đích là địa chỉ public IPv4 hoặc Elastic IP của instance được dịch địa chỉ đích thành địa chỉ private IPv4 của instance trước khi traffic được chuyển vào VPC.

Để giao tiếp qua internet bằng IPv6, VPC và subnet phải có IPv6 CIDR block liên kết, và instance phải được gán một địa chỉ IPv6 từ dải của subnet. Địa chỉ IPv6 là duy nhất trên toàn cầu, nên mặc định là public.

**Truy cập internet của default VPC và nondefault VPC**

Bảng sau tổng quan việc VPC có tự động đi kèm các thành phần cần cho truy cập internet qua IPv4 hoặc IPv6 hay không.

| Thành phần | Default VPC | Nondefault VPC |
| --- | --- | --- |
| Internet gateway | Có | Không |
| Route table có route tới internet gateway cho traffic IPv4 (0.0.0.0/0) | Có | Không |
| Route table có route tới internet gateway cho traffic IPv6 (::/0) | Không | Không |
| Địa chỉ public IPv4 tự động gán cho instance khởi chạy vào subnet | Có (default subnet) | Không (nondefault subnet) |
| Địa chỉ IPv6 tự động gán cho instance khởi chạy vào subnet | Không (default subnet) | Không (nondefault subnet) |

**💡 Giải thích thêm**

Để một instance ra được internet qua IPv4, cần **đủ cả ba** điều:

1. VPC có internet gateway đã gắn.
2. Route table của subnet có route `0.0.0.0/0` tới internet gateway.
3. Instance có địa chỉ public IPv4 hoặc Elastic IP.

Thiếu một điều là không ra được, như instance ở Availability Zone B trong sơ đồ: có public IP cũng vô ích vì không có route.
