# Enable outbound IPv6 traffic using an egress-only internet gateway

> Nguồn: **Amazon VPC User Guide — Enable outbound IPv6 traffic using an egress-only internet gateway**
> <https://docs.aws.amazon.com/vpc/latest/userguide/egress-only-internet-gateway.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiến thức cơ bản về egress-only internet gateway](#1-kiến-thức-cơ-bản-về-egress-only-internet-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Egress-only internet gateway là một thành phần VPC được scale theo chiều ngang, có dự phòng và có tính sẵn sàng cao, cho phép giao tiếp outbound qua IPv6 từ các instance trong VPC tới internet, và ngăn internet khởi tạo kết nối IPv6 tới các instance của bạn.

Egress-only internet gateway chỉ dùng cho traffic IPv6. Để chỉ cho phép giao tiếp internet outbound qua IPv4, hãy dùng NAT gateway. Để biết thêm thông tin, xem [NAT gateways](07-03-01-00-vpc-nat-gateway.md).

**Giá**

Egress-only internet gateway không tính phí, nhưng có phí truyền dữ liệu cho các EC2 instance dùng internet gateway. Để biết thêm thông tin, xem [Amazon EC2 On-Demand Pricing](https://aws.amazon.com/ec2/pricing/on-demand/).

**Các chủ đề**

- [Add egress-only internet access to a subnet](07-02-01-egress-only-internet-gateway-working-with.md)

---

<a id="egress-only-internet-gateway-basics"></a>

## 1. Kiến thức cơ bản về egress-only internet gateway

**📘 Theo docs AWS**

Địa chỉ IPv6 là duy nhất trên toàn cầu, nên mặc định là public. Nếu muốn instance truy cập được internet, nhưng ngăn tài nguyên trên internet khởi tạo giao tiếp với instance, bạn có thể dùng egress-only internet gateway. Để làm vậy, tạo một egress-only internet gateway trong VPC, rồi thêm vào route table một route trỏ toàn bộ traffic IPv6 (`::/0`) hoặc một dải địa chỉ IPv6 cụ thể tới egress-only internet gateway. Traffic IPv6 trong subnet liên kết với route table đó được định tuyến tới egress-only internet gateway.

Egress-only internet gateway là stateful: nó chuyển tiếp traffic từ các instance trong subnet tới internet hoặc các dịch vụ AWS khác, rồi gửi phản hồi về cho instance.

Bạn không thể liên kết security group với egress-only internet gateway để kiểm soát traffic được phép tới hoặc rời nó. Bạn có thể dùng network ACL để kiểm soát traffic tới và từ subnet mà egress-only internet gateway định tuyến traffic cho.

Trong sơ đồ sau, VPC có cả IPv4 CIDR block và IPv6 CIDR block, và subnet cũng có cả IPv4 CIDR block và IPv6 CIDR block. VPC có một egress-only internet gateway.

![Dùng egress-only internet gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/egress-only-igw.png)

Sau đây là ví dụ về route table liên kết với subnet. Có một route gửi toàn bộ traffic IPv6 hướng ra internet (::/0) tới egress-only internet gateway.

| Destination | Target |
| --- | --- |
| 10.0.0.0/16 | Local |
| 2001:db8:1234:1a00:/64 | Local |
| ::/0 | *eigw-id* |

**💡 Giải thích thêm**

- Cùng một nhu cầu "ra được, không ai vào được": với **IPv4** dùng **NAT gateway**, với **IPv6** dùng **egress-only internet gateway**.
