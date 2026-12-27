# Add or remove an IPv6 CIDR block from your subnet

> Nguồn: **Amazon VPC User Guide — Add or remove an IPv6 CIDR block from your subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-associate-ipv6-cidr.html>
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

Bạn có thể liên kết một IPv6 CIDR block với một subnet đang có trong VPC. Subnet đó không được có sẵn IPv6 CIDR block nào liên kết.

Nếu không muốn hỗ trợ IPv6 trong subnet nữa, nhưng vẫn muốn tiếp tục dùng subnet để tạo và giao tiếp với các tài nguyên IPv4, bạn có thể gỡ IPv6 CIDR block.

Trước khi gỡ được một IPv6 CIDR block, bạn phải bỏ gán mọi địa chỉ IPv6 đang gán cho các instance trong subnet.

**Thêm hoặc gỡ IPv6 CIDR block của một subnet**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet rồi chọn **Actions**, **Edit IPv6 CIDRs**.
1. Để thêm một CIDR, chọn **Add IPv6 CIDR**, chọn một **VPC CIDR block**, nhập **Subnet CIDR block**, rồi chọn độ dài netmask bằng hoặc cụ thể hơn độ dài netmask của VPC CIDR. Ví dụ, nếu CIDR của VPC pool là /50, bạn có thể chọn độ dài netmask từ **/50** đến **/64** cho subnet. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/64** theo bước nhảy /4.
1. Để gỡ một CIDR, tìm IPv6 CIDR block đó rồi chọn **Remove**.
1. Chọn **Save**.

**Liên kết IPv6 CIDR block với subnet bằng AWS CLI**

Dùng lệnh [associate-subnet-cidr-block](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-subnet-cidr-block.html).

**Hủy liên kết IPv6 CIDR block khỏi subnet bằng AWS CLI**

Dùng lệnh [disassociate-subnet-cidr-block](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-subnet-cidr-block.html).
